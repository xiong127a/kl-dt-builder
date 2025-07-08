package com.zb.kl.busi.builder.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zb.kl.busi.builder.entity.BuilderRelation;
import com.zb.kl.busi.builder.service.IBuilderRelationService;
import com.zb.kl.busi.builder.service.ICallService;
import com.zb.kl.busi.builder.service.IExecutorService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.kldtmetadata.metadata.AspectDefinition;
import com.zb.kl.kldtmetadata.metadata.TwinningDefinition;
import com.zb.kl.kldtmetadata.types.BaseObject;
import com.zb.kl.kldtmetadata.types.ModelType;
import com.zb.kl.util.IgniteCacheUtil;
import com.zb.util.http.Httpclient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.util.*;

/**
 * 引擎调用服务
 *
 * @author qianyue
 * @since 2024-04-02
 */
@Slf4j
@Service
@Transactional
public class EngineCallService implements ICallService {

    @Value("${app.dolphin.token}")
    private String dolphinToken;
    @Value("${app.http.dolphin-process-definition}")
    private String dolphinProcessDefinitionUrl;
    @Value("${app.engine.preCreateUrl:http://%s:7667/kunlun/digitalTwin/preCreate}")
    private String preCreateUrl;
    @Value("${app.engine.activeUrl:http://%s:7667/kunlun/digitalTwin/active}")
    private String activeUrl;
    @Value("${app.engine.rollbackUrl:http://%s:7667/kunlun/digitalTwin/rollback}")
    private String rollbackUrl;

    @Resource
    private IBuilderRelationService builderRelationService;
    @Resource
    private IExecutorService executorService;

    private static final String MSG_FAILURE = "获取预更新地址失败！";

    // 寻址    Redis key 格式：update_[能力中心]_[数字线程code]_[孪生体模型id]
    private static final String UPDATE_ADDR = "DIGITAL:TWIN:%s";
    // 备份后缀常量
    private static final String backupIdent = "_bak_";

    /**
     * 已上线分组的孪生体模型进行数据组装并上传至IgniteCache
     * 寻址、上传数据、发送预更新指令
     * @return 是否成功
     */
    public APIResponse<Map<String, List<TwinningDefinition>>> tryOperation(List<TwinningDefinition> list, AspectDefinition aspectDefinition) {
        log.info("[Parameter] list::[CODE|ID]::{}", list.stream().map(e -> e.getCode() + "|" + e.getId()).toList());
        // key:节点地址  value:属性此节点的当前批次孪生体code集合
        Map<String, List<TwinningDefinition>> dispatchMap = new HashMap<>();
        // 按节点归类
        for (TwinningDefinition definition : list) {
            String address = addressing(definition);
            if (StrUtil.isEmpty(address)) {
                log.error(MSG_FAILURE + String.format(UPDATE_ADDR, definition.getCode()));
                return APIResponse.failure(ResponseCode.FAILED.getCode(), MSG_FAILURE);
            }
            List<TwinningDefinition> defList = dispatchMap.computeIfAbsent(address, k -> new ArrayList<>());
            defList.add(definition);
        }
        // 按节点分批发送
        for (String node : dispatchMap.keySet()) {
            JSONArray paramArr = new JSONArray();
            List<TwinningDefinition> twinningDefinitionList = dispatchMap.get(node);
            for (TwinningDefinition definition : twinningDefinitionList) {
                // 整合数据且上传至IgniteCache
                String objectName = definition.getCode();
                backup(objectName, getTargetName(objectName, definition.getId()));
                // 此处发送给IgniteCache的数据需要使用当前传递的，而不是使用缓存中的上一版本的数据
                boolean isSuccess = executorService.collectSend(definition, objectName, aspectDefinition);
                if (!isSuccess) {
                    String msg = "整合数据且传输失败！";
                    log.info(msg + objectName);
                    return APIResponse.failure(ResponseCode.FAILED.getCode(), msg);
                }
                paramArr.add(definition.getCode());
            }
            String result = HttpUtil.post(wrapPreUpgradeUrl(node), paramArr.toJSONString());
            JSONObject resultObj = JSON.parseObject(result);
            int code = resultObj.getIntValue("code");
            if (code != 100000) {
                String msg = "预更新结果错误：" + resultObj.getString("data");
                log.info(msg + "  " + paramArr.toJSONString());
                log.error(result);
                return APIResponse.failure(ResponseCode.FAILED.getCode(), msg);
            }
        }
        log.info("预更新tryOperation操作成功！~~~~~~~~~~~~~~~~~~~~~~");
        return APIResponse.success(dispatchMap);
    }

