package com.zb.kl.busi.builder.service;

import com.zb.kl.kldtcommons.metadata.BaseModelDefinition;
import com.zb.kl.kldtcommons.metadata.TwinningDefinition;

import java.util.Collection;
import java.util.List;

/**
 * .
 *
 * @author qianyue
 * @since 2024-01-31
 */
public interface IModelService {

    default List<TwinningDefinition> listBuiltinModels() {
        return null;
    }

    default BaseModelDefinition getBuiltinModelById(String id) {
        return null;
    }

    default List<BaseModelDefinition> listModels() {
        return null;
    }

    default BaseModelDefinition getModelById(String id) {
        return null;
    }

    default List<BaseModelDefinition> listModelsByIds(List<String> ids) {
        return null;
    }
}
