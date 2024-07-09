package com.zb.kl.busi.builder.service;

import com.zb.kl.common.APIResponse;
import com.zb.kl.kldtmetadata.metadata.BaseModelDefinition;

import java.util.List;

/**
 * @author: guo hao
 * @date: 2024/2/22 15:25
 * @description: digital system service
 */
public interface IDigitalSystemService {

    /**
     * 校验数字系统
     * @param dataSourceParam
     * @return
     */
    APIResponse<Object> checkDigitalSystem(String dataSourceParam);

    /**
     * 测试连接
     * @param dataSourceParam
     * @return
     */
    APIResponse<Object> testConnect(String dataSourceParam);

    /**
     * 数字系统列表
     * @param name 名称
     * @return 数字系统列表
     */
    APIResponse<Object> listDataSource(String name);

    /**
     * 数字系统模型列表
     * @return 数字系统模型列表
     */
    List<BaseModelDefinition> listModels();

    /**
     * 根据数字系统id查询数字系统详情
     * @param id 数字系统id
     * @return 数字系统详情
     */
    BaseModelDefinition getModelById(String id);
}
