package com.zb.kl.busi.builder.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.builder.entity.DigitalSystemPathEntity;

import java.util.Map;
import java.util.Set;

/**
 * @author: guo hao
 * @date: 2024/2/2 16:22
 * @description: digital system path service
 */
@Deprecated
public interface IDigitalSystemPathService extends IService<DigitalSystemPathEntity> {

    /**
     * 解析数字系统定义
     * @param basePackage
     */
    void resolver(String basePackage);

    /**
     * 根据数字模型获取数字系统定义信息
     * @param models
     * @return
     */
    Map<String, DigitalSystemPathEntity> getDigitalSystemByModels(Set<String> models);

}
