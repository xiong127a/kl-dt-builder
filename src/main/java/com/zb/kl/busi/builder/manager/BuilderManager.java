package com.zb.kl.busi.builder.manager;

import com.zb.kl.kldtcommons.metadata.BaseModelDefinition;
import com.zb.kl.kldtcommons.types.ModelType;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * 构建管理器（缓存）
 *
 * @author qianyue
 * @since 2024-01-24
 */
@Component
public class BuilderManager {
    // 根据id存储（含孪生体和数字模型）
    private static Map<String, BaseModelDefinition> idDefinitionCache = new HashMap<>();
    // 根据name和能力中心存储（含孪生体和数字模型） eg.   DigitalTwin_孪生体名字_能力中心id
    private static Map<String, BaseModelDefinition> nameDefinitionCache = new HashMap<>();

    public Set<String> getIdKeys() {
        return idDefinitionCache.keySet();
    }

    /**
     * 添加
     * @param definition 模型定义
     * @return 模型定义
     */
    public BaseModelDefinition add(BaseModelDefinition definition) {
        idDefinitionCache.put(definition.getId(), definition);
        return nameDefinitionCache.put(getLogicName(definition), definition);
    }

    /**
     * 根据模型id取模型定义
     * @param id 模型id
     * @return 模型定义
     */
    public BaseModelDefinition get(String id) {
        return idDefinitionCache.get(id);
    }

    /**
     * 根据条件取模型定义
     * @param modelType 模型类型
     * @param name      模型名称
     * @param centre    能力中心
     * @return 模型定义
     */
    public BaseModelDefinition get(ModelType modelType, String name, String centre) {
        return nameDefinitionCache.get(getLogicName(modelType, name, centre));
    }

    /**
     * 根据模型id删除缓存中的模型定义
     * @param id 模型id
     * @return 被删除的模型定义
     */
    public BaseModelDefinition remove(String id) {
        BaseModelDefinition definition = idDefinitionCache.remove(id);
        this.remove(definition.getModelType(), definition.getName(), definition.getCentre());
        return definition;
    }

    /**
     * 根据条件删除缓存中的模型定义
     * @param modelType 模型类型
     * @param name      模型名称
     * @param centre    能力中心
     * @return
     */
    public BaseModelDefinition remove(ModelType modelType, String name, String centre) {
        BaseModelDefinition definition = nameDefinitionCache.remove(getLogicName(modelType, name, centre));
        this.remove(definition.getId());
        return definition;
    }

    /**
     * eg. DigitalTwin_孪生体名字_能力中心id
     * @return 固定格式
     */
    public String getLogicName(BaseModelDefinition definition) {
        return definition.getModelType().name() + "_" + definition.getName() + "_" + definition.getCentre();
    }

    /**
     * 统一名字格式  eg.   DigitalTwin_孪生体名字_能力中心id
     * @param modelType 模型类型
     * @param name 模型名字（唯一）
     * @param centre 能力中心id
     * @return 固定格式名称
     */
    public String getLogicName(ModelType modelType, String name, String centre) {
        return modelType.name() + "_" + name + "_" + centre;
    }
}
