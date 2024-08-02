package com.zb.kl.busi.builder.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zb.kl.busi.builder.entity.BuilderRelation;
import com.zb.kl.busi.builder.manager.RelationManager;
import com.zb.kl.busi.builder.manager.RelationNode;
import com.zb.kl.busi.builder.mapper.BuilderRelationMapper;
import com.zb.kl.busi.builder.service.IBuilderRelationService;
import com.zb.kl.kldtmetadata.types.ModelType;
import com.zb.kl.kldtmetadata.types.RelationshipType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * <p>
 * 构建关系管理表 服务实现类
 * </p>
 *
 * @author qianyue
 * @since 2024-04-01 17:49:36
 */
@Slf4j
@Service
//@DS("igniteBuilder")
public class BuilderRelationServiceImpl extends ServiceImpl<BuilderRelationMapper, BuilderRelation> implements IBuilderRelationService {

    @Resource
    private RelationManager relationManager;

    @Override
    public void regain() {
        LambdaQueryWrapper<BuilderRelation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BuilderRelation::getMainType, ModelType.DigitalThread.name());
        List<BuilderRelation> list = this.list(wrapper);
        for (BuilderRelation builderRelation : list) {
            RelationNode relationNode = new RelationNode();
            relationNode.setId(builderRelation.getMainId());
            relationNode.setCode(builderRelation.getMainCode());
            relationNode.setModelType(ModelType.valueOf(builderRelation.getMainType()));
            relationNode.setRelationshipType(RelationshipType.DEPENDENCY);
            RelationNode refersRelationNode = new RelationNode();
            refersRelationNode.setId(builderRelation.getReferId());
            refersRelationNode.setCode(builderRelation.getReferCode());
            refersRelationNode.setModelType(ModelType.valueOf(builderRelation.getReferType()));
            refersRelationNode.setRelationshipType(RelationshipType.DEPENDENCY);
            relationManager.addRefersNode(relationNode.alias(), refersRelationNode);
            relationManager.addBeRefersNode(refersRelationNode.alias(), relationNode);
        }
    }
}