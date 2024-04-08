package com.zb.kl.busi.builder.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.builder.entity.BuilderRelation;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;



/**
 * <p>
 * 构建关系管理表 请求参数对象
 * </p>
 *
 * @author qianyue
 * @since 2024-04-01 17:49:36
 */
@ApiModel(value = "构建关系管理表请求对象",description = "构建关系管理表请求对象")
@Data
public class BuilderRelationVo extends BuilderRelation implements Serializable {

    @TableField(exist = false)
    @ApiModelProperty("当前页数")
    private Long pageNo;

    @TableField(exist = false)
    @ApiModelProperty("每页显示条数")
    private Long pageSize;

   

}
