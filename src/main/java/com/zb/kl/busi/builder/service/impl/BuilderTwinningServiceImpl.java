package com.zb.kl.busi.builder.service.impl;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.busi.builder.entity.BuilderTwinning;
import com.zb.kl.busi.builder.manager.TwinningManager;
import com.zb.kl.busi.builder.mapper.BuilderTwinningMapper;
import com.zb.kl.busi.builder.service.IBuilderTwinningService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.kldtcommons.metadata.AspectDefinition;
import com.zb.kl.kldtcommons.metadata.BaseModelDefinition;
import com.zb.kl.kldtcommons.metadata.TwinningDefinition;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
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
    private ObjectMapper objectMapper;

    @Resource
    private TwinningManager twinningManager;

    @Override
    protected BaseModelDefinition toDefinitionObject(String text) {
        return TwinningDefinition.from(text);
    }

    @Override
    protected APIResponse<Boolean> checkParentModel(BaseModelDefinition currDefinition) {
        TwinningDefinition definition = (TwinningDefinition) currDefinition;
        String parentId = definition.getParentId();
        if (StrUtil.isNotEmpty(parentId) && !twinningManager.keySet().contains(parentId) && ! twinningManager.getParser().getCacheMap().containsKey(parentId)) {
            return APIResponse.failure(1, "The parent twin does not exist!");
        }
        return null;
    }

    @Override
    protected boolean saveDefinitionObject(BaseModelDefinition currDefinition) {
        BuilderTwinning entity = new BuilderTwinning();
        entity.setId(currDefinition.getId());
        entity.setAbility(currDefinition.getCentre());
        entity.setOwner("");
        entity.setData(JSONObject.toJSONString(currDefinition));
        entity.setCreateTime(LocalDateTime.now());
        entity.setUpdateTime(LocalDateTime.now());
        return this.save(entity);
    }

    @Override
    protected BaseModelDefinition buildFull(BaseModelDefinition currDefinition) {
        return twinningManager.build(currDefinition);
    }

    @Override
    protected void doManager(BaseModelDefinition definition) {
        // 缓存管理 TODO 此处已存在缓存需增加版本   孪生体模型版本递增，数字模型暂无版本概念
        twinningManager.add(definition);
    }

    public static void main(String[] args) {
        TwinningDefinition definition = new TwinningDefinition();
        definition.setParentId("11111232");
        new BuilderTwinningServiceImpl().buildFull(definition);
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
}