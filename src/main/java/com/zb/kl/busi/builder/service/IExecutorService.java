package com.zb.kl.busi.builder.service;

import com.zb.kl.busi.builder.vo.DigitalThreadDefinitionRequest;
import com.zb.kl.busi.builder.vo.DigitalThreadOnlineRequest;
import com.zb.kl.busi.builder.vo.DigitalThreadRequest;
import com.zb.kl.common.APIResponse;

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

}
