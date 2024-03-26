package com.zb.kl.busi.builder.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.zb.kl.busi.builder.entity.BuilderTwinning;
import com.zb.kl.busi.builder.entity.BuilderTwinningVersion;
import com.zb.kl.busi.builder.manager.*;
import com.zb.kl.busi.builder.mapper.BuilderTwinningMapper;
import com.zb.kl.busi.builder.service.IBuilderTwinningService;
import com.zb.kl.busi.builder.service.IBuilderTwinningVersionService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.kldtcommons.metadata.*;
import com.zb.kl.kldtcommons.types.ModelType;
import com.zb.kl.kldtcommons.utils.response.R;
import com.zb.kl.kldtcommons.utils.response.RC;
import com.zb.kl.util.DigitalTwinJsonUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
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
    private RelationManager relationManager;
    @Resource
    private IBuilderTwinningVersionService twinningVersionService;
    @Resource
    private DigitalTwinJsonUtil digitalTwinJsonUtil;

    @Value("${minio.bucketNameTest}")
    private String bucketNameTest;

    @Override
    protected APIResponse<Object> unreleaseReal(String id) {
        BuilderTwinning builderTwinning = this.getById(id);
        if (builderTwinning == null) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "无数据！");
        }
        TwinningDefinition twinningDefinition = JSON.parseObject(builderTwinning.getData(), TwinningDefinition.class);
        // 关系校验
        if (relationManager.valid(twinningDefinition.alias())) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "存在引用关联关系！", relationManager.getBeRefersReference(twinningDefinition.alias()));
        }
        // 孪生体版本表（builder_twinning_version）当前启用版本变更为未启用状态
        LambdaUpdateWrapper<BuilderTwinningVersion> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(BuilderTwinningVersion::getTid, builderTwinning.getId());
        wrapper.set(BuilderTwinningVersion::getEnabled, false);
        twinningVersionService.update(wrapper);
        // 孪生体表（builder_twinning）删除
        this.removeById(builderTwinning.getId());
        // 删除缓存
        twinningManager.remove(builderTwinning.getId());
        // 删除关系
        relationManager.unmanage(twinningDefinition);
        return APIResponse.success();
    }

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
        entity.setName(definition.getName());
        entity.setParentId(definition.getParentId());
        entity.setCenter(definition.getCentre());
        String versionId = IdUtil.simpleUUID();
        entity.setVersionId(versionId);
        // TODO 记录当前用户id
        entity.setOwner("");
        String data = JSONObject.toJSONString(definition, SerializerFeature.DisableCircularReferenceDetect);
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
        // 缓存管理
        twinningManager.add(definition);
    }

    @Override
    protected void doRelationManager(BaseModelDefinition definition) {
        relationManager.manage(definition);
    }

