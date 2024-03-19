package com.zb.kl.busi.builder.manager;

import com.zb.kl.kldtcommons.metadata.BaseModelDefinition;
import com.zb.kl.kldtcommons.metadata.EntityReferencesDefinition;
import com.zb.kl.kldtcommons.metadata.RelationshipDefinition;
import com.zb.kl.kldtcommons.metadata.TwinningDefinition;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * 关系管理器
 *
 * @author qianyue
 * @since 2024-03-0
 */
@Component
public class RelationManager {

    private final ConcurrentMap<String, ReferenceNode> relationCache = new ConcurrentHashMap<>();

    /**
     * 引用区，此模型节点包含其它模型节点引用
     */
    private final ConcurrentMap<String, ConcurrentMap<String, RelationNode>> refers = new ConcurrentHashMap<>();

    /**
     * 被引用区，此模型节点被其它模型节点引用
     */
    private final ConcurrentMap<String, ConcurrentMap<String, RelationNode>> beRefers = new ConcurrentHashMap<>();

    public ReferenceNode add(ReferenceNode node) {
        return relationCache.put(node.alias(), node);
    }

    public ReferenceNode remove(String key) {
        return relationCache.remove(key);
    }

    public ReferenceNode replace(String key, ReferenceNode value) {
        return relationCache.replace(key, value);
    }

    public boolean replace(String key, ReferenceNode oldValue, ReferenceNode newValue) {
        return relationCache.replace(key, oldValue, newValue);
    }

    public void addAndReplaceBeRefers(String relationKey, RelationNode value) {
        ReferenceNode relationNode = relationCache.get(relationKey);
        ConcurrentMap<String, RelationNode> beRefers = relationNode.getBeRefers();
        if (beRefers.containsKey(value.alias())) {
            beRefers.replace(value.alias(), value);
        } else {
            beRefers.put(value.alias(), value);
        }
    }

    public RelationNode removeBeRefers(String relationKey, RelationNode value) {
        ReferenceNode relationNode = relationCache.get(relationKey);
        ConcurrentMap<String, RelationNode> beRefers = relationNode.getBeRefers();
        return beRefers.remove(value.alias());
    }

    public Set<String> keySet() {
        return relationCache.keySet();
    }

    public ReferenceNode get(String key) {
        return relationCache.get(key);
    }

    public void manage(BaseModelDefinition definition) {
        EntityReferencesDefinition entityReferences = definition.getEntityReferences();
        List<RelationshipDefinition> references = entityReferences.getReferences();
        String mainDefAlias = RelationNode.alias(definition.getId(), definition.getName(), definition.getModelType());
        RelationNode mainRelationNode = new RelationNode();
        mainRelationNode.setId(definition.getId());
        mainRelationNode.setName(definition.getName());
        mainRelationNode.setModelType(definition.getModelType());
        for (RelationshipDefinition def : references) {
            // 引用区
            RelationNode relationNode = new RelationNode();
            relationNode.setId(def.getModelId());
            relationNode.setName(def.getModelName());
            relationNode.setModelType(def.getModelType());
            relationNode.setRelationshipType(def.getRelationshipType());
            ConcurrentMap<String, RelationNode> subRefersRelationMap = refers.get(mainDefAlias);
            if (subRefersRelationMap == null) {
                subRefersRelationMap = new ConcurrentHashMap<>();
                refers.put(mainDefAlias, subRefersRelationMap);
            }
            subRefersRelationMap.put(relationNode.alias(), relationNode);
            // 被引用区
            mainRelationNode.setRelationshipType(def.getRelationshipType());
            String relationAlias = RelationNode.alias(def.getModelId(), def.getModelName(), def.getModelType());
            ConcurrentMap<String, RelationNode> subBeRefersRelationMap = beRefers.get(relationAlias);
            if (subBeRefersRelationMap == null) {
                subBeRefersRelationMap = new ConcurrentHashMap<>();
                beRefers.put(relationAlias, subBeRefersRelationMap);
            }
            subBeRefersRelationMap.put(mainDefAlias, mainRelationNode);
        }
    }

    @Deprecated
    public void handler(BaseModelDefinition definition) {
        EntityReferencesDefinition entityReferences = definition.getEntityReferences();
        List<RelationshipDefinition> references = entityReferences.getReferences();
        if (references.size() > 0) {
            ReferenceNode referenceNode = new ReferenceNode();
            referenceNode.setId(definition.getId());
            referenceNode.setName(definition.getName());
            referenceNode.setModelType(definition.getModelType());
            for (RelationshipDefinition def : references) {
                RelationNode relationNode = new RelationNode();
                relationNode.setId(def.getModelId());
                relationNode.setName(def.getModelName());
                relationNode.setModelType(def.getModelType());
                relationNode.setRelationshipType(def.getRelationshipType());
                if (this.keySet().contains(relationNode.getId())) {
                    relationNode.setRelease(true);
                }
                referenceNode.getRefers().put(relationNode.alias(), relationNode);
            }
            this.add(referenceNode);
        }
    }
}
