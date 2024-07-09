package com.zb.kl.busi.builder.manager;

import com.zb.kl.kldtmetadata.types.RelationshipType;

/**
 * 关系节点
 *
 * @author qianyue
 * @since 2024-03-08
 */
public class RelationNode extends RNode {

    /**
     * 关系类型
     */
    private RelationshipType relationshipType;

    /**
     * 此关系节点对应的模型是否已发布
     */
    private boolean release;

    public RelationshipType getRelationshipType() {
        return relationshipType;
    }

    public void setRelationshipType(RelationshipType relationshipType) {
        this.relationshipType = relationshipType;
    }

    public boolean isRelease() {
        return release;
    }

    public void setRelease(boolean release) {
        this.release = release;
    }
}
