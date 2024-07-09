package com.zb.kl.busi.builder.service;

import com.zb.kl.busi.builder.vo.DigitalThreadDefinitionRequest;
import com.zb.kl.busi.builder.vo.DigitalThreadOnlineRequest;
import com.zb.kl.busi.builder.vo.DigitalThreadRequest;
import com.zb.kl.common.APIResponse;
import com.zb.kl.kldtmetadata.metadata.AspectDefinition;
import com.zb.kl.kldtmetadata.metadata.TwinningDefinition;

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
     * @param aspectDefinition 孪生体更新时此处为null，数字模型更新时此处是当前需更新的最新数字模型
     * @return 是否成功
     */
    boolean collectSend(TwinningDefinition twinningDefinition, String objectName, AspectDefinition aspectDefinition);

    /**
     * 搜集数据并上传MinIO
     * @param id 孪生体模型id
     * @param objectName MinIO对象名字，若为null则使用id做为名字
     * @param aspectDefinition 孪生体更新时此处为null，数字模型更新时此处是当前需更新的最新数字模型
     * @return 是否成功
     */
    boolean collectSend(String id, String objectName, AspectDefinition aspectDefinition);

}
