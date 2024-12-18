package com.zb.kl.busi.gateway.service;

import com.zb.kl.kldtcommons.entity.dto.RequestParamDto;

/**
 * 负载策略
 */
public interface LoadService {

    /**
     * 获取孪生体服务IP
     * @param requestParamDto
     * @return
     */
    String getServerIP(RequestParamDto requestParamDto);

}
