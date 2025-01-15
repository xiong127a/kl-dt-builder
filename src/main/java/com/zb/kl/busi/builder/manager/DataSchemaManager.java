package com.zb.kl.busi.builder.manager;

import com.zb.kl.kldtmetadata.metadata.BaseModelDefinition;
import org.springframework.stereotype.Component;

/**
 * .
 *
 * @author qianyue
 * @since 2024-09-24
 */
@Component
@Deprecated
public class DataSchemaManager extends BuilderManager{
    @Override
    public BaseModelDefinition getBuiltModelInAllScopesById(String id) {
        return null;
    }

    @Override
    public BaseModelDefinition getBuiltModelInAllScopesByCode(String code) {
        return null;
    }

    @Override
    public String getCode(BaseModelDefinition definition) {
        return definition.getCode();
    }

    @Override
    public BaseModelDefinition build(BaseModelDefinition currDefinition) {
        return currDefinition;
    }
}
