package com.zb.kl.busi.builder.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.builder.entity.BuilderTwinningVersion;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;



/**
 * <p>
 * builder_twinning_version 请求参数对象
 * </p>
 *
 * @author qianyue
 * @since 2024-02-22 14:51:34
 */
@ApiModel(value = "builder_twinning_version请求对象",description = "builder_twinning_version请求对象")
@Data
public class BuilderTwinningVersionVo extends BuilderTwinningVersion implements Serializable {

    @TableField(exist = false)
    @ApiModelProperty("当前页数")
    private Long pageNo;

    @TableField(exist = false)
    @ApiModelProperty("每页显示条数")
    private Long pageSize;

   

}
