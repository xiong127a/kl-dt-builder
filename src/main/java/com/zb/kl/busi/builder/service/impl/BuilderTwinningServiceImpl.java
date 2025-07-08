package com.zb.kl.busi.builder.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.zb.kl.busi.builder.entity.BuilderRelation;
import com.zb.kl.busi.builder.entity.BuilderTwinningVersion;
import com.zb.kl.busi.builder.manager.*;
import com.zb.kl.busi.builder.service.*;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.kldtcommons.entity.BuilderTwinning;
import com.zb.kl.kldtmetadata.metadata.*;
import com.zb.kl.kldtmetadata.types.BaseObject;
import com.zb.kl.kldtmetadata.types.ModelType;
import com.zb.kl.kldtmetadata.types.OriginType;
import com.zb.kl.kldtmetadata.types.RelationshipType;
import com.zb.kl.kldtcommons.utils.response.RC;
import com.zb.kl.kldtmetadata.types.relation.RelationNode;
import com.zb.kl.kldtskeleton.mapper.BuilderTwinningMapper;
import com.zb.kl.util.DigitalTwinJsonUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;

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
//@DS("igniteBuilder")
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
    @Resource
    private ICallService callService;
    @Resource
    private IBuilderRelationService builderRelationService;
    @Resource
    private IExecutorService executorService;

    @Value("${minio.bucketNameTest}")
    private String bucketNameTest;

    protected APIResponse<Object> mainUpgrade(BaseModelDefinition definition) {
        TwinningDefinition twinningDefinition = (TwinningDefinition) definition;
        // 查找出所有此孪生体变更操作影响到的关联孪生体
        // And 重新构建所有查找出的孪生体
        List<TwinningDefinition> fullDefinitionList = getUpgradeModelList(twinningDefinition);

        Object result = null;
        if (!fullDefinitionList.isEmpty()) {
            APIResponse<Map<String, List<TwinningDefinition>>> response = callService.tryOperation(fullDefinitionList, null);
            if (ResponseCode.SUCCESS.getCode().equals(response.getCode())) {
                // 预更新成功则发送激活指令
                APIResponse<Object> confirmResp = callService.confirmOperation(response.getData());
                // 待定：此处响应结果失败是否需要做回滚
                if (ResponseCode.SUCCESS.getCode().equals(confirmResp.getCode())) {
                    result = this.localUpgradeOperation(definition, fullDefinitionList);
                }
            } else {
                // 预更新失败则回滚   删除MinIO上update_开头对象
                callService.cancelOperation(response.getData());
                return APIResponse.failure(ResponseCode.FAILED.getCode(), response.getMsg());
            }
        }
        return APIResponse.success(result);
    }

