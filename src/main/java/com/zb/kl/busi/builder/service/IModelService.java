package com.zb.kl.busi.builder.service;

import com.zb.kl.kldtmetadata.metadata.BaseModelDefinition;

import java.util.List;

/**
 * .
 *
 * @author qianyue
 * @since 2024-01-31
 */
public interface IModelService<T> {

    default List<BaseModelDefinition> listModelsAll() {
        return null;
    }

    default List<BaseModelDefinition> listBuiltinModels() {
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

    default BaseModelDefinition getModelByCode(String code) {
        return null;
    }

    default BaseModelDefinition getAndBuildModelById(String id) {
        return null;
    }
    default BaseModelDefinition getAndBuildModelByCode(String code) {
        return null;
    }

    default List<BaseModelDefinition> listModelsByIds(List<String> ids) {
        return null;
    }

    default List<BaseModelDefinition> listModelsByCodes(List<String> codes) {
        return null;
    }

    /**
     * 重启后，恢复孪生体模型、数字线程模型
     * @param current 当前页号
     * @param size 单页大小
     * @param notBuildList 未构建的模型列表
     * @param isSearch 是否查询数据库
     */
    default void regain(int current, int size, List<T> notBuildList, boolean isSearch) {}

    default boolean deleteAll() { return false; }
}