//    @Deprecated
//    protected void doRelationManager2(BaseModelDefinition definition) {
//        TwinningDefinition twinningDefinition = (TwinningDefinition) definition;
////        BaseModelDefinition twinningDefinition = definition;
//        EntityReferencesDefinition entityReferences = twinningDefinition.getEntityReferences();
////        List<String> lineages = entityReferences.getLineages();
////        lineages.add(twinningDefinition.getId());
////        buildLineages(twinningDefinition, lineages);
//        // TODO
//        List<RelationshipDefinition> references = entityReferences.getReferences();
//        if (references.size() > 0) {
//            ReferenceNode referenceNode = new ReferenceNode();
//            referenceNode.setId(twinningDefinition.getId());
//            referenceNode.setName(twinningDefinition.getName());
//            referenceNode.setModelType(twinningDefinition.getModelType());
////            relationManager.get(referenceNode.alias());
//            for (RelationshipDefinition def : references) {
//                RelationNode relationNode = new RelationNode();
//                relationNode.setId(def.getModelId());
//                relationNode.setName(def.getModelName());
//                relationNode.setModelType(def.getModelType());
//                relationNode.setRelationshipType(def.getRelationshipType());
//                if (twinningManager.keySet().contains(relationNode.getId())) {
//                    relationNode.setRelease(true);
//                }
//                referenceNode.getRefers().put(relationNode.alias(), relationNode);
//            }
//            relationManager.add(referenceNode);
//        }
//    }

    /**
     * 构建继承血缘
     * @param twinningDefinition 当前孪生体模型定义
     * @param lineages 继承
     */
    private void buildLineages(TwinningDefinition twinningDefinition, List<String> lineages) {
        lineages.add(twinningDefinition.getId());
        if (ModelType.DigitalTwin.name().equals(twinningDefinition.getId())) {
            return;
        }
        String parentId = twinningDefinition.getParentId();
        if (StrUtil.isEmpty(parentId)) {
            log.error("存在错误的血缘关系！缺少父模型[id -> " + twinningDefinition.getId());
            return;
        }
        TwinningDefinition parentDefinition = (TwinningDefinition) twinningManager.get(parentId);
        buildLineages(parentDefinition, lineages);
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
    public BaseModelDefinition getAndBuildModelById(String id) {
        return twinningManager.getBuiltModelInAllScopesById(id);
    }

    @Override
    public List<BaseModelDefinition> listModelsByIds(List<String> ids) {
        List<BaseModelDefinition> list = new ArrayList<>();
        for (String id : ids) {
            BaseModelDefinition definition = twinningManager.getBuiltModelInAllScopesById(id);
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
    public JSONArray twinningTree(String pid, String center) {
        JSONArray dataArr = new JSONArray();
        return twinningTree(dataArr, pid, center);
    }

    public JSONArray twinningTree(JSONArray dataArr, String pid, String center) {
        // 内置
        Collection<TwinningDefinition> values = twinningManager.getParser().getCacheMap().values();
        List<String> builtinIds = new ArrayList<>();
        for (TwinningDefinition def : values) {
            if (pid.equals(def.getParentId())) {
                builtinIds.add(def.getId());
            }
        }
        List<TwinningDefinition> listData = new ArrayList<>();
        // 内置
        for (String tid : builtinIds) {
            TwinningDefinition twinningDefinition = (TwinningDefinition) twinningManager.getParser().twinningCache.get(tid);
            if (twinningDefinition != null) {
                listData.add(twinningDefinition);
            }
        }
        // 自定义
        LambdaQueryWrapper<BuilderTwinning> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BuilderTwinning::getParentId, pid);
        wrapper.eq(BuilderTwinning::getCenter, center);
        List<BuilderTwinning> list = this.list(wrapper);
        for (BuilderTwinning twinning : list) {
            TwinningDefinition twinningDefinition = (TwinningDefinition) twinningManager.get(twinning.getId());
            if (twinningDefinition != null) {
                listData.add(twinningDefinition);
            }
        }
        for (TwinningDefinition twinningDefinition : listData) {
            JSONObject eleObj = new JSONObject();
            eleObj.put("label", twinningDefinition.getName());
            eleObj.put("key", twinningDefinition.getId());
            eleObj.put("taskType", ModelType.DigitalTwin.name().toUpperCase());
            eleObj.put("taskCategory", "Twin");
            JSONArray subDataArr = new JSONArray();
            twinningTree(subDataArr, twinningDefinition.getId(), center);
            if (subDataArr.size() > 0) {
                eleObj.put("children", subDataArr);
            }
            dataArr.add(eleObj);
        }
        return dataArr;
    }

    @Deprecated
    public JSONArray twinningTree2(JSONArray dataArr, String pid, String center) {
        LambdaQueryWrapper<BuilderTwinning> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BuilderTwinning::getParentId, pid);
        wrapper.eq(BuilderTwinning::getCenter, center);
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
            twinningTree(subDataArr, twinningDefinition.getId(), center);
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