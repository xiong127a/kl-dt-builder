package com.zb.kl.busi.builder.manager;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.zb.kl.kldtcommons.metadata.BaseModelDefinition;
import com.zb.kl.kldtcommons.metadata.EntityReferencesDefinition;
import com.zb.kl.kldtcommons.metadata.RelationshipDefinition;
import org.springframework.stereotype.Component;

import java.util.List;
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

//    private final ConcurrentMap<String, ReferenceNode> relationCache = new ConcurrentHashMap<>();

    /**
     * 引用区，此模型节点包含其它模型节点引用
     */
    private final ConcurrentMap<String, ConcurrentMap<String, RelationNode>> refers = new ConcurrentHashMap<>();

    /**
     * 被引用区，此模型节点被其它模型节点引用
     */
    private final ConcurrentMap<String, ConcurrentMap<String, RelationNode>> beRefers = new ConcurrentHashMap<>();

//    public ReferenceNode add(ReferenceNode node) {
//        return relationCache.put(node.alias(), node);
//    }
//
//    public ReferenceNode remove(String key) {
//        return relationCache.remove(key);
//    }
//
//    public ReferenceNode replace(String key, ReferenceNode value) {
//        return relationCache.replace(key, value);
//    }
//
//    public boolean replace(String key, ReferenceNode oldValue, ReferenceNode newValue) {
//        return relationCache.replace(key, oldValue, newValue);
//    }
//
//    public void addAndReplaceBeRefers(String relationKey, RelationNode value) {
//        ReferenceNode relationNode = relationCache.get(relationKey);
//        ConcurrentMap<String, RelationNode> beRefers = relationNode.getBeRefers();
//        if (beRefers.containsKey(value.alias())) {
//            beRefers.replace(value.alias(), value);
//        } else {
//            beRefers.put(value.alias(), value);
//        }
//    }
//
//    public RelationNode removeBeRefers(String relationKey, RelationNode value) {
//        ReferenceNode relationNode = relationCache.get(relationKey);
//        ConcurrentMap<String, RelationNode> beRefers = relationNode.getBeRefers();
//        return beRefers.remove(value.alias());
//    }
//
//    public Set<String> keySet() {
//        return relationCache.keySet();
//    }
//
//    public ReferenceNode get(String key) {
//        return relationCache.get(key);
//    }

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

    public void unmanage(BaseModelDefinition definition) {
        String alias = RelationNode.alias(definition.getId(), definition.getName(), definition.getModelType());
        unmanage(alias);
    }

    /**
     * 取消管理模型的关系（移除）
     * @param alias 模型别名   [id_name_modelType]
     */
    public void unmanage(String alias) {
        /*
        假设A是取消管理目标：
        1. A的引用区的所有元素遍历并取消元素的被引用区的A引用
        2. A的被引用区的所有元素遍历并取消元素的引用区的A引用
        3. A的引用区取消、被引用区取消
         */
//        String mainAlias = RelationNode.alias(definition.getId(), definition.getName(), definition.getModelType());
        // 引用区，删除
        unmanager(alias, refers, beRefers);
        // 被引用区，删除
        unmanager(alias, beRefers, refers);
    }

    private void unmanager(String mainAlias, ConcurrentMap<String, ConcurrentMap<String, RelationNode>> refers, ConcurrentMap<String, ConcurrentMap<String, RelationNode>> beRefers) {
        ConcurrentMap<String, RelationNode> subRefersRelationMap = refers.get(mainAlias);
        for (String key : subRefersRelationMap.keySet()) {
            RelationNode relationNode = subRefersRelationMap.get(key);
            ConcurrentMap<String, RelationNode> subBeRefersRelationMap = beRefers.get(relationNode.alias());
            subBeRefersRelationMap.remove(mainAlias);
        }
        refers.remove(mainAlias);
    }



    /**
     * 获取指定模型的引用关系集合
     * @param alias 模型别名
     * @return 指定模型的引用关系集合
     */
    public JSONArray getRefersReference(String alias) {
        return getReference(refers.get(alias));
    }

    /**
     * 获取指定模型的被引用关系集合
     * @param alias 模型别名
     * @return 指定模型的被引用关系集合
     */
    public JSONArray getBeRefersReference(String alias) {
        return getReference(beRefers.get(alias));
    }

    private JSONArray getReference(ConcurrentMap<String, RelationNode> references) {
        JSONArray retArr = new JSONArray();
        retArr.addAll(references.values());
        return retArr;
    }

    /**
     * 获取模型的关系
     * @param alias 模型别名   [id_name_modelType]
     * @return 关系数据，包含引用和被引用
     */
    public JSONObject get(String alias) {
        JSONObject retObj = new JSONObject();
        retObj.put("refers", refers.get(alias));
        retObj.put("beRefers", beRefers.get(alias));
        return retObj;
    }

    /**
     * 判断模型是否存在关系
     * @param alias 模型别名   [id_name_modelType]
     * @return 是否存在关系
     */
    public boolean contains(String alias) {
        return containsRefers(alias) || containsBeRefers(alias);
    }

    public boolean contains(BaseModelDefinition definition) {
        String alias = RelationNode.alias(definition.getId(), definition.getName(), definition.getModelType());
        return contains(alias);
    }

    public boolean containsRefers(String alias) {
        ConcurrentMap<String, RelationNode> refersMap = refers.get(alias);
        return refersMap != null && refersMap.size() > 0;
    }

    public boolean containsBeRefers(String alias) {
        ConcurrentMap<String, RelationNode> beRefersMap = beRefers.get(alias);
        return beRefersMap != null && beRefersMap.size() > 0;
    }

    public boolean valid(String alias) {
        return containsBeRefers(alias);
    }

//    @Deprecated
//    public void handler(BaseModelDefinition definition) {
//        EntityReferencesDefinition entityReferences = definition.getEntityReferences();
//        List<RelationshipDefinition> references = entityReferences.getReferences();
//        if (references.size() > 0) {
//            ReferenceNode referenceNode = new ReferenceNode();
//            referenceNode.setId(definition.getId());
//            referenceNode.setName(definition.getName());
//            referenceNode.setModelType(definition.getModelType());
//            for (RelationshipDefinition def : references) {
//                RelationNode relationNode = new RelationNode();
//                relationNode.setId(def.getModelId());
//                relationNode.setName(def.getModelName());
//                relationNode.setModelType(def.getModelType());
//                relationNode.setRelationshipType(def.getRelationshipType());
//                if (this.keySet().contains(relationNode.getId())) {
//                    relationNode.setRelease(true);
//                }
//                referenceNode.getRefers().put(relationNode.alias(), relationNode);
//            }
//            this.add(referenceNode);
//        }
//    }
}
