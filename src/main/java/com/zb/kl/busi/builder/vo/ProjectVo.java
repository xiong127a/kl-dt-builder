package com.zb.kl.busi.builder.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * 项目
 * </p>
 *
 * @author gxc
 * @since 2024-01-31 11:16:28
 */
@Schema(title = "项目",description = "项目对象")
@Data
public class ProjectVo {

    @Schema(description = "项目编码")
    private String code;


    @Schema(description = "项目描述")
    private String description;

    @Schema(description = "主键id")
    private String id;

    @Schema(description = "项目名称")
    private String name;

    @Schema(description = "创建时间")
    private String createTime;

    @Schema(description = "更新时间")
    private String updateTime;

    @Schema(description = "创建人id")
    private String userId;

    @Schema(description = "创建人名称")
    private String userName;

    private String fileUrl;

    private String imageUrl;
}
