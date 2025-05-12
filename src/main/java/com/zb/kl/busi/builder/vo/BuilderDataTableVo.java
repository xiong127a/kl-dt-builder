package com.zb.kl.busi.builder.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.builder.entity.BuilderDataTable;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;



/**
 * <p>
 * builder_data_table 请求参数对象
 * </p>
 *
 * @author qianyue
 * @since 2024-12-26 16:43:18
 */
@Schema(title = "builder_data_table请求对象",description = "builder_data_table请求对象")
@Data
@Deprecated
public class BuilderDataTableVo extends BuilderDataTable implements Serializable {

    @TableField(exist = false)
    @Schema(description = "当前页数")
    private Long pageNo;

    @TableField(exist = false)
    @Schema(description = "每页显示条数")
    private Long pageSize;

   

}
