package com.zb.kl.busi.gateway.service;

import com.zb.kl.common.APIResponse;
import com.zb.kl.kldtcommons.entity.dto.RequestParamDto;


/**
 * <p>
 * 孪生体服务的表 服务类
 * </p>
 */
public interface IDigitalTwinServiceService {

    /**
     * 通过twinCode初始化孪生体实体
     * @param twinCode
     * @return
     */
    APIResponse initTwinServiceByTwinCode(String twinCode);

}