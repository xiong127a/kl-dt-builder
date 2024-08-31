package com.zb.kl.busi.builder.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

/**
 * <p>
 * 保存项目 请求参数对象
 * </p>
 *
 * @author gxc
 * @since 2024-01-31 11:16:28
 */
@ApiModel(value = "保存项目请求对象",description = "保存项目对象")
@Data
public class SaveProjectVo {

    @ApiModelProperty("项目Code")
    private String code;

    @ApiModelProperty("项目名称")
    private String projectName;

    @ApiModelProperty("项目描述")
    private String description;

    @ApiModelProperty("所属用户")
    private String userName;

    @ApiModelProperty("上传文件")
    private MultipartFile file;

    @ApiModelProperty("原文件名称")
    private String fileName;
}
