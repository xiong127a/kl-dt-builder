package com.zb.kl.busi.builder.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.busi.builder.entity.BuilderTwinning;
import com.zb.kl.busi.builder.entity.BuilderTwinningVersion;
import com.zb.kl.busi.builder.manager.AspectManager;
import com.zb.kl.busi.builder.manager.TwinningManager;
import com.zb.kl.busi.builder.mapper.BuilderTwinningMapper;
import com.zb.kl.busi.builder.service.IBuilderTwinningService;
import com.zb.kl.busi.builder.service.IBuilderTwinningVersionService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.kldtcommons.metadata.AspectDefinition;
import com.zb.kl.kldtcommons.metadata.BaseModelDefinition;
import com.zb.kl.kldtcommons.metadata.PropertyBindingDefinition;
import com.zb.kl.kldtcommons.metadata.TwinningDefinition;
import com.zb.kl.kldtcommons.types.ModelType;
import com.zb.kl.kldtcommons.utils.response.RC;
import com.zb.kl.util.DigitalTwinJsonUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * 构建-数字模型 服务实现类
 * </p>
 *
 * @author qianyue
 * @since 2024-01-26 16:57:49
 */
@Slf4j
@Service
@Transactional
public class BuilderTwinningServiceImpl extends ModelServiceImpl<BuilderTwinningMapper, BuilderTwinning> implements IBuilderTwinningService {

    @Resource
    private TwinningManager twinningManager;
    @Resource
    private AspectManager aspectManager;
    @Resource
    private IBuilderTwinningVersionService twinningVersionService;
    @Resource
    private DigitalTwinJsonUtil digitalTwinJsonUtil;

    @Value("${minio.bucketNameTest}")
    private String bucketNameTest;

    @Override
    protected Class<?> getDefinitionClass() {
        return TwinningDefinition.class;
    }

    @Override
    protected BaseModelDefinition toDefinitionObject(String text) {
        return TwinningDefinition.from(text);
    }

