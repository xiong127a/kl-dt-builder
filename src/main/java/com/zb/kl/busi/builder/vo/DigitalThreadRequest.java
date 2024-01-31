package com.zb.kl.busi.builder.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;

/**
 * @author: guo hao
 * @date: 2024/1/31 10:51
 * @description: digital thread request
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class DigitalThreadRequest implements Serializable {

    private static final long serialVersionUID = 2590620768158288069L;

    private Long userId;

    private String username;

    private Long projectCode;

    private Long digitalThreadCode;

    private Integer digitalThreadVersion;

    private Integer timeout;

}
