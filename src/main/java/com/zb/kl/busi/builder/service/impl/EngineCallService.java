package com.zb.kl.busi.builder.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zb.kl.busi.builder.entity.BuilderRelation;
import com.zb.kl.busi.builder.manager.RelationManager;
import com.zb.kl.busi.builder.service.IBuilderRelationService;
import com.zb.kl.busi.builder.service.ICallService;
import com.zb.kl.busi.builder.service.IExecutorService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.kldtmetadata.metadata.AspectDefinition;
import com.zb.kl.kldtmetadata.metadata.TwinningDefinition;
import com.zb.kl.kldtmetadata.types.ModelType;
import com.zb.kl.kldtcommons.utils.RedisUtil;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import com.zb.kl.util.DigitalTwinJsonUtil;
import com.zb.util.http.Httpclient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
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

    @Resource
    private IBuilderRelationService builderRelationService;
    @Resource
    private IExecutorService executorService;
    @Resource
    private DigitalTwinJsonUtil digitalTwinJsonUtil;

    private static final String MSG_FAILURE = "获取预更新地址失败！";

    // 寻址    Redis key 格式：update_[能力中心]_[数字线程code]_[孪生体模型id]
    private static final String UPDATE_ADDR = "update_%s_%s_%s";

    /**
     * 已上线分组的孪生体模型进行数据组装并上传MinIO
     * 寻址、上传数据、发送预更新指令
     * @return 是否成功
     */
    public APIResponse<Object> tryOperation(Map<String, List<TwinningDefinition>> upgradeMap, AspectDefinition aspectDefinition) {
        log.info("enter EngineCallService.tryOperation():upgradeMap:{}", upgradeMap);
        for (String flowCode : upgradeMap.keySet()) {
            JSONArray paramArr = new JSONArray();
            List<TwinningDefinition> upgradeList = upgradeMap.get(flowCode);
            String preUpgradeAddress = null;
            for (TwinningDefinition definition : upgradeList) {
                // 寻址    Redis key 格式：update_[能力中心]_[数字线程code]_[孪生体模型id]
                preUpgradeAddress = addressingPreUpgrade(definition, flowCode);
                if (StrUtil.isEmpty(preUpgradeAddress)) {
                    log.info(MSG_FAILURE + String.format(UPDATE_ADDR, definition.getCentre(), flowCode, definition.getId()));
                    return APIResponse.failure(ResponseCode.FAILED.getCode(), MSG_FAILURE);
                }
                // 整合数据且上传MinIO
                String objectName = "update_" + definition.getId();
                // 此处发送给MinIO的数据需要使用当前传递的，而不是使用缓存中的上一版本的数据
                boolean isSuccess = executorService.collectSend(definition, objectName, aspectDefinition);
                if (!isSuccess) {
                    String msg = "整合数据且上传MinIO失败！";
                    log.info(msg + objectName);
                    return APIResponse.failure(ResponseCode.FAILED.getCode(), msg);
                }
                JSONObject paramObj = new JSONObject();
                paramObj.put("abilityCode", definition.getCentre());
                paramObj.put("processCode", flowCode);
                paramObj.put("twinId", definition.getId());
                paramArr.add(paramObj);
            }
            if (StrUtil.isEmpty(preUpgradeAddress)) {
                log.info(MSG_FAILURE);
                return APIResponse.failure(ResponseCode.FAILED.getCode(), MSG_FAILURE);
            }
            // 发送预更新指令
            String result = HttpUtil.post(preUpgradeAddress, paramArr.toJSONString());
            JSONObject resultObj = JSON.parseObject(result);
            int code = resultObj.getIntValue("code");
            if (code != 100000) {
                String msg = "预更新结果错误：" + resultObj.getString("data");
                log.info(msg);
                return APIResponse.failure(ResponseCode.FAILED.getCode(), msg);
            }
        }
        log.info("预更新tryOperation操作成功！");
        return APIResponse.success();
    }

    public void confirmOperation(Map<String, List<TwinningDefinition>> upgradeMap, AspectDefinition aspectDefinition) {
        log.info("enter EngineCallService.confirmOperation():upgradeMap:{}", upgradeMap);
        for (String flowCode : upgradeMap.keySet()) {
            JSONArray paramArr = new JSONArray();
            List<TwinningDefinition> upgradeList = upgradeMap.get(flowCode);
            String activeAddress = null;
            for (TwinningDefinition definition : upgradeList) {
                // 寻址    Redis key 格式：update_[能力中心]_[数字线程code]_[孪生体模型id]
                activeAddress = addressingActive(definition, flowCode);
                if (StrUtil.isEmpty(activeAddress)) {
                    log.info(MSG_FAILURE + String.format(UPDATE_ADDR, definition.getCentre(), flowCode, definition.getId()));
                    return;
                }
                // 整合数据且上传MinIO
                boolean isSuccess = executorService.collectSend(definition.getId(), definition.getId(), aspectDefinition);
                if (!isSuccess) {
                    log.info("整合数据且上传MinIO失败！" + definition.getId());
                    return;
                }
                JSONObject paramObj = new JSONObject();
                paramObj.put("abilityCode", definition.getCentre());
                paramObj.put("processCode", flowCode);
                paramObj.put("twinId", definition.getId());
                paramObj.put("twinName", definition.getName());
                paramArr.add(paramObj);
            }
            if (StrUtil.isEmpty(activeAddress)) {
                log.info(MSG_FAILURE);
                return;
            }
            // 发送激活指令
            HttpUtil.post(activeAddress, paramArr.toJSONString());
        }
    }

    public void cancelOperation(Map<String, List<TwinningDefinition>> upgradeMap) {
        log.info("enter EngineCallService.cancelOperation():upgradeMap:{}", upgradeMap);
        for (String flowCode : upgradeMap.keySet()) {
            List<TwinningDefinition> upgradeList = upgradeMap.get(flowCode);
            for (TwinningDefinition definition : upgradeList) {
                // MinIO上删除文件
                String fileName = "update_" + definition.getId();
                digitalTwinJsonUtil.removeObject(fileName);
            }
        }
    }

    /**
     * 获取预更新地址
     * @param definition 孪生体模型定义
     * @param flowCode 数字线程code
     * @return 预更新地址
     */
    private String addressingPreUpgrade(TwinningDefinition definition, String flowCode) {
        String nodeAddr = addressing(definition, flowCode);
        return StrUtil.isEmpty(nodeAddr) ? null : String.format("http://%s:7667/kunlun/digitalTwin/preCreate", nodeAddr);
    }

    /**
     * 获取激活地址
     * @param definition 孪生体模型定义
     * @param flowCode 数字线程code
     * @return 激活地址
     */
    private String addressingActive(TwinningDefinition definition, String flowCode) {
        String nodeAddr = addressing(definition, flowCode);
        return StrUtil.isEmpty(nodeAddr) ? null : String.format("http://%s:7667/kunlun/digitalTwin/active", nodeAddr);
    }

    /**
     * 寻址，找到孪生体所在节点
     * @param definition 孪生体模型定义
     * @param flowCode 数字线程code
     * @return 孪生体所在节点地址
     */
    private String addressing(TwinningDefinition definition, String flowCode) {
        String address = String.format(UPDATE_ADDR, definition.getCentre(), flowCode, definition.getCode());
        Map<Object, Object> hashEntries = RedisUtil.getHashEntries(address);
        if (hashEntries.size() == 0) {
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

