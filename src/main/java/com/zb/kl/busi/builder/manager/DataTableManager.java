package com.zb.kl.busi.builder.manager;

import cn.hutool.core.util.StrUtil;
import com.zb.kl.kldtmetadata.metadata.AspectDefinition;
import com.zb.kl.kldtmetadata.metadata.BaseModelDefinition;
import com.zb.kl.kldtmetadata.metadata.DataTableDefinition;
import com.zb.kl.kldtmetadata.metadata.TwinningDefinition;
import com.zb.kl.kldtskeleton.parser.managers.InternalTwinningManager;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * .
 *
 * @author qianyue
 * @since 2024-09-24
 */
@Component
@Deprecated
public class DataTableManager extends BuilderManager{

//    @Resource
//    private InternalDataTableManager internalDataTableManager;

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
        if (currDefinition == null) {
            return null;
        }

        DataTableDefinition definition = (DataTableDefinition) currDefinition;
//        DataTableDefinition baseDefinition = internalAspectManager.get("AspectModel");
        // 获取内置数字模型
//        return definition.build(baseDefinition);
        return currDefinition;
    }
}
