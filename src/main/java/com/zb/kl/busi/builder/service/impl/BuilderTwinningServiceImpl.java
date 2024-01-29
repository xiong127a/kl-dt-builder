package com.zb.kl.busi.builder.service.impl;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.zb.kl.busi.builder.entity.BuilderAspect;
import com.zb.kl.busi.builder.entity.BuilderTwinning;
import com.zb.kl.busi.builder.mapper.BuilderAspectMapper;
import com.zb.kl.busi.builder.mapper.BuilderTwinningMapper;
import com.zb.kl.busi.builder.service.IBuilderAspectService;
import com.zb.kl.busi.builder.service.IBuilderTwinningService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.kldtcommons.metadata.AspectDefinition;
import com.zb.kl.kldtcommons.metadata.BaseModelDefinition;
import com.zb.kl.kldtcommons.metadata.TwinningDefinition;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.formula.functions.T;
import org.springframework.stereotype.Service;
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
public class BuilderTwinningServiceImpl extends ModelServiceImpl<BuilderTwinningMapper, BuilderTwinning> implements IBuilderTwinningService {

    @Override
    protected BaseModelDefinition toDefinitionObject(String text) {
        return AspectDefinition.from(text);
    }

    @Override
    protected APIResponse<Boolean> checkParentModel(BaseModelDefinition currDefinition) {
        TwinningDefinition definition = (TwinningDefinition) currDefinition;
        String parentId = definition.getParentId();
        if (StrUtil.isNotEmpty(parentId) && !builderManager.getIdKeys().contains(parentId)) {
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
        TwinningDefinition definition = (TwinningDefinition) currDefinition;
        // 获取内置数字模型
        TwinningDefinition baseAspectDefinition = null;
        return definition.build(baseAspectDefinition);
    }

    public static void main(String[] args) {
        TwinningDefinition definition = new TwinningDefinition();
        definition.setParentId("11111232");
        new BuilderTwinningServiceImpl().buildFull(definition);
    }
}