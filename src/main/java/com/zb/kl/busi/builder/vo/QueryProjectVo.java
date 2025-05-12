package com.zb.kl.busi.builder.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * 项目查询对象
 * </p>
 *
 * @author gxc
 * @since 2024-01-31 11:16:28
 */
@Schema(title = "项目查询对象",description = "项目查询对象")
@Data
public class QueryProjectVo {

    @Schema(description = "查询条件")
    private String projectName;

    @Schema(description = "主键ids，多个用逗号拼接")
    private String ids;

    @Schema(description = "code，多个用逗号拼接")
    private String codes;

    @Schema(description = "当前页数")
    private Long pageNo;

    @Schema(description = "每页显示条数")
    private Long pageSize;
}
