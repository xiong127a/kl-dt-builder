package com.zb.kl.busi.gateway.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 孪生体分布信息
 */
@Data
public class DigitalTwinInstanceVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private List<ServerIpAndTwinCodeVO> serverIpTwinCodeList;

}
