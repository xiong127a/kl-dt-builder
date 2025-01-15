package com.zb.kl.busi.builder.vo;

import cn.afterturn.easypoi.excel.annotation.ExcelIgnore;
import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.builder.entity.BuilderDataSchema;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;



/**
 * <p>
 * builder_data_schema 请求参数对象
 * </p>
 *
 * @author qianyue
 * @since 2024-09-24 18:00:33
 */
@ApiModel(value = "builder_data_schema请求对象",description = "builder_data_schema请求对象")
@Data
@Deprecated
public class BuilderDataSchemaVo extends BuilderDataSchema implements Serializable {

    @TableField(exist = false)
    @ApiModelProperty("当前页数")
    private Long pageNo;

    @TableField(exist = false)
    @ApiModelProperty("每页显示条数")
    private Long pageSize;

   

}