//    @Override
//    protected APIResponse<Object> mainUpgrade2(BaseModelDefinition definition) {
//        TwinningDefinition twinningDefinition = (TwinningDefinition) definition;
//        // 查找出所有此孪生体变更操作影响到的关联孪生体
//        // And 重新构建所有查找出的孪生体
//        List<TwinningDefinition> fullDefinitionList = getUpgradeModelList(twinningDefinition);
//        // 根据是否被数字线程使用进行分组
//        Map<String, Map<String, List<TwinningDefinition>>> groupMap = callService.group(fullDefinitionList);
//        // - 已上线分组（按数字线程区分）
//        Map<String, List<TwinningDefinition>> onlineMap = groupMap.get("online");
//        // - 非已上线分组（只有other一个key）
//        Map<String, List<TwinningDefinition>> otherMap = groupMap.get("other");
//        // 寻址、已上线分组的孪生体模型进行数据组装并上传MinIO、并发送预更新指令
//        Object result = null;
//        if (onlineMap.size() > 0) {
//            APIResponse<Object> response = callService.tryOperation(onlineMap, null);
//            if (ResponseCode.SUCCESS.getCode().equals(response.getCode())) {
//                // 预更新成功则发送激活指令
//                callService.confirmOperation(onlineMap, null);
//                /*
//                 与已上线状态的数字线程关联的孪生体分组
//                 - 变更的孪生体本体需要更新缓存（已构建定义）、数据库（未构建定义）、关系
//                 - 与变更的孪生体相关联的孪生体需要更新缓存（已构建定义）、关系
//                 已上线状态的数字线程不相关联的孪生体分组
//                 - 变更的孪生体本体需要更新缓存（已构建定义）、数据库（未构建定义）、关系
//                 - 与变更的孪生体相关联的孪生体需要更新缓存（已构建定义）、关系
//                 */
//                // 找出当前需要变更的孪生体本体，更新库，其它孪生体操作一致
//                // 此处全部是已构建的孪生体
//                List<TwinningDefinition> allUpgradeFullDefinition = new ArrayList<>();
//                onlineMap.values().forEach(allUpgradeFullDefinition::addAll);
//                otherMap.values().forEach(allUpgradeFullDefinition::addAll);
//                result = this.localUpgradeOperation(definition, allUpgradeFullDefinition);
//            } else {
//                // 预更新失败则回滚   删除MinIO上update_开头对象
//                callService.cancelOperation(onlineMap);
//                return APIResponse.failure(ResponseCode.FAILED.getCode(), response.getMsg());
//            }
//        } else {
//            // 找出当前需要变更的孪生体本体，更新库，其它孪生体操作一致
//            // 此处全部是已构建的孪生体
//            List<TwinningDefinition> allUpgradeFullDefinition = new ArrayList<>();
//            otherMap.values().forEach(allUpgradeFullDefinition::addAll);
//            result = this.localUpgradeOperation(definition, allUpgradeFullDefinition);
//        }
//        return APIResponse.success(result);
//    }

    /**
     * 构建模块本地升级操作
     * @param definition 需要更新的孪生体模型定义（主）
     * @param allUpgradeFullDefinition 所有关联的需要更新的完整孪生体模型定义
     * @return 孪生体版本号
     */
    private Object localUpgradeOperation(BaseModelDefinition definition, List<TwinningDefinition> allUpgradeFullDefinition) {
        Object result = null;
        // 此处全部是已构建的孪生体
        for (TwinningDefinition fullDefinition : allUpgradeFullDefinition) {
            // 是否为当前变更的孪生体本体
            if (fullDefinition.getId().equalsIgnoreCase(definition.getId())) {
                // 存入数据库返回版本号
                result = this.saveDefinitionObject(definition);
            }
            // 缓存管理
            this.doManager(fullDefinition);
            // 关系管理
            this.doRelationManager(definition);
        }
        return result;
    }

    @Override
    protected APIResponse<Object> mainDeleteByCode(String code) {
        BaseModelDefinition baseModelDefinition = twinningManager.getByCode(code);
        if (baseModelDefinition != null) {
            return mainDelete(baseModelDefinition.getId());
        } else {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "参数[code]错误：对应的孪生体模型不存在！");
        }
    }

    @Override
    protected APIResponse<Object> mainDelete(String id) {
        // 当前孪生体与数字线程有关系则不删除，返回操作失败
        LambdaQueryWrapper<BuilderRelation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BuilderRelation::getReferId, id);
        List<BuilderRelation> list = builderRelationService.list(wrapper);
        if (!list.isEmpty()) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "操作失败：该孪生体模型已被数字线程使用！");
        }
        // 当前孪生体有子孪生体则不删除，返回操作失败
        LambdaQueryWrapper<BuilderTwinning> twinWrapper = new LambdaQueryWrapper<>();
        twinWrapper.eq(BuilderTwinning::getParentId, id);
        List<BuilderTwinning> twinList = this.list(twinWrapper);
        if (!twinList.isEmpty()) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "操作失败：该孪生体模型存在子孪生体！");
        }
        BuilderTwinning builderTwinning = this.getById(id);
        if (builderTwinning == null) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "操作失败：参数错误，对应的孪生体模型不存在！");
        }
        // 删除孪生体模型表
        this.removeById(id);
        // 删除孪生体模型版本表
        LambdaQueryWrapper<BuilderTwinningVersion> versionWrapper = new LambdaQueryWrapper<>();
        versionWrapper.eq(BuilderTwinningVersion::getTid, id);
        twinningVersionService.remove(versionWrapper);
        // 删除缓存
        twinningManager.remove(id);
        // 删除关系
        relationManager.remove(TwinningDefinition.from(builderTwinning.getData()));
        return APIResponse.success();
    }

    private List<TwinningDefinition> getUpgradeModelList(TwinningDefinition definition) {
        // 现阶段只查找当前孪生体的子孪生体
        return descendant(definition);
    }

    /**
     * 查找当前孪生体的所有子孙后代孪生体
     * @param definition 当前孪生体模型定义
     * @return 所有子孙后代孪生体
     */
    private List<TwinningDefinition> descendant(TwinningDefinition definition) {
        List<TwinningDefinition> data = new ArrayList<>();
        BaseModelDefinition fullDefinition = this.buildFull(definition);
        if (fullDefinition == null) {
            log.info("更新操作时，当前孪生体构建失败！");
            return null;
        }
        TwinningDefinition fullTwinningDefinition = (TwinningDefinition) fullDefinition;
        data.add(fullTwinningDefinition);
        return descendant(fullTwinningDefinition, data);
    }

    /**
     * 查找当前孪生体的所有子孙后代孪生体
     * @param fullDefinition 当前完整的孪生体模型定义 （构建后的完整定义）
     * @param data 数据容器（返回值）
     * @return 所有子孙后代孪生体
     */
    private List<TwinningDefinition> descendant(TwinningDefinition fullDefinition, List<TwinningDefinition> data) {
        JSONArray beRefersReference = relationManager.getBeRefersReference(fullDefinition.alias());
        for (Object o : beRefersReference) {
            RelationNode relationNode = (RelationNode) o;
            // 判断是否是继承关系（是当前孪生体的子孪生体）
            if (RelationshipType.GENERALIZATION.name().equalsIgnoreCase(relationNode.getRelationshipType().name())
                    && ModelType.DigitalTwin.name().equalsIgnoreCase(relationNode.getModelType().name())) {
//                TwinningDefinition oldTwinningDefinition = (TwinningDefinition) twinningManager.get(relationNode.getId());
//                TwinningDefinition copyOldTwinningDefinition = JSON.parseObject(JSON.toJSONString(oldTwinningDefinition), TwinningDefinition.class);

                // 判断当前孪生体的子类是否包含当前孪生体及其父孪生体链
                List<String> lineages = fullDefinition.getEntityReferences().getLineages();
                if (lineages.contains(relationNode.getCode())) {
                    log.error("当前孪生体的子孪生体数据不合法，子是自己或父！当前孪生体血缘链：{}, 当前孪生体的子孪生体Code：{}", lineages.toString(), relationNode.getCode());
                    continue;
                }
                // 取子孪生体模型的原始定义（未构建定义）
                BuilderTwinning builderTwinning = this.getById(relationNode.getId());
                if (builderTwinning == null) {
                    log.error("当前孪生体[{}]关系中的子孪生体[{}]不存在！请检查！", fullDefinition.getCode(), relationNode.getCode());
                    continue;
                }
                TwinningDefinition oldTwinningDefinition = TwinningDefinition.from(builderTwinning.getData());
                TwinningDefinition buildOldTwinningDefinition = oldTwinningDefinition.build(fullDefinition);
                if (buildOldTwinningDefinition == null) {
                    log.info("更新操作时，当前孪生体构建失败！");
                    return null;
                }
                data.add(buildOldTwinningDefinition);
                descendant(buildOldTwinningDefinition, data);
            }
        }
        return data;
    }

    @Override
    public boolean checkIfUpgrade(String definitionId) {
        return twinningManager.get(definitionId) != null;
    }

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
        relationManager.remove(twinningDefinition);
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
        if (StrUtil.isNotEmpty(parentId) && !twinningManager.keySet().contains(parentId) && ! twinningManager.getInternalManager().containsKey(parentId)) {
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
        entity.setCode(definition.getCode());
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
        // 内置孪生体暂不进行缓存管理
//        if (OriginType.Builtin.equals(definition.getOriginType())) {
//            return;
//        }
        // 缓存管理
        twinningManager.add(definition);
    }

    @Override
    protected void doRelationManager(BaseModelDefinition definition) {
        // 内置孪生体暂不进行关系管理
        if (OriginType.Builtin.equals(definition.getOriginType())) {
            return;
        }
        relationManager.saveOrUpdate(definition);
    }

    @Override
    public BaseModelDefinition toDefinition(BuilderTwinning builderTwinning) {
        return TwinningDefinition.from(builderTwinning.getData());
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
        return new ArrayList<>(twinningManager.getInternalManager().values());
    }

    @Override
    public BaseModelDefinition getBuiltinModelById(String id) {
        return (TwinningDefinition) twinningManager.getInternalManager().get(id);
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
    public BaseModelDefinition getAndBuildModelByCode(String code) {
        return twinningManager.getBuiltModelInAllScopesByCode(code);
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
    public List<BaseModelDefinition> listModelsByCodes(List<String> codes) {
        List<BaseModelDefinition> list = new ArrayList<>();
        for (String code : codes) {
            BaseModelDefinition definition = twinningManager.getBuiltModelInAllScopesByCode(code);
            if (definition != null) {
                list.add(definition);
            }
        }
        return list;
    }

    @Override
    public boolean deleteAll() {
        // TODO ```````````````````````````````````````
        LambdaQueryWrapper<BuilderTwinning> twinningWrapper = new LambdaQueryWrapper<>();
        this.remove(twinningWrapper);
        return super.deleteAll();
    }

    @Override
    protected APIResponse<Object> mainRelease(BaseModelDefinition definition) {
        APIResponse<Object> response = super.mainRelease(definition);
        if (!ResponseCode.SUCCESS.getCode().equals(response.getCode())) {
            return response;
        }
        // 构建完整模型
        BaseModelDefinition fullDefinition = this.buildFull(definition);
        executorService.collectSend((TwinningDefinition) fullDefinition, fullDefinition.getCode(), null);
        return response;
    }

    /**
     * 恢复当前所有孪生体到引擎中（默认引擎没有可执行孪生体实例）
     * @return 响应
     */
    public APIResponse<Object> restoreRelease() {
        List<BuilderTwinning> list = this.list();
        for (BuilderTwinning builderTwinning : list) {
            TwinningDefinition definition = JSON.parseObject(builderTwinning.getData(), TwinningDefinition.class);
            BaseModelDefinition fullDefinition = this.buildFull(definition);
            executorService.collectSend((TwinningDefinition) fullDefinition, fullDefinition.getCode(), null);
        }
        return APIResponse.success();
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
        Collection<TwinningDefinition> values = twinningManager.getInternalManager().values();
        List<String> builtinIds = new ArrayList<>();
        for (TwinningDefinition def : values) {
            if (pid.equals(def.getParentId())) {
                builtinIds.add(def.getId());
            }
        }
        List<TwinningDefinition> listData = new ArrayList<>();
        // 内置
        for (String tid : builtinIds) {
            TwinningDefinition twinningDefinition = (TwinningDefinition) twinningManager.getInternalManager().get(tid);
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
            eleObj.put("name", twinningDefinition.getName());
            eleObj.put("code", twinningDefinition.getCode());
            eleObj.put("key", twinningDefinition.getId());
            eleObj.put("taskType", ModelType.DigitalTwin.name().toUpperCase());
            eleObj.put("taskCategory", "Twin");
            JSONArray subDataArr = new JSONArray();
            twinningTree(subDataArr, twinningDefinition.getId(), center);
            if (!subDataArr.isEmpty()) {
                eleObj.put("children", subDataArr);
            }
            dataArr.add(eleObj);
        }
        return dataArr;
    }

    @Override
    public JSONArray twinningTree(String pid, int originType, boolean isChild) {
        JSONArray dataArr = new JSONArray();
        return twinningTree(dataArr, pid, originType, isChild);
    }

    public JSONArray twinningTree(JSONArray dataArr, String pid, int originType, boolean isChild) {
        List<TwinningDefinition> listData = new ArrayList<>();
        if (originType == 0 || originType >= 2) {
            // 内置
            Collection<TwinningDefinition> values = twinningManager.getInternalManager().values();
            Set<String> builtinIds = new HashSet<>();
            for (TwinningDefinition def : values) {
                if (pid.equals(def.getParentId()) || (StrUtil.isEmpty(pid) && StrUtil.isEmpty(def.getParentId()))) {
                    builtinIds.add(def.getCode());
                }
            }
            // 内置
            for (String tid : builtinIds) {
                TwinningDefinition twinningDefinition = twinningManager.getInternalManager().get(tid);
                if (twinningDefinition != null) {
                    listData.add(twinningDefinition);
                }
            }
        }
        if (originType == 1 || originType >= 2) {
            // 自定义
            LambdaQueryWrapper<BuilderTwinning> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(BuilderTwinning::getParentId, pid);
            List<BuilderTwinning> list = this.list(wrapper);
            for (BuilderTwinning twinning : list) {
                TwinningDefinition twinningDefinition = (TwinningDefinition) twinningManager.get(twinning.getId());
                if (twinningDefinition != null) {
                    listData.add(twinningDefinition);
                }
            }
        }
        for (TwinningDefinition twinningDefinition : listData) {
            JSONObject eleObj = new JSONObject();
            eleObj.put("label", twinningDefinition.getName());
            eleObj.put("name", twinningDefinition.getName());
            eleObj.put("code", twinningDefinition.getCode());
            eleObj.put("id", twinningDefinition.getId());
            eleObj.put("originType", twinningDefinition.getOriginType());
            eleObj.put("description", twinningDefinition.getDescription());
            eleObj.put("parentId", twinningDefinition.getParentId());
            // 元定义上没有序号，是否增加
//            eleObj.put("ordinal", twinningDefinition.get)
            if (isChild) {
                JSONArray subDataArr = new JSONArray();
                twinningTree(subDataArr, twinningDefinition.getId(), originType, true);
                if (!subDataArr.isEmpty()) {
                    eleObj.put("children", subDataArr);
                }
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

