package com.zb.kl.busi.builder.manager;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.zb.kl.kldtmetadata.metadata.AspectDefinition;
import com.zb.kl.kldtmetadata.metadata.BaseModelDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLAspectModel;
import com.zb.kl.kldtmetadata.types.AspectType;
import com.zb.kl.kldtmetadata.types.LLMType;
import com.zb.kl.kldtskeleton.parser.managers.InternalAspectManager;
import com.zb.kl.kldtskeleton.skeleton.AspectModel;
import com.zb.kl.kldtskeleton.skeleton.ChatModel;
import com.zb.kl.kldtskeleton.skeleton.DataTableModel;
import com.zb.kl.kldtskeleton.skeleton.LLMModel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;

/**
 * 数字模型管理器 *
 * @author qianyue
 * @since 2024-01-31
 */
@Slf4j
@Component
public class AspectManager extends BuilderManager {

    @Resource
    private InternalAspectManager internalAspectManager;

    public InternalAspectManager getInternalManager() {
        return internalAspectManager;
    }

    @Override
    public BaseModelDefinition getBuiltModelInAllScopesById(String id) {
        // 内置模型，不需要构建
        AspectDefinition builtinDefinition = internalAspectManager.get(id);
        if (builtinDefinition != null) {
//            if (ModelType.AspectModel.name().equalsIgnoreCase(builtinDefinition.getId())) {
//                return builtinDefinition;
//            }
//            return this.build(builtinDefinition);
            return builtinDefinition;
        }
        // 自定义模型，不需要构建
//        return this.getAndBuildById(id);
        return this.get(id);
    }

    @Override
    public BaseModelDefinition getBuiltModelInAllScopesByCode(String code) {
        // 内置模型，不需要构建（内置模型id\code\name一致，可以互查）
        AspectDefinition builtinDefinition = internalAspectManager.get(code);
        if (builtinDefinition != null) {
            return builtinDefinition;
        }
        return this.getByCode(code);
    }

    @Override
    public String getCode(BaseModelDefinition definition) {
        return definition.getCode();
    }

    @Override
    public BaseModelDefinition build(BaseModelDefinition currDefinition) {
        if (currDefinition == null) {
            return null;
        }

        AspectDefinition definition = (AspectDefinition) currDefinition;
        String category = definition.getCategory();
        if (StrUtil.isBlank(category)) {
            return null;
        }
        AspectDefinition baseDefinition;
        AspectType from = AspectType.from(category);
        if (AspectType.DATA_TABLE.equals(from)) {
            baseDefinition = internalAspectManager.get(this.getAspectModelName(DataTableModel.class));
        } else if (AspectType.LLM.equals(from)) {
            LLMType llmType = definition.getLlmType();
            if (LLMType.TEXT.equals(llmType)) {
                baseDefinition = internalAspectManager.get(this.getAspectModelName(LLMModel.class));
            } else if (LLMType.CHAT.equals(llmType)) {
                baseDefinition = internalAspectManager.get(this.getAspectModelName(ChatModel.class));
            } else {
                return null;
            }
        } else {
            baseDefinition = internalAspectManager.get(this.getAspectModelName(AspectModel.class));
        }
        if (baseDefinition == null) {
            log.error("内置数字模型不存在！请检查内置数字模型扫描模块！");
            return null;
        }
        // 获取内置数字模型
        return definition.build(baseDefinition);
    }

    private String getAspectModelName(Class<?> modelClass) {
        KLAspectModel annotation = modelClass.getAnnotation(KLAspectModel.class);
        return annotation != null ? annotation.code() : null;
    }

    /**
     * 根据id数组获取多个数字模型（数组）
     * @param aspectIds id数组
     * @return 多个数字模型（数组）
     */
    public JSONArray getAspectArray(String... aspectIds) {
        assert aspectIds != null;
        JSONArray aspectArr = new JSONArray();
        for (String aspectId : aspectIds) {
            AspectDefinition aspectDefinition = (AspectDefinition) this.getAndBuildById(aspectId);
            String s = JSONObject.toJSONString(aspectDefinition);
            aspectDefinition = JSONObject.parseObject(s, AspectDefinition.class);
            aspectArr.add(aspectDefinition);
        }
        return aspectArr;
    }
}
