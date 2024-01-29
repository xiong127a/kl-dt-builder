package com.zb.kl.busi.builder.vo;

import cn.afterturn.easypoi.excel.annotation.ExcelIgnore;
import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.builder.entity.BuilderTwinning;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;



/**
 * <p>
 * 构建-孪生体 请求参数对象
 * </p>
 *
 * @author qianyue
 * @since 2024-01-24 11:20:36
 */
@ApiModel(value = "构建-孪生体请求对象",description = "构建-孪生体请求对象")
@Data
public class BuilderTwinningVo extends BuilderTwinning implements Serializable {

    @TableField(exist = false)
    @ApiModelProperty("当前页数")
    private Long pageNo;

    @TableField(exist = false)
    @ApiModelProperty("每页显示条数")
    private Long pageSize;

   

}
