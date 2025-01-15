package com.zb.kl.busi.builder.vo;

import cn.afterturn.easypoi.excel.annotation.ExcelIgnore;
import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.builder.entity.BuilderDataTable;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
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
@ApiModel(value = "builder_data_table请求对象",description = "builder_data_table请求对象")
@Data
@Deprecated
public class BuilderDataTableVo extends BuilderDataTable implements Serializable {

    @TableField(exist = false)
    @ApiModelProperty("当前页数")
    private Long pageNo;

    @TableField(exist = false)
    @ApiModelProperty("每页显示条数")
    private Long pageSize;

   

}
