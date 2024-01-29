package com.zb.kl.busi.builder.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.zb.kl.busi.builder.entity.BuilderAspect;
import com.zb.kl.busi.builder.entity.BuilderTwinning;
import com.zb.kl.busi.builder.mapper.BuilderAspectMapper;
import com.zb.kl.busi.builder.service.IBuilderAspectService;
import com.zb.kl.kldtcommons.metadata.AspectDefinition;
import com.zb.kl.kldtcommons.metadata.BaseModelDefinition;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import com.zb.kl.common.APIResponse;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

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

    @Override
    protected BaseModelDefinition toDefinitionObject(String text) {
        return AspectDefinition.from(text);
    }

    @Override
    protected APIResponse<Boolean> checkParentModel(BaseModelDefinition currDefinition) {
        return null;
    }

    @Override
    protected boolean saveDefinitionObject(BaseModelDefinition currDefinition) {
        BuilderAspect entity = new BuilderAspect();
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
        AspectDefinition definition = (AspectDefinition) currDefinition;
        // 获取内置数字模型
        AspectDefinition baseAspectDefinition = null;
        return definition.build(baseAspectDefinition);
    }
}