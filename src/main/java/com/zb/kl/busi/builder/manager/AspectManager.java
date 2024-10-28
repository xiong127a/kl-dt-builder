package com.zb.kl.busi.builder.manager;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.zb.kl.kldtmetadata.metadata.AspectDefinition;
import com.zb.kl.kldtmetadata.metadata.BaseModelDefinition;
import com.zb.kl.kldtskeleton.parser.managers.InternalAspectManager;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 数字模型管理器 *
 * @author qianyue
 * @since 2024-01-31
 */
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
        AspectDefinition baseDefinition = internalAspectManager.get("AspectModel");
        // 获取内置数字模型
        return definition.build(baseDefinition);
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
