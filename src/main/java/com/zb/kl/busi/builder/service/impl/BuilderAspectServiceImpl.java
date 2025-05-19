package com.zb.kl.busi.builder.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.zb.kl.busi.builder.entity.BuilderAspect;
import com.zb.kl.busi.builder.manager.AspectManager;
import com.zb.kl.busi.builder.manager.RelationManager;
import com.zb.kl.kldtmetadata.types.relation.RelationNode;
import com.zb.kl.busi.builder.manager.TwinningManager;
import com.zb.kl.busi.builder.mapper.BuilderAspectMapper;
import com.zb.kl.busi.builder.service.IBuilderAspectService;
import com.zb.kl.busi.builder.service.ICallService;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.kldtmetadata.metadata.AspectDefinition;
import com.zb.kl.kldtmetadata.metadata.BaseModelDefinition;
import com.zb.kl.kldtmetadata.metadata.TwinningDefinition;
import com.zb.kl.kldtmetadata.types.AspectType;
import com.zb.kl.kldtmetadata.types.ModelType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import com.zb.kl.common.APIResponse;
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
public class BuilderAspectServiceImpl extends ModelServiceImpl<BuilderAspectMapper, BuilderAspect> implements IBuilderAspectService {

    @Resource
    private AspectManager aspectManager;
    @Resource
    private TwinningManager twinningManager;
    @Resource
    private RelationManager relationManager;
    @Resource
    private ICallService callService;

    /**
     * 查找出所有此模型（数字模型）变更操作影响到的关联模型（孪生体模型）
     * 重新构建所有查找出的模型
     * 根据是否被数字线程使用进行分组
     * 发送预更新指令
     * 根据预更新结果来进行更新操作还是回滚操作
     * 更新操作（包含更新数字模型数据库表和缓存）
     * 回滚操作
     * @param definition 需要更新的新模型定义（数字模型）
     * @return 响应
     */
    @Override
    protected APIResponse<Object> mainUpgrade(BaseModelDefinition definition) {
        // 数字模型更新时也得构建
        BaseModelDefinition fullDefinition = this.buildFull(definition);
        if (fullDefinition == null) {
            log.info("更新操作时，当前数字模型构建失败！id:" + definition.getId());
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "操作失败：更新时构建操作失败！");
        }
        AspectDefinition aspectDefinition = (AspectDefinition) fullDefinition;
        log.info("enter BuilderAspectServiceImpl.mainUpgrade():aspectDefinition = {}", JSONObject.toJSONString(aspectDefinition));

