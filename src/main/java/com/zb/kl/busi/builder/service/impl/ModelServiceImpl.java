package com.zb.kl.busi.builder.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zb.kl.busi.builder.manager.BuilderManager;
import com.zb.kl.busi.builder.service.IModelService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.kldtcommons.metadata.BaseModelDefinition;
import com.zb.kl.kldtcommons.types.ModelType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

/**
 * 模型构建抽象类
 *
 * @author qianyue
 * @since 2024-01-24
 */
@Slf4j
@Component
@Transactional
public abstract class ModelServiceImpl<M extends BaseMapper<T>, T> extends ServiceImpl<M, T> implements IModelService {

    public APIResponse<Boolean> release(String text) {
        /*
        1.根据模型类型转换成对应Definition
        2.构建前入库
        3.构建
        4.缓存
         */
        try {
            JSONObject jsonObject = JSONObject.parseObject(text);
            String modelTypeStr = jsonObject.getString("modelType");
            ModelType.valueOf(modelTypeStr);
        } catch (IllegalArgumentException e) {
            return APIResponse.failure(1, "Illegal model type!");
        } catch (Exception e) {
            return APIResponse.failure(1, "Illegal model definition!");
        }
        // 模型定义转换
        BaseModelDefinition definition = this.toDefinitionObject(text);
        // 判断是否存在父模型
        APIResponse<Boolean> response = this.checkParentModel(definition);
        if (response != null) {
            return response;
        }
        // 构建完整
        this.buildFull(definition);
        // 存入数据库
        this.saveDefinitionObject(definition);
        // 缓存管理 TODO 此处已存在缓存需增加版本   孪生体模型版本递增，数字模型暂无版本概念
        this.doManager(definition);
        return APIResponse.success();
    }

    /**
     * JSON模型定义转换成模型定义对象
     * @param text JSON模型定义字符串
     * @return 定义对象
     */
    protected abstract BaseModelDefinition toDefinitionObject(String text);

    /**
     * 检查父模型
     * 孪生体：当前的孪生体模型是否存在父孪生体模型，若不存在则响应提示
     * 数字模型：暂无父模型概念
     * @param currDefinition 当前模型定义
     * @return 响应
     */
    protected abstract APIResponse<Boolean> checkParentModel(BaseModelDefinition currDefinition);

    /**
     * 构建模型保存定义对象
     * @param currDefinition 当前模型定义
     * @return 是否保存成功
     */
    protected abstract boolean saveDefinitionObject(BaseModelDefinition currDefinition);

    /**
     * 构建出完整模型定义，若找不到父模型则返回当前模型
     * 孪生体：继承parentId指定的父孪生体，或继承内置孪生体
     * 数字模型：继承内置数字模型
     * @param currDefinition 当前模型定义
     * @return 完整模型定义
     */
    protected abstract BaseModelDefinition buildFull(BaseModelDefinition currDefinition);

    /**
     * 缓存管理
     * @param definition 当前模型定义
     */
    protected abstract void doManager(BaseModelDefinition definition);


//    public boolean isParentExist(String id) {
//        return builderManager.getIdKeys().contains(id);
//    }

//    protected List<AspectDefinition> listBuiltinModels() {
//        return null;
//    }
//
//    protected AspectDefinition getBuiltinModelById(String id) {
//        return null;
//    }
//
//    protected List<AspectDefinition> listModels() {
//        return null;
//    }
//
//    protected AspectDefinition getModelById(String id) {
//        return null;
//    }


}
