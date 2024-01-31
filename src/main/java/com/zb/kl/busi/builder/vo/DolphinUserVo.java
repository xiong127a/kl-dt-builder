package com.zb.kl.busi.builder.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author: guo hao
 * @date: 2024/1/31 15:31
 * @description: dolphin user vo
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DolphinUserVo implements Serializable {

    private static final long serialVersionUID = 716904826724261596L;

    private String securityConfigType;

    private String sessionId;

}