    @Override
    protected APIResponse<BaseModelDefinition> checkParentModel(BaseModelDefinition currDefinition) {
        TwinningDefinition definition = (TwinningDefinition) currDefinition;
        String parentId = definition.getParentId();
        if (StrUtil.isNotEmpty(parentId) && !twinningManager.keySet().contains(parentId) && ! twinningManager.getParser().getCacheMap().containsKey(parentId)) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "The parent twin does not exist!");
        }
        return null;
    }

    @Override
    protected Object saveDefinitionObject(BaseModelDefinition currDefinition) {
        TwinningDefinition definition = (TwinningDefinition) currDefinition;
        BuilderTwinning entity = this.getById(definition.getId());
        if (entity == null) {
            entity = new BuilderTwinning();
            entity.setCreateTime(LocalDateTime.now());
        }
        String oldVersionId = entity.getVersionId();
        entity.setId(definition.getId());
        entity.setParentId(definition.getParentId());
        entity.setCenter(definition.getCentre());
        String versionId = IdUtil.simpleUUID();
        entity.setVersionId(versionId);
        // TODO 记录当前用户id
        entity.setOwner("");
        String data = JSONObject.toJSONString(definition);
        entity.setData(data);
        LocalDateTime localDateTime = LocalDateTime.now();
        entity.setUpdateTime(localDateTime);
        this.saveOrUpdate(entity);
        // 更新上一个孪生体模型的版本状态为false
        if (StrUtil.isNotEmpty(oldVersionId)) {
            LambdaUpdateWrapper<BuilderTwinningVersion> wrapper = new LambdaUpdateWrapper<>();
            wrapper.eq(BuilderTwinningVersion::getId, oldVersionId);
            wrapper.set(BuilderTwinningVersion::getEnabled, false);
            wrapper.set(BuilderTwinningVersion::getUpdateTime, localDateTime);
            twinningVersionService.update(wrapper);
        }
        BuilderTwinningVersion twinningVersion = new BuilderTwinningVersion();
        twinningVersion.setId(versionId);
        twinningVersion.setTid(entity.getId());
        twinningVersion.setVersion(versionId.substring(0, 7));
        twinningVersion.setEnabled(true);
        twinningVersion.setData(data);
        twinningVersion.setCreateTime(localDateTime);
        twinningVersion.setUpdateTime(localDateTime);
        return twinningVersionService.save(twinningVersion) ? twinningVersion.getVersion() : null;
    }

    @Override
    protected BaseModelDefinition buildFull(BaseModelDefinition currDefinition) {
        return twinningManager.build(currDefinition);
    }

    @Override
    protected void doManager(BaseModelDefinition definition) {
        // 缓存管理 TODO 此处已存在缓存需增加版本   孪生体模型版本号变更，数字模型暂无版本概念
        twinningManager.add(definition);
    }

    @Override
    public List<BaseModelDefinition> listBuiltinModels() {
        return new ArrayList<>(twinningManager.getParser().getCacheMap().values());
    }

    @Override
    public BaseModelDefinition getBuiltinModelById(String id) {
        return (TwinningDefinition) twinningManager.getParser().getCacheMap().get(id);
    }

    @Override
    public List<BaseModelDefinition> listModels() {
//        Collection<BaseModelDefinition> values = twinningManager.values();
//        if (CollectionUtils.isEmpty(values)) {
//            return Collections.emptyList();
//        }
//
//        return this.objectMapper.convertValue(values, new TypeReference<List<BaseModelDefinition>>() {});
        return new ArrayList<>(twinningManager.values());
    }

    public List<BaseModelDefinition> listModelByCentre(String centre) {
        return twinningManager.listByCentre(centre);
    }

    @Override
    public BaseModelDefinition getModelById(String id) {
        return twinningManager.get(id);
    }

    @Override
    public List<BaseModelDefinition> listModelsByIds(List<String> ids) {
        List<BaseModelDefinition> list = new ArrayList<>();
        for (String id : ids) {
            BaseModelDefinition definition = twinningManager.get(id);
            if (definition != null) {
                list.add(definition);
            }
        }
        return list;
    }

    @Override
    public APIResponse<Object> releaseTest(String text) {
        JSONObject jsonObject;
        try {
            // 校验JSON格式
            jsonObject = JSONObject.parseObject(text);
        } catch (Exception e) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "Illegal model definition!");
        }
        JSONObject twinObj = jsonObject.getJSONObject("twin");
        if (twinObj == null) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "参数未包含模型定义!");
        }
        JSONObject paramsObj = jsonObject.getJSONObject("params");
        APIResponse<BaseModelDefinition> resp = baseRelease(twinObj.toJSONString());
        if (!RC.SUCCESS.getCode().equals(resp.getCode())) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), resp.getMsg());
        }
        BaseModelDefinition definition = resp.getData();
        // 构建完整模型
        TwinningDefinition twinningDefinition = (TwinningDefinition) this.buildFull(definition);
        JSONObject dataObj = new JSONObject();
        dataObj.put("twin", twinningDefinition);
        dataObj.put("params", paramsObj);
        // 整合对应的数字模型
        JSONArray aspectArr = new JSONArray();
        for (int i = 0; i < twinningDefinition.getPropertyBindings().size(); i++) {
            PropertyBindingDefinition propertyBindingDefinition = twinningDefinition.getPropertyBindings().get(i);
            String aspectId = propertyBindingDefinition.getAspectId();
            if (StrUtil.isEmpty(aspectId)) {
                log.warn("孪生体{}绑定的数字模型不存在！", twinningDefinition.getName());
                continue;
            }
            AspectDefinition aspectDefinition = (AspectDefinition) aspectManager.getAndBuildById(aspectId);
            String s = JSONObject.toJSONString(aspectDefinition);
            aspectDefinition = JSONObject.parseObject(s, AspectDefinition.class);
            aspectArr.add(aspectDefinition);
        }
        dataObj.put("aspect", aspectArr);
        // 上传MinIO
        digitalTwinJsonUtil.uploadDigitalTwinDefine(bucketNameTest, twinningDefinition.getId() + "_" + twinningDefinition.getName(), dataObj.toJSONString());
        // TODO 直连执行引擎触发可执行测试对象创建和服务拉起
        return APIResponse.success();
    }

    @Override
    public JSONArray twinningTree(String pid) {
        JSONArray dataArr = new JSONArray();
        return twinningTree(dataArr, pid);
    }

    public JSONArray twinningTree(JSONArray dataArr, String pid) {
        LambdaQueryWrapper<BuilderTwinning> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BuilderTwinning::getParentId, pid);
        List<BuilderTwinning> list = this.list(wrapper);
        for (BuilderTwinning twinning : list) {
            TwinningDefinition twinningDefinition = (TwinningDefinition) twinningManager.get(twinning.getId());
            if (twinningDefinition == null) {
                log.error("缓存数据不一致！缓存中缺少孪生体[id -> " + twinning.getId() + "]");
                continue;
            }
            JSONObject eleObj = new JSONObject();
            eleObj.put("label", twinningDefinition.getName());
            eleObj.put("key", twinningDefinition.getId());
            eleObj.put("taskType", ModelType.DigitalTwin.name().toUpperCase());
            eleObj.put("taskCategory", "Twin");
            JSONArray subDataArr = new JSONArray();
            twinningTree(subDataArr, twinningDefinition.getId());
            if (subDataArr.size() > 0) {
                eleObj.put("children", subDataArr);
            }
            dataArr.add(eleObj);
        }
        return dataArr;
    }

    public static void main(String[] args) {
        TwinningDefinition definition = new TwinningDefinition();
        definition.setParentId("11111232");
        new BuilderTwinningServiceImpl().buildFull(definition);
    }
}