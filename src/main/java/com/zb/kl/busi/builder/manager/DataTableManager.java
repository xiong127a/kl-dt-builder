package com.zb.kl.busi.builder.manager;

import com.zb.kl.kldtmetadata.metadata.BaseModelDefinition;
import com.zb.kl.kldtmetadata.metadata.TwinningDefinition;
import org.springframework.stereotype.Component;

/**
 * .
 *
 * @author qianyue
 * @since 2024-09-24
 */
@Component
public class DataTableManager extends BuilderManager{
    @Override
    public BaseModelDefinition getBuiltModelInAllScopesById(String id) {
        return null;
    }

    @Override
    public BaseModelDefinition getBuiltModelInAllScopesByCode(String code) {
        return this.getByCode(code);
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
