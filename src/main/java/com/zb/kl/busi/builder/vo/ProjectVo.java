package com.zb.kl.busi.builder.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 项目
 * </p>
 *
 * @author gxc
 * @since 2024-01-31 11:16:28
 */
@ApiModel(value = "项目",description = "项目对象")
@Data
public class ProjectVo {

    @ApiModelProperty("项目编码")
    private String code;


    @ApiModelProperty("项目描述")
    private String description;

    @ApiModelProperty("主键id")
    private String id;

    @ApiModelProperty("项目名称")
    private String name;

    @ApiModelProperty("创建时间")
    private String createTime;

    @ApiModelProperty("更新时间")
    private String updateTime;

    @ApiModelProperty("创建人id")
    private String userId;

    @ApiModelProperty("创建人名称")
    private String userName;

    private String fileUrl;

    private String imageUrl;
}
