package com.zb.kl.busi.builder.manager;

import cn.hutool.core.util.StrUtil;
import com.zb.kl.kldtmetadata.metadata.BaseModelDefinition;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 构建管理器（缓存）抽象类
 *
 * @author qianyue
 * @since 2024-01-24
 */
public abstract class BuilderManager {
    // 根据id存储模型定义
    protected final Map<String, BaseModelDefinition> idDefinitionCache = new HashMap<>();
    // 根据name存储模型定义    注：孪生体模型Key需要name和能力中心id 数字模型Key是name eg. 模型名字_能力中心id
    protected final Map<String, String> name2IdCache = new ConcurrentHashMap<>();
    protected final Map<String, String> id2NameCache = new HashMap<>();

    /**
     * 查询所有模型的key集合
     * @return 所有模型的key集合
     */
    public Set<String> keySet() {
        return idDefinitionCache.keySet();
    }

    /**
     * 查询所有模型集合
     * @return 所有模型集合
     */
    public Collection<BaseModelDefinition> values() {
        return idDefinitionCache.values();
    }

    /**
     * 查询所有模型集合
     * @return 所有模型集合
     */
    public List<BaseModelDefinition> list() {
        return new ArrayList<>(idDefinitionCache.values());
    }

    public Map<String, BaseModelDefinition> getDefinitionCache() {
        return idDefinitionCache;
    }

    public Map<String, String> getName2IdCache() {
        return name2IdCache;
    }

    public Map<String, String> getId2NameCache() {
        return id2NameCache;
    }

    /**
     * 添加模型到缓存
     * @param definition 模型定义
     * @return 模型定义
     */
    public BaseModelDefinition add(BaseModelDefinition definition) {
        idDefinitionCache.put(definition.getId(), definition);
        id2NameCache.put(definition.getId(), getName(definition));
        name2IdCache.put(this.getName(definition), definition.getId());
        return definition;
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
     * 根据模型id获取模型定义并构建完整模型定义返回
     * @param id 模型id
     * @return 构建后的完整模型定义
     */
    public BaseModelDefinition getAndBuildById(String id) {
        BaseModelDefinition definition = this.get(id);
        return this.build(definition);
    }

    public BaseModelDefinition getAllAndBuildById2(String id) {
        BaseModelDefinition definition = this.get(id);
        return this.build(definition);
    }

    /**
     * 获取构建后的模型（含自定义、内置）
     * @return 模型定义
     */
    public abstract BaseModelDefinition getBuiltModelInAllScopesById(String id);

    /**
     * 同get()
     * @param id 模型id
     * @return 模型定义
     */
    public BaseModelDefinition getById(String id) {
        return this.get(id);
    }

    /**
     * 根据name获取模型定义
     * @param name 名称
     * @return 模型定义
     */
    public BaseModelDefinition getByName(String name) {
        String id = name2IdCache.get(name);
        if (StrUtil.isNotEmpty(id)) {
            return null;
        }
        return idDefinitionCache.get(id);
    }

    /**
     * 根据模型id删除缓存中的模型定义
     * @param id 模型id
     * @return 被删除的模型定义
     */
    public BaseModelDefinition remove(String id) {
        BaseModelDefinition definition = idDefinitionCache.remove(id);
        id2NameCache.remove(id);
        name2IdCache.remove(definition.getName(), definition.getCentre());
        return definition;
    }

    /**
     * 根据名称删除缓存中的模型定义
     * @param name 模型名称
     * @return 被删除的模型定义
     */
    public BaseModelDefinition removeByName(String name) {
        String id = name2IdCache.get(name);
        return this.remove(id);
    }

    /**
     * 获取模型的名称（用作缓存中的key）
     * 抽象方法
     * @param definition 模型定义
     * @return 名称
     */
    public abstract String getName(BaseModelDefinition definition);

    /**
     * 构建当前模型
     * @param currDefinition 当前模型定义
     * @return 构建后的模型定义
     */
    public abstract BaseModelDefinition build(BaseModelDefinition currDefinition);
}
