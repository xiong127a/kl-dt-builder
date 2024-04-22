package com.zb.kl.busi.builder.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.builder.entity.BuilderRelation;


/**
 * <p>
 * 构建关系管理表 服务类
 * </p>
 *
 * @author qianyue
 * @since 2024-04-01 17:49:36
 */
public interface IBuilderRelationService extends IService<BuilderRelation> {

    void regain();
}