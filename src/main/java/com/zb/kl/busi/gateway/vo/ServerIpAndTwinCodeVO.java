package com.zb.kl.busi.gateway.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.Set;

/**
 * 孪生体分布信息
 */
@Data
public class ServerIpAndTwinCodeVO implements Serializable {

    private static final long serialVersionUID = 1L;

    //节点ip
    private String serverIp;

    //孪生体code集合
    private Set<String> twinCodeSet;
}