    public APIResponse<Object> confirmOperation(Map<String, List<TwinningDefinition>> dispatchMap) {
        // 打印参数
        for (String key : dispatchMap.keySet()) {
            List<TwinningDefinition> list = dispatchMap.get(key);
            log.info("[Parameter] dispatchMap::{} -> {}", key, list.stream().map(e -> e.getCode() + "|" + e.getId()).toList());
        }
        for (String node : dispatchMap.keySet()) {
            JSONArray paramArr = new JSONArray();
            List<TwinningDefinition> twinningDefinitionList = dispatchMap.get(node);
            for (TwinningDefinition definition : twinningDefinitionList) {
                paramArr.add(definition.getCode());
            }
            String result = HttpUtil.post(wrapActiveUrl(node), paramArr.toJSONString());
            JSONObject resultObj = JSON.parseObject(result);
            int code = resultObj.getIntValue("code");
            if (code != 100000) {
                String msg = "激活结果错误：" + resultObj.getString("data");
                log.info(msg + "  " + paramArr.toJSONString());
                log.error(result);
                return APIResponse.failure(ResponseCode.FAILED.getCode(), msg);
            }
        }
        return APIResponse.success();
    }

    public void cancelOperation(Map<String, List<TwinningDefinition>> dispatchMap) {
        log.info("enter EngineCallService.cancelOperation():dispatchMap:{}", dispatchMap);
        if (dispatchMap == null || dispatchMap.isEmpty()) {
            return;
        }
        // 通知引擎回滚
        for (String node : dispatchMap.keySet()) {
            JSONArray paramArr = new JSONArray();
            List<TwinningDefinition> twinningDefinitionList = dispatchMap.get(node);
            for (TwinningDefinition definition : twinningDefinitionList) {
                // Ignite Cache 上复原文件
                recover(getTargetName(definition.getCode(), definition.getId()), definition.getCode());
                paramArr.add(definition.getCode());
            }
            HttpUtil.post(wrapCancelUrl(node), paramArr.toJSONString());
        }
    }

    private String getTargetName(String code, String id) {
        return code + backupIdent + id;
    }

    /**
     * 备份数据（Ignite），源位置备份到目标位置
     * @param objectName 源key
     * @param targetName 目标key
     * @return 是否备份成功
     */
    private boolean backup(String objectName, String targetName) {
        String fullDef = IgniteCacheUtil.getString(objectName);
        if (StrUtil.isNotEmpty(fullDef)) {
            IgniteCacheUtil.addValue(targetName, fullDef);
            return true;
        }
        return false;
    }

    /**
     * 还原数据（Ignite），目标位置还原到源位置，并删除目标位置数据
     * @param targetName 目标key
     * @param objectName 源key
     */
    private void recover(String targetName, String objectName) {
        boolean backupBool = backup(targetName, objectName);
        if (backupBool) {
            IgniteCacheUtil.delKey(targetName);
        }
    }

    /**
     * 获取预更新地址
     * @param definition 孪生体模型定义
     * @return 预更新地址
     */
    private String addressingPreUpgrade(TwinningDefinition definition) {
        String nodeAddr = addressing(definition);
        return StrUtil.isEmpty(nodeAddr) ? null : String.format("http://%s:7667/kunlun/digitalTwin/preCreate", nodeAddr);
    }

    private String wrapPreUpgradeUrl(String node) {
        return String.format(preCreateUrl, node);
    }

    private String wrapActiveUrl(String node) {
        return String.format(activeUrl, node);
    }

    private String wrapCancelUrl(String node) {
        return String.format(rollbackUrl, node);
    }

