package com.zb.kl.busi.builder.manager;

import cn.hutool.core.util.StrUtil;
import com.zb.kl.kldtmetadata.metadata.BaseModelDefinition;
import com.zb.kl.kldtmetadata.metadata.TwinningDefinition;
import com.zb.kl.kldtmetadata.types.OriginType;
import com.zb.kl.kldtskeleton.parser.managers.InternalTwinningManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 孪生体模型管理器
 *
 * @author qianyue
 * @since 2024-01-30
 */
@Slf4j
@Component
public class TwinningManager extends BuilderManager {

    @Resource
    private InternalTwinningManager internalTwinningManager;

    // 能力中心映射到模型定义id
    protected final Map<String, Set<String>> centre2IdCache = new HashMap<>();
    protected final Map<String, Set<String>> parentId2IdCache = new ConcurrentHashMap<>();

    public InternalTwinningManager getInternalManager() {
        return internalTwinningManager;
    }

    @Override
    public BaseModelDefinition add(BaseModelDefinition definition) {
        super.add(definition);
        Set<String> ids = centre2IdCache.computeIfAbsent(definition.getCentre(), v -> new HashSet<>());
        ids.add(definition.getId());
        Set<String> ids2 = parentId2IdCache.computeIfAbsent(((TwinningDefinition) definition).getParentId(), v -> new HashSet<>());
        ids2.add(definition.getId());
        return definition;
    }

    @Override
    public BaseModelDefinition getBuiltModelInAllScopesById(String id) {
        BaseModelDefinition definition = this.get(id);
        if (definition != null) {
            return definition;
        }
        return internalTwinningManager.get(id);
    }

    @Override
    public BaseModelDefinition getBuiltModelInAllScopesByCode(String code) {
        BaseModelDefinition definition = this.getByCode(code);
        if (definition != null) {
            return definition;
        }
        return internalTwinningManager.get(code);
    }

    public List<BaseModelDefinition> listByCentre(String centre) {
        if (!centre2IdCache.containsKey(centre)) {
            return new ArrayList<>();
        }
        Set<String> ids = centre2IdCache.get(centre);
        List<BaseModelDefinition> list = new ArrayList<>();
        for (String id : ids) {
            BaseModelDefinition definition = idDefinitionCache.get(id);
            if (definition != null) {
                list.add(definition);
            }
        }
        return list;
    }

    @Override
    public BaseModelDefinition remove(String id) {
        BaseModelDefinition definition = super.remove(id);
        if (definition == null) {
            return null;
        }
        Set<String> ids = centre2IdCache.get(definition.getCentre());
        if (ids != null) {
            ids.remove(definition.getId());
        }
        Set<String> ids2 = parentId2IdCache.get(((TwinningDefinition) definition).getParentId());
        if (ids2 != null) {
            ids2.remove(definition.getId());
        }
        return definition;
    }

    public BaseModelDefinition remove(String name, String centre) {
        String id = code2IdCache.get(getLogicName(name, centre));
        return this.remove(id);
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

        TwinningDefinition definition = (TwinningDefinition) currDefinition;
        if (StrUtil.isNotEmpty(definition.getParentId())) {
            // 若当前模型是内置的,则需要构建自身
            if (OriginType.Builtin.equals(definition.getOriginType())) {
                TwinningDefinition selfInternalDefinition = internalTwinningManager.get(definition.getCode());
                if (selfInternalDefinition == null) {
                    log.error("The self internal twin[id:{}] of the current twin[id:{}, code:{}] does not exist!", definition.getCode(), definition.getId(), definition.getCode());
                    return null;
                }
                definition = definition.build(selfInternalDefinition);
            }
            // 获取缓存孪生体
            TwinningDefinition parentDefinition = (TwinningDefinition) this.get(definition.getParentId());
            if (parentDefinition == null) {
                log.warn("[CACHE] The parent twin[id:{}] of the current twin[id:{}, code:{}] does not exist!", definition.getParentId(), definition.getId(), definition.getCode());
                // 获取内置孪生体   TODO 是否递归
                parentDefinition = internalTwinningManager.get(definition.getParentId());
                if (parentDefinition == null) {
                    log.warn("[INTERNAL CACHE] The parent twin[id:{}] of the current twin[id:{}, code:{}] does not exist!", definition.getParentId(), definition.getId(), definition.getCode());
                }
            }
            return definition.build(parentDefinition);
        }
        return null;
    }

    /**
     * eg. 孪生体名字_能力中心id
     * @return 固定格式
     */
    public String getLogicName(BaseModelDefinition definition) {
        return definition.getName() + "_" + definition.getCentre();
    }

    /**
     * 统一名字格式  eg.   DigitalTwin_孪生体名字_能力中心id
     * @param name 模型名字（唯一）
     * @param centre 能力中心id
     * @return 固定格式名称
     */
    public String getLogicName(String name, String centre) {
        return name + "_" + centre;
    }
}
