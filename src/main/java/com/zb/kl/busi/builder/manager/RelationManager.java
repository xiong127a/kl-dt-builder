package com.zb.kl.busi.builder.manager;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.zb.kl.kldtmetadata.metadata.BaseModelDefinition;
import com.zb.kl.kldtmetadata.metadata.EntityReferencesDefinition;
import com.zb.kl.kldtmetadata.metadata.RelationshipDefinition;
import com.zb.kl.kldtmetadata.metadata.TwinningDefinition;
import com.zb.kl.kldtmetadata.types.ModelType;
import com.zb.kl.kldtmetadata.types.RelationshipType;
import com.zb.kl.kldtmetadata.types.relation.RNode;
import com.zb.kl.kldtmetadata.types.relation.RelationNode;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import java.util.HashSet;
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

    @Resource
    private TwinningManager twinningManager;

//    private final ConcurrentMap<String, ReferenceNode> relationCache = new ConcurrentHashMap<>();

    /**
     * 引用区，此模型节点包含其它模型节点引用
     */
    private final ConcurrentMap<String, ConcurrentMap<String, RelationNode>> refers = new ConcurrentHashMap<>();

    /**
     * 被引用区，此模型节点被其它模型节点引用
     */
    private final ConcurrentMap<String, ConcurrentMap<String, RelationNode>> beRefers = new ConcurrentHashMap<>();

    public ConcurrentMap<String, ConcurrentMap<String, RelationNode>> getRefers() {
        return refers;
    }

    public ConcurrentMap<String, ConcurrentMap<String, RelationNode>> getBeRefers() {
        return beRefers;
    }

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

    /**
     * 新增或更新模型关系，先移除再新增
     * @param definition 模型定义
     */
    public void saveOrUpdate(BaseModelDefinition definition) {
        // 移除废弃的关系
        ConcurrentMap<String, RelationNode> refersSubMap = refers.get(definition.alias());
        if (refersSubMap != null) {
            Set<String> keySet = refersSubMap.keySet();
            for (String key : keySet) {
                boolean isDel = true;
                List<RelationshipDefinition> references = definition.getEntityReferences().getReferences();
                for (RelationshipDefinition relDefinition : references) {
                    if (key.equals(RNode.alias(relDefinition.getModelId(), relDefinition.getCode(), relDefinition.getModelType()))) {
                        isDel = false;
                        break;
                    }
                }
                if (isDel) {
                    refersSubMap.remove(key);
                    ConcurrentMap<String, RelationNode> beRefersSubMap = beRefers.get(key);
                    beRefersSubMap.remove(definition.alias());
                }
            }
        }
        // 新增关系、覆盖已有的关系
        save(definition);
    }

    public void save(BaseModelDefinition definition) {
        EntityReferencesDefinition entityReferences = definition.getEntityReferences();
        List<RelationshipDefinition> references = entityReferences.getReferences();
//        String mainDefAlias = RelationNode.alias(definition.getId(), definition.getName(), definition.getModelType());

        for (RelationshipDefinition def : references) {
            String mainDefAlias = definition.alias();
            RelationNode mainRelationNode = new RelationNode();
            mainRelationNode.setId(definition.getId());
            mainRelationNode.setCode(definition.getCode());
            mainRelationNode.setModelType(definition.getModelType());
            // 引用区
            RelationNode relationNode = new RelationNode();
            relationNode.setId(def.getModelId());
            relationNode.setCode(def.getModelCode());
            relationNode.setModelType(def.getModelType());
            relationNode.setRelationshipType(def.getRelationshipType());
            relationNode.setSourceType(def.getSourceType());
            relationNode.setSourceCode(def.getSourceCode());
//            ConcurrentMap<String, RelationNode> subRefersRelationMap = refers.get(mainDefAlias);
//            if (subRefersRelationMap == null) {
//                subRefersRelationMap = new ConcurrentHashMap<>();
//                refers.put(mainDefAlias, subRefersRelationMap);
//            }
            ConcurrentMap<String, RelationNode> subRefersRelationMap = refers.computeIfAbsent(mainDefAlias, k -> new ConcurrentHashMap<>());
            subRefersRelationMap.put(relationNode.alias(), relationNode);

            // 被引用区
            mainRelationNode.setRelationshipType(def.getRelationshipType());
            String relationAlias = RelationNode.alias(def.getModelId(), def.getModelCode(), def.getModelType());
            ConcurrentMap<String, RelationNode> subBeRefersRelationMap = beRefers.get(relationAlias);
            if (subBeRefersRelationMap == null) {
                subBeRefersRelationMap = new ConcurrentHashMap<>();
                beRefers.put(relationAlias, subBeRefersRelationMap);
            }
            subBeRefersRelationMap.put(mainDefAlias, mainRelationNode);
        }
        // 判断是否是孪生体模型，若是则加上继承关系
        if (definition instanceof TwinningDefinition) {
            TwinningDefinition twinningDefinition = (TwinningDefinition) definition;
            BaseModelDefinition parentDefinition = twinningManager.getBuiltModelInAllScopesById(twinningDefinition.getParentId());
            RelationNode subRelationNode = new RelationNode();
            subRelationNode.setId(twinningDefinition.getId());
            subRelationNode.setCode(twinningDefinition.getCode());
            subRelationNode.setModelType(twinningDefinition.getModelType());
            subRelationNode.setRelationshipType(RelationshipType.GENERALIZATION);
            RelationNode parentRelationNode = new RelationNode();
            parentRelationNode.setId(parentDefinition.getId());
            parentRelationNode.setCode(parentDefinition.getCode());
            parentRelationNode.setModelType(parentDefinition.getModelType());
            parentRelationNode.setRelationshipType(RelationshipType.GENERALIZATION);

//            ConcurrentMap<String, RelationNode> subRefersRelationMap = refers.get(twinningDefinition.alias());
//            if (subRefersRelationMap == null) {
//                subRefersRelationMap = new ConcurrentHashMap<>();
//                refers.put(twinningDefinition.alias(), subRefersRelationMap);
//            }
            ConcurrentMap<String, RelationNode> subRefersRelationMap = refers.computeIfAbsent(twinningDefinition.alias(), k -> new ConcurrentHashMap<>());
            subRefersRelationMap.put(parentRelationNode.alias(), parentRelationNode);

            ConcurrentMap<String, RelationNode> subBeRefersRelationMap = beRefers.get(parentRelationNode.alias());
            if (subBeRefersRelationMap == null) {
                subBeRefersRelationMap = new ConcurrentHashMap<>();
                beRefers.put(parentRelationNode.alias(), subBeRefersRelationMap);
            }
            subBeRefersRelationMap.put(subRelationNode.alias(), subRelationNode);
        }
    }

    public void remove(BaseModelDefinition definition) {
//        String alias = RelationNode.alias(definition.getId(), definition.getName(), definition.getModelType());
        String alias = definition.alias();
        remove(alias);
    }

    /**
     * 移除模型的所有关系
     * @param alias 模型别名   [id]_[code]_[modelType]
     */
    public void remove(String alias) {
        /*
        假设A是取消管理目标：
        1. A的引用区的所有元素遍历并取消元素的被引用区的A引用
        2. A的被引用区的所有元素遍历并取消元素的引用区的A引用
        3. A的引用区取消、被引用区取消
         */
//        String mainAlias = RelationNode.alias(definition.getId(), definition.getName(), definition.getModelType());
        // 引用区，删除
        remover(alias, refers, beRefers);
        // 被引用区，删除
        remover(alias, beRefers, refers);
    }

    private void remover(String mainAlias, ConcurrentMap<String, ConcurrentMap<String, RelationNode>> refers, ConcurrentMap<String, ConcurrentMap<String, RelationNode>> beRefers) {
        ConcurrentMap<String, RelationNode> subRefersRelationMap = refers.get(mainAlias);
        if (subRefersRelationMap != null) {
            for (String key : subRefersRelationMap.keySet()) {
                RelationNode relationNode = subRefersRelationMap.get(key);
                ConcurrentMap<String, RelationNode> subBeRefersRelationMap = beRefers.get(relationNode.alias());
                if (subBeRefersRelationMap != null) {
                    subBeRefersRelationMap.remove(mainAlias);
                }
            }
            refers.remove(mainAlias);
        }
    }

    private void remover2(String mainAlias, ConcurrentMap<String, ConcurrentMap<String, RelationNode>> refers, ConcurrentMap<String, ConcurrentMap<String, RelationNode>> beRefers) {
        ConcurrentMap<String, RelationNode> subRefersRelationMap = refers.get(mainAlias);
        if (subRefersRelationMap != null) {
            for (String key : subRefersRelationMap.keySet()) {
                RelationNode relationNode = subRefersRelationMap.get(key);
                ConcurrentMap<String, RelationNode> subBeRefersRelationMap = beRefers.get(relationNode.alias());
                subBeRefersRelationMap.remove(mainAlias);
            }
            refers.remove(mainAlias);
        }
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

    /**
     * 获取指定模型的关系集合
     * @param references 关系集合
     * @return 关系集合值
     */
    private JSONArray getReference(ConcurrentMap<String, RelationNode> references) {
        JSONArray retArr = new JSONArray();
        if (references != null) {
            retArr.addAll(references.values());
        }
        return retArr;
    }

    /**
     * 获取某一别名模型的指定关系类型的引用关系集合
     * @param alias 模型别名
     * @param relationshipType 关系类型
     * @return 受影响的模型节点集合
     */
    public JSONArray getRefersReferenceByRelationshipType(String alias, RelationshipType relationshipType) {
        return getReference(refers.get(alias), relationshipType);
    }

    /**
     * 获取某一别名模型的指定关系类型的被引用关系集合
     * @param alias 模型别名
     * @param relationshipType 关系类型
     * @return 受影响的模型节点集合
     */
    public JSONArray getBeRefersReferenceByRelationshipType(String alias, RelationshipType relationshipType) {
        return getReference(beRefers.get(alias), relationshipType);
    }

    /**
     * 查找某一模型的关系集合中指定关系类型的模型
     * @param references 某一模型关系集合
     * @param relationshipType 关系类型
     * @return 受影响的模型节点集合
     */
    private JSONArray getReference(ConcurrentMap<String, RelationNode> references, RelationshipType relationshipType) {
        JSONArray retArr = new JSONArray();
        if (references != null) {
            if (relationshipType == null) {
                retArr.addAll(references.values());
            } else {
                for (RelationNode node : references.values()) {
                    if (relationshipType == node.getRelationshipType()) {
                        retArr.add(node);
                    }
                }
            }
        }
        return retArr;
    }

    /**
     * 查找某一别名模型的指定模型类型的引用关系集合
     * @param alias 模型别名
     * @param modelType 模型类型
     * @return 受影响的模型节点集合
     */
    public JSONArray getRefersReferenceByModelType(String alias, ModelType modelType) {
        return getReference(refers.get(alias), modelType);
    }

    /**
     * 查找某一别名模型的指定模型类型的被引用关系集合
     * @param alias 模型别名
     * @param modelType 模型类型
     * @return 受影响的模型节点集合
     */
    public JSONArray getBeRefersReferenceByModelType(String alias, ModelType modelType) {
        return getReference(beRefers.get(alias), modelType);
    }

    /**
     * 查找某一模型关系集合中指定模型类型的模型
     * @param references 某一模型关系集合
     * @param modelType 模型类型
     * @see ModelType
     * @return 受影响的模型节点集合
     */
    private JSONArray getReference(ConcurrentMap<String, RelationNode> references, ModelType modelType) {
        JSONArray retArr = new JSONArray();
        if (references != null) {
            if (modelType == null) {
                retArr.addAll(references.values());
            } else {
                for (RelationNode node : references.values()) {
                    if (modelType == node.getModelType()) {
                        retArr.add(node);
                    }
                }
            }
        }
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

    public Set<String> keySet() {
        Set<String> set = new HashSet<>();
        if (!refers.keySet().isEmpty()) {
            set.addAll(refers.keySet());
        }
        if (!beRefers.keySet().isEmpty()) {
            set.addAll(beRefers.keySet());
        }
        return set;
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
        String alias = RelationNode.alias(definition.getId(), definition.getCode(), definition.getModelType());
        return contains(alias);
    }

    /**
     * 引用区是否包含alias模型关系
     * @param alias 模型别名
     * @return 是否包含
     */
    public boolean containsRefers(String alias) {
        return containsReference(alias, refers);
    }

    /**
     * 被引用区是否包含alias模型关系
     * @param alias 模型别名
     * @return 是否包含
     */
    public boolean containsBeRefers(String alias) {
        return containsReference(alias, beRefers);
    }

    /**
     * 引用区或被引用区是否包含alias模型关系
     * @param alias 模型别名
     * @param refers 引用区或被引用区
     * @return 是否包含
     */
    private boolean containsReference(String alias, ConcurrentMap<String, ConcurrentMap<String, RelationNode>> refers) {
        ConcurrentMap<String, RelationNode> refersMap = refers.get(alias);
        return refersMap != null && refersMap.size() > 0;
    }

    /**
     * 被引用区是否包含alias模型关系
     * @param alias 模型别名
     * @return 是否包含
     */
    public boolean valid(String alias) {
        return containsBeRefers(alias);
    }


//    public boolean addRelationNode2(BaseModelDefinition definition, RelationNode relationNode) {
//        return addRelationNode(definition.alias(), relationNode);
//    }

    /**
     * 引用区添加关系节点
     * @param definition 主模型定义
     * @param relationNode 关系节点
     * @return 添加成功后返回节点，失败返回null
     */
    public RelationNode addRefersNode(BaseModelDefinition definition, RelationNode relationNode) {
        return addRefersNode(definition.alias(), relationNode);

    }

    public RelationNode addRefersNode(String alias, RelationNode relationNode) {
        return addNode(alias, relationNode, refers);
    }

    /**
     * 被引用区添加关系节点
     * @param definition 主模型定义
     * @param relationNode 关系节点
     * @return 添加成功后返回节点，失败返回null
     */
    public RelationNode addBeRefersNode(BaseModelDefinition definition, RelationNode relationNode) {
        return addBeRefersNode(definition.alias(), relationNode);
    }

    public RelationNode addBeRefersNode(String alias, RelationNode relationNode) {
        return addNode(alias, relationNode, beRefers);
    }

    /**
     * 引用区或被引用区添加关系节点
     * @param alias 别名
     * @param relationNode 关系节点
     * @param refersMap 引用区或被引用区
     * @return 添加成功后返回节点，失败返回null
     */
    private RelationNode addNode(String alias, RelationNode relationNode, ConcurrentMap<String, ConcurrentMap<String, RelationNode>> refersMap) {
        ConcurrentMap<String, RelationNode> relationMap = refersMap.get(alias);
        if (relationMap == null) {
            relationMap = new ConcurrentHashMap<>();
            refersMap.put(alias, relationMap);
        }
        return relationMap.put(relationNode.alias(), relationNode);
    }

    public boolean removeRefersNode(BaseModelDefinition definition, RelationNode relationNode) {
        ConcurrentMap<String, RelationNode> subRefersMap = refers.get(definition.alias());
        return subRefersMap != null && subRefersMap.remove(relationNode.alias()) != null;
    }

    public boolean removeRefersNode(String alias, RelationNode relationNode) {
        ConcurrentMap<String, RelationNode> subRefersMap = refers.get(alias);
        return subRefersMap != null && subRefersMap.remove(relationNode.alias()) != null;
    }

    public boolean removeBeRefersNode(BaseModelDefinition definition, RelationNode relationNode) {
        ConcurrentMap<String, RelationNode> subBeRefersMap = beRefers.get(definition.alias());
        return subBeRefersMap != null && subBeRefersMap.remove(relationNode.alias()) != null;
    }

    public boolean removeBeRefersNode(String alias, RelationNode relationNode) {
        ConcurrentMap<String, RelationNode> subBeRefersMap = beRefers.get(alias);
        return subBeRefersMap != null && subBeRefersMap.remove(relationNode.alias()) != null;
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
