package com.zb.kl.busi.builder.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(title = "孪生体实例", description = "孪生体实例")
public class InstanceTwin implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
    */
    @Schema(description = "主键id")
    @TableField("id")
    private String id;

    /**
     * 创建时间
    */
    @Schema(description = "创建时间")
    @TableField("create_time")
    private LocalDateTime createTime;

    /**
     * 更新时间
    */
    @Schema(description = "更新时间")
    @TableField("update_time")
    private LocalDateTime updateTime;

    /**
     * 孪生体实体名称
    */
    @Schema(description = "孪生体实体名称")
    @TableField("name")
    private String name;

    /**
     * 孪生体id
    */
    @Schema(description = "孪生体id")
    @TableField("ability_id")
    private String abilityId;

    /**
     * 孪生体编排id
    */
    @Schema(description = "孪生体编排id")
    @TableField("arrange_twin_id")
    private String arrangeTwinId;

    /**
     * 版本
    */
    @Schema(description = "版本")
    @TableField("version")
    private String version;


}