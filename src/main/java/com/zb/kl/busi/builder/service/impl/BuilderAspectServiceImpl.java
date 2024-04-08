package com.zb.kl.busi.builder.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.zb.kl.busi.builder.entity.BuilderAspect;
import com.zb.kl.busi.builder.manager.AspectManager;
import com.zb.kl.busi.builder.mapper.BuilderAspectMapper;
import com.zb.kl.busi.builder.service.IBuilderAspectService;
import com.zb.kl.kldtcommons.metadata.AspectDefinition;
import com.zb.kl.kldtcommons.metadata.BaseModelDefinition;
import com.zb.kl.kldtcommons.types.ModelType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import com.zb.kl.common.APIResponse;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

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
public class BuilderAspectServiceImpl extends ModelServiceImpl<BuilderAspectMapper, BuilderAspect> implements IBuilderAspectService {

    @Resource
    private AspectManager aspectManager;

    @Override
    protected APIResponse<Object> mainUpgrade(BaseModelDefinition definition) {
        return null;
    }

    @Override
    protected APIResponse<Object> mainDelete(String text) {
        return null;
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
        BuilderAspect entity = this.getById(currDefinition.getId());
        if (entity == null) {
            entity = new BuilderAspect();
            entity.setCreateTime(LocalDateTime.now());
        }
        entity.setId(currDefinition.getId());
        entity.setAbility(currDefinition.getCentre());
        entity.setOwner("");
        entity.setData(JSONObject.toJSONString(currDefinition));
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
    }

    @Override
    public List<BaseModelDefinition> listModelsAll() {
        List<BaseModelDefinition> list = this.listBuiltinModels();
        list.addAll(this.listModels());
        return list;
    }

    @Override
    public List<BaseModelDefinition> listBuiltinModels() {
        Set<String> keySet = aspectManager.getParser().getCacheMap().keySet();
        List<BaseModelDefinition> data = new ArrayList<>();
        for (String key : keySet) {
            if (!ModelType.AspectModel.name().equalsIgnoreCase(key)) {
                data.add((AspectDefinition) aspectManager.getParser().getCacheMap().get(key));
            }
        }
        return data;
    }

    @Override
    public BaseModelDefinition getBuiltinModelById(String id) {
        return (AspectDefinition) aspectManager.getParser().getCacheMap().get(id);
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
    public BaseModelDefinition getAndBuildModelById(String id) {
        return aspectManager.getBuiltModelInAllScopesById(id);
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
}