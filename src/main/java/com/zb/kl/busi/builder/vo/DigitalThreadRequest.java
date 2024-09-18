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

    //项目 code(能力中心id)
    private Long projectCode;

    //所属实体code
    private String belongEntityCode;

    //数字线程 code
    private Long digitalThreadCode;

    //数字线程版本
    private Integer digitalThreadVersion;

    private Integer timeout;

}
