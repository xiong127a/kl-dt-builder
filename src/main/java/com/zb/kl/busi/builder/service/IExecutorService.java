package com.zb.kl.busi.builder.service;

import com.zb.kl.busi.builder.vo.DigitalThreadDefinitionRequest;
import com.zb.kl.busi.builder.vo.DigitalThreadOnlineRequest;
import com.zb.kl.busi.builder.vo.DigitalThreadRequest;
import com.zb.kl.common.APIResponse;
import com.zb.kl.kldtcommons.metadata.TwinningDefinition;

/**
 * @author: guo hao
 * @date: 2024/1/30 16:51
 * @description: 执行器 service
 */
public interface IExecutorService {

    /**
     * 发布数字线程
     * @param request
     */
    APIResponse<Object> releaseDigitalThread(DigitalThreadDefinitionRequest request);

    /**
     * 撤销数字线程
     * @param request
     */
    APIResponse<Object> revokeDigitalThread(DigitalThreadRequest request);

    /**
     * 上线数字线程
     * @param request
     */
    APIResponse<Object> onlineDigitalThread(DigitalThreadOnlineRequest request);

    /**
     * 下线数字线程
     * @param request
     */
    APIResponse<Object> offlineDigitalThread(DigitalThreadRequest request);

    /**
     * 搜集数据并上传MinIO
     * @param twinningDefinition 孪生体模型
     * @param objectName MinIO对象名字，若为null则使用id做为名字
     * @return 是否成功
     */
    boolean collectSend(TwinningDefinition twinningDefinition, String objectName);

    /**
     * 搜集数据并上传MinIO
     * @param id 孪生体模型id
     * @param objectName MinIO对象名字，若为null则使用id做为名字
     * @return 是否成功
     */
    boolean collectSend(String id, String objectName);

}
