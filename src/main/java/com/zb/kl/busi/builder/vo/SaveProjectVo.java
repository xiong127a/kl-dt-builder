package com.zb.kl.busi.builder.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * 保存项目 请求参数对象
 * </p>
 *
 * @author gxc
 * @since 2024-01-31 11:16:28
 */
@Schema(title = "保存项目请求对象",description = "保存项目对象")
@Data
public class SaveProjectVo {

    @Schema(description = "项目Code")
    private String code;

    @Schema(description = "项目名称")
    private String projectName;

    @Schema(description = "项目描述")
    private String description;

    @Schema(description = "所属用户")
    private String userName;

    @Schema(description = "原文件名称")
    private String fileName;
}
