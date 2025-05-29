package com.zb.kl.busi.builder.manager;

import cn.hutool.core.util.StrUtil;
import com.zb.kl.kldtmetadata.metadata.BaseModelDefinition;
import lombok.extern.slf4j.Slf4j;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 构建管理器（缓存）抽象类
 *
 * @author qianyue
 * @since 2024-01-24
 */
@Slf4j
public abstract class BuilderManager {
    // 根据id存储模型定义
    protected final Map<String, BaseModelDefinition> idDefinitionCache = new HashMap<>();
    // 根据code存储模型定义    注：孪生体模型Key需要code 数字模型Key是code 后续所有模型统一用code
    protected final Map<String, String> code2IdCache = new ConcurrentHashMap<>();
    protected final Map<String, String> id2CodeCache = new HashMap<>();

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

    public Map<String, String> getCode2IdCache() {
        return code2IdCache;
    }

    public Map<String, String> getId2CodeCache() {
        return id2CodeCache;
    }

    /**
     * 添加模型到缓存
     * @param definition 模型定义
     * @return 模型定义
     */
    public BaseModelDefinition add(BaseModelDefinition definition) {
        idDefinitionCache.put(definition.getId(), definition);
        id2CodeCache.put(definition.getId(), getCode(definition));
        code2IdCache.put(this.getCode(definition), definition.getId());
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
     * @param id 模型id
     * @return 模型定义
     */
    public abstract BaseModelDefinition getBuiltModelInAllScopesById(String id);

    /**
     * 获取构建后的模型（含自定义、内置）
     * @param code 模型code
     * @return 模型定义
     */
    public abstract BaseModelDefinition getBuiltModelInAllScopesByCode(String code);

    /**
     * 同get()
     * @param id 模型id
     * @return 模型定义
     */
    public BaseModelDefinition getById(String id) {
        return this.get(id);
    }

    /**
     * 根据唯一编码code获取模型定义
     * @param code 编码
     * @return 模型定义
     */
    public BaseModelDefinition getByCode(String code) {
        String id = code2IdCache.get(code);
        if (StrUtil.isEmpty(id)) {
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
        if (definition == null) {
            log.warn("BuilderManager.remove:缓存[idDefinitionCache]中模型不存在，id:{}", id);
            return null;
        }
        id2CodeCache.remove(id);
        code2IdCache.remove(definition.getCode());
        return definition;
    }

    /**
     * 根据名称删除缓存中的模型定义
     * @param code 模型唯一编码
     * @return 被删除的模型定义
     */
    public BaseModelDefinition removeByCode(String code) {
        String id = code2IdCache.get(code);
        return this.remove(id);
    }

    /**
     * 获取模型的唯一编码code（用作缓存中的key）
     * 抽象方法
     * @param definition 模型定义
     * @return 唯一编码code
     */
    public abstract String getCode(BaseModelDefinition definition);

    /**
     * 构建当前模型
     * @param currDefinition 当前模型定义
     * @return 构建后的模型定义
     */
    public abstract BaseModelDefinition build(BaseModelDefinition currDefinition);
}
