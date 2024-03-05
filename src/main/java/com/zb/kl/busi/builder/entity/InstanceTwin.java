package com.zb.kl.busi.builder.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 孪生体实例-对象
 * </p>
 *
 * @author guoxinchao
 * @since 2024-01-26 16:57:49
 */
@Data
@TableName("instance_twin")
@ApiModel(value = "孪生体实例", description = "孪生体实例")
public class InstanceTwin implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
    */
    @ApiModelProperty("主键id")
    @TableField("id")
    private String id;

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

    /**
     * 孪生体实体名称
    */
    @ApiModelProperty("孪生体实体名称")
    @TableField("name")
    private String name;

    /**
     * 孪生体id
    */
    @ApiModelProperty("孪生体id")
    @TableField("ability_id")
    private String abilityId;

    /**
     * 孪生体编排id
    */
    @ApiModelProperty("孪生体编排id")
    @TableField("arrange_twin_id")
    private String arrangeTwinId;

    /**
     * 版本
    */
    @ApiModelProperty("版本")
    @TableField("version")
    private String version;


}