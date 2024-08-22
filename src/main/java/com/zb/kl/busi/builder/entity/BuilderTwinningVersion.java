package com.zb.kl.busi.builder.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * builder_twinning_version对象
 * </p>
 *
 * @author qianyue
 * @since 2024-02-22 14:51:34
 */
@Data
@TableName(value = "builder_twinning_version", autoResultMap = true)
@ApiModel(value = "builder_twinning_version对象", description = "builder_twinning_version对象")
public class BuilderTwinningVersion implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
    */
    
    @ApiModelProperty("主键id")
    @TableId("id")
    private String id;

    /**
     * 孪生体模型id
    */
    
    @ApiModelProperty("孪生体模型id")
    @TableField("tid")
    private String tid;

    /**
     * 版本号
    */
    
    @ApiModelProperty("版本号")
    @TableField("version")
    private String version;

    /**
     * 是否启用
    */
    
    @ApiModelProperty("是否启用")
    @TableField("enabled")
    private Boolean enabled;

    /**
     * 模型定义
    */
    
    @ApiModelProperty("模型定义")
    @TableField("data")
    private String data;

    /**
     * 创建时间
    */
    
    @ApiModelProperty("创建时间")
    @TableField("create_time")
    private LocalDateTime createTime;

    /**
     * 更新时间
    */
    
    @ApiModelProperty("更新时间")
    @TableField("update_time")
    private LocalDateTime updateTime;


}