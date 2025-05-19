package com.zb.kl.busi.builder.manager;

import com.zb.kl.kldtmetadata.metadata.BaseModelDefinition;
import com.zb.kl.kldtmetadata.metadata.DigitalSystemDefinition;
import com.zb.kl.kldtskeleton.parser.managers.InternalDigitalSystemManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * 数字系统管理器
 *
 * @author qianyue
 * @since 2024-04-17
 */
@Slf4j
@Component
public class DigitalSystemManager extends BuilderManager {

    @Resource
    private InternalDigitalSystemManager internalDigitalSystemManager;

    public InternalDigitalSystemManager getInternalManager() {
        return internalDigitalSystemManager;
    }

    @Override
    public BaseModelDefinition getBuiltModelInAllScopesById(String id) {
        DigitalSystemDefinition digitalSystemDefinition = internalDigitalSystemManager.get(id);
        if (digitalSystemDefinition != null) {
            return digitalSystemDefinition;
        }
        return super.get(id);
    }

    @Override
    public BaseModelDefinition getBuiltModelInAllScopesByCode(String code) {
        DigitalSystemDefinition digitalSystemDefinition = internalDigitalSystemManager.get(code);
        if (digitalSystemDefinition != null) {
            return digitalSystemDefinition;
        }
        return getByCode(code);
    }

    /**
     * 获取数字系统模型（内置、自定义）
     * @param id 模型id
     * @return 数字系统模型
     */
    @Override
    public BaseModelDefinition get(String id) {
        DigitalSystemDefinition digitalSystemDefinition = internalDigitalSystemManager.get(id);
        if (digitalSystemDefinition != null) {
            return digitalSystemDefinition;
        }
        return super.get(id);
    }

    @Override
    public String getCode(BaseModelDefinition definition) {
        return definition.getCode();
    }

    @Override
    public BaseModelDefinition build(BaseModelDefinition currDefinition) {
        return null;
    }

    @Override
    public List<BaseModelDefinition> list() {
        List<BaseModelDefinition> retList = new ArrayList<>(internalDigitalSystemManager.values());
        retList.addAll(super.list());
        return retList;
    }
}