    /**
     * 获取激活地址
     * @param definition 孪生体模型定义
     * @return 激活地址
     */
    private String addressingActive(TwinningDefinition definition) {
        String nodeAddr = addressing(definition);
        return StrUtil.isEmpty(nodeAddr) ? null : String.format("http://%s:7667/kunlun/digitalTwin/active", nodeAddr);
    }

    /**
     * 寻址，找到孪生体所在节点
     * @param definition 孪生体模型定义
     * @return 孪生体所在节点地址
     */
    private String addressing(TwinningDefinition definition) {
        String address = String.format(UPDATE_ADDR, definition.getCode());
        Map<Object, Object> hashEntries = IgniteCacheUtil.getHashEntries(address);
        if (hashEntries == null || hashEntries.isEmpty()) {
            log.info("查找孪生体所在节点失败！" + address);
            // 失败更新操作就中断，后续并回滚
            return null;
        }
        // 取第一个节点的key就是地址
        Set<Object> objects = hashEntries.keySet();
        String realAddr = null;
        for (Object obj : objects) {
            realAddr = (String) obj;
        }
        return realAddr;
    }

    @Override
    public Map<String, Map<String, List<TwinningDefinition>>> group(List<TwinningDefinition> definitionList) {
        log.info("enter EngineCallService.group() definitionList = {}", definitionList);
        Map<String, List<TwinningDefinition>> flowMap = new HashMap<>();
        Map<String, List<TwinningDefinition>> otherMap = new HashMap<>();
        Map<String, Map<String, List<TwinningDefinition>>> groupAndFlowMap = new HashMap<>();
        // 非已上线孪生体分组
        List<TwinningDefinition> otherList = new ArrayList<>();
        for (TwinningDefinition definition : definitionList) {
            // 查询数字线程和孪生体关系（包含已发布、已上线）
            LambdaQueryWrapper<BuilderRelation> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(BuilderRelation::getReferId, definition.getId());
            wrapper.eq(BuilderRelation::getReferType, definition.getModelType().name());
            wrapper.eq(BuilderRelation::getMainType, ModelType.DigitalThread.name());
            List<BuilderRelation> list = builderRelationService.list(wrapper);
            boolean flag = false;
            // 若当前孪生体被已上线的数字线程使用则标记
            for (BuilderRelation builderRelation : list) {
                if (usedByDigitalThreads(definition.getCentre(), builderRelation.getMainId())) {
                    flag = true;
                    List<TwinningDefinition> twinningDefinitions = flowMap.computeIfAbsent(builderRelation.getMainId(), k -> new ArrayList<>());
                    twinningDefinitions.add(definition);
                }
            }
            if (!flag) {
                otherList.add(definition);
            }
        }

        otherMap.put("other", otherList);
        groupAndFlowMap.put("online", flowMap);
        groupAndFlowMap.put("other", otherMap);
        return groupAndFlowMap;
    }

    /**
     * 判断孪生体是否被数字线程使用（已上线）
     * @param projectCode 能力中心（项目）
     * @param threadCode 数字线程（工作流）
     * @return 是否被数字线程使用（已上线）
     */
    private boolean usedByDigitalThreads(String projectCode, String threadCode) {
        log.info("enter EngineCallService.usedByDigitalThreads() projectCode = {}, threadCode = {}", projectCode, threadCode);
        String result = httpclient().get(String.format(this.dolphinProcessDefinitionUrl, projectCode, threadCode), null);
        JSONObject resultObj = JSONObject.parseObject(result);
        int code = resultObj.getIntValue("code");
        if (code == 0) {
            JSONObject dataObj = resultObj.getJSONObject("data");
            JSONObject processDefinitionObj = dataObj.getJSONObject("processDefinition");
            String releaseStateStr = processDefinitionObj.getString("releaseState");
            return "ONLINE".equalsIgnoreCase(releaseStateStr);
        } else {
            log.error("调用调度框架判断数字线程是否在线出错！");
        }
        return false;
    }

    /**
     * 调用外部接口
     *
     * @return Httpclient
     */
    private Httpclient httpclient() {
        Map<String, String> token = new HashMap<>();
        token.put("token", this.dolphinToken);
        return new Httpclient(token);
    }
}

