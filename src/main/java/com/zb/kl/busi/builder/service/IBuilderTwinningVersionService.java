package com.zb.kl.busi.builder.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.builder.entity.BuilderTwinningVersion;

import java.util.List;


/**
 * <p>
 * builder_twinning_version 服务类
 * </p>
 *
 * @author qianyue
 * @since 2024-02-22 14:51:34
 */
public interface IBuilderTwinningVersionService extends IService<BuilderTwinningVersion> {

    /**
     * 根据孪生体模型id查询该孪生体模型的各个版本
     * @param tid 孪生体模型id
     * @return 孪生体模型的各个版本集合
     */
    List<BuilderTwinningVersion> listByTid(String tid);
}