        JSONArray beRefersReferenceArr = relationManager.getBeRefersReferenceByModelType(aspectDefinition.alias(), ModelType.DigitalTwin);
        List<TwinningDefinition> fullDefinitionList = new ArrayList<>();
        for (int i = 0; i < beRefersReferenceArr.size(); i++) {
            RelationNode relationNode = (RelationNode) beRefersReferenceArr.get(i);
            TwinningDefinition twinningDefinition = (TwinningDefinition) twinningManager.get(relationNode.getId());
            if (twinningDefinition == null) {
                log.error("对应关系节点与孪生体定义模型缓存不一致！relationNode.getId():" + relationNode.getId());
                return APIResponse.failure(ResponseCode.FAILED.getCode(), "操作失败：对应关系节点与孪生体定义模型缓存不一致！");
            }
            fullDefinitionList.add(twinningDefinition);
        }
        //
        // 寻址、已上线分组的孪生体模型进行数据组装并上传MinIO、并发送预更新指令
        APIResponse<Map<String, List<TwinningDefinition>>> response = callService.tryOperation(fullDefinitionList, aspectDefinition);
        if (ResponseCode.SUCCESS.getCode().equals(response.getCode())) {
            // 预更新成功则发送激活指令
            callService.confirmOperation(response.getData());
            // 更新数字模型库表
            this.saveDefinitionObject(definition);
            // 更新数字模型缓存
            this.doManager(aspectDefinition);
        } else {
            // 预更新失败则回滚   删除MinIO上update_开头对象
            callService.cancelOperation(response.getData());
            return APIResponse.failure(ResponseCode.FAILED.getCode(), response.getMsg());
        }
        return APIResponse.success();
    }

    @Override
    protected APIResponse<Object> mainDeleteByCode(String code) {
        BaseModelDefinition baseModelDefinition = aspectManager.getByCode(code);
        if (baseModelDefinition != null) {
            return mainDelete(baseModelDefinition.getId());
        } else {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "参数[code]错误：对应的数字模型不存在！");
        }
    }

    /**
     * 查询当前id对应的数字模型是否存在
     * 当前数字模型是否被孪生体模型使用
     * 删除数字模型对应库表数据
     * 删除对应缓存
     * 删除对应关系
     * @param id 模型id（数字模型）
     * @return 响应
     */
    @Override
    protected APIResponse<Object> mainDelete(String id) {
        BuilderAspect builderAspect = this.getById(id);
        if (builderAspect == null) {
            return APIResponse.success(ResponseCode.SUCCESS.getCode(), "参数错误：对应的数字模型不存在！");
        }
        AspectDefinition aspectDefinition = AspectDefinition.from(builderAspect.getData());
        JSONArray beRefersReferenceArr = relationManager.getBeRefersReferenceByModelType(aspectDefinition.alias(), ModelType.DigitalTwin);
        if (!beRefersReferenceArr.isEmpty()) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "操作失败：对应的数字模型被孪生体模型使用，请先解除关系！");
        }
        this.removeById(id);
        aspectManager.remove(id);
        relationManager.remove(aspectDefinition.alias());
        return APIResponse.success();
    }

    @Override
    public boolean checkIfUpgrade(String definitionId) {
        return aspectManager.get(definitionId) != null;
    }

    @Override
    protected APIResponse<Object> unreleaseReal(String id) {
        return null;
    }

    @Override
    protected Class<?> getDefinitionClass() {
        return AspectDefinition.class;
    }

    @Override
    protected BaseModelDefinition toDefinitionObject(String text) {
        return AspectDefinition.from(text);
    }

    @Override
    protected APIResponse<BaseModelDefinition> checkParentModel(BaseModelDefinition currDefinition) {
        return null;
    }

    @Override
    protected Object saveDefinitionObject(BaseModelDefinition currDefinition) {
        AspectDefinition aspectDefinition = (AspectDefinition) currDefinition;
        BuilderAspect entity = this.getById(aspectDefinition.getId());
        if (entity == null) {
            entity = new BuilderAspect();
            entity.setCreateTime(LocalDateTime.now());
        }
        entity.setId(aspectDefinition.getId());
        entity.setCode(aspectDefinition.getCode());
        entity.setName(aspectDefinition.getName());
        entity.setCategory(Objects.requireNonNull(AspectType.from(aspectDefinition.getCategory())).getName());
        entity.setAbility(aspectDefinition.getCentre());
        entity.setOwner("");
        entity.setData(JSONObject.toJSONString(aspectDefinition));
        entity.setUpdateTime(LocalDateTime.now());
        return this.saveOrUpdate(entity);
    }

    @Override
    protected BaseModelDefinition buildFull(BaseModelDefinition currDefinition) {
        return aspectManager.build(currDefinition);
    }

    @Override
    protected void doManager(BaseModelDefinition definition) {
        aspectManager.add(definition);
    }

    @Override
    protected void doRelationManager(BaseModelDefinition definition) {
        // TODO
        log.info("数字模型关系初始化 => " + JSONObject.toJSONString(definition));
        relationManager.saveOrUpdate(definition);
    }

    @Override
    public BaseModelDefinition toDefinition(BuilderAspect builderAspect) {
        return AspectDefinition.from(builderAspect.getData());
    }

    @Override
    public List<BaseModelDefinition> listModelsAll() {
        List<BaseModelDefinition> list = this.listBuiltinModels();
        list.addAll(this.listModels());
        return list;
    }

    @Override
    public List<BaseModelDefinition> listBuiltinModels() {
        Set<String> keySet = aspectManager.getInternalManager().keySet();
        List<BaseModelDefinition> data = new ArrayList<>();
        for (String key : keySet) {
            if (!ModelType.AspectModel.name().equalsIgnoreCase(key)) {
                data.add((AspectDefinition) aspectManager.getInternalManager().get(key));
            }
        }
        return data;
    }

    @Override
    public BaseModelDefinition getBuiltinModelById(String id) {
        return (AspectDefinition) aspectManager.getInternalManager().get(id);
    }

    @Override
    public List<BaseModelDefinition> listModels() {
        return new ArrayList<>(aspectManager.values());
    }

    @Override
    public BaseModelDefinition getModelById(String id) {
        return aspectManager.get(id);
    }

    @Override
    public BaseModelDefinition getModelByCode(String code) {
        return aspectManager.getByCode(code);
    }

    @Override
    public BaseModelDefinition getAndBuildModelById(String id) {
        return aspectManager.getBuiltModelInAllScopesById(id);
    }

    @Override
    public BaseModelDefinition getAndBuildModelByCode(String code) {
        return aspectManager.getBuiltModelInAllScopesByCode(code);
    }

    @Override
    public List<BaseModelDefinition> listModelsByIds(List<String> ids) {
        List<BaseModelDefinition> list = new ArrayList<>();
        for (String id : ids) {
            BaseModelDefinition definition = aspectManager.getBuiltModelInAllScopesById(id);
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
            BaseModelDefinition definition = aspectManager.getBuiltModelInAllScopesByCode(code);
            if (definition != null) {
                list.add(definition);
            }
        }
        return list;
    }
}