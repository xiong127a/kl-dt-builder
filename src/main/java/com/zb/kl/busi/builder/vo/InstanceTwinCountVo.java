package com.zb.kl.busi.builder.vo;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 孪生体实体数量 请求参数对象
 * </p>
 *
 * @author guoxinchao
 * @since 2024-02-29 16:57:49
 */
@ApiModel(value = "孪生体实体数量请求对象",description = "孪生体实体数量请求对象")
@Data
public class InstanceTwinCountVo {

    @ApiModelProperty("编排孪生体id")
    private String twinIds;
}
