package com.zb.kl.busi.builder.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.ibatis.type.MyLocalDateTimeTypeHandler;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 构建-孪生体对象
 * </p>
 *
 * @author qianyue
 * @since 2024-01-24 11:20:36
 */
@Data
@TableName(value = "builder_twinning", autoResultMap = true)
@Schema(title = "构建-孪生体对象", description = "构建-孪生体对象")
public class BuilderTwinning implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @Schema(description = "主键id")
    @TableField("id")
    private String id;

    /**
     * 孪生体名字
     */
    @Schema(description = "孪生体编码")
    @TableField("code")
    private String code;

    /**
     * 父孪生体id
     */
    @Schema(description = "父孪生体id")
    @TableField("parent_id")
    private String parentId;

    /**
     * 所属能力中心
     */
    @Schema(description = "所属能力中心")
    @TableField("center")
    private String center;

    /**
     * 拥有人
     */
    @Schema(description = "拥有人")
    @TableField("owner")
    private String owner;

    /**
     * 版本id（版本表主键id）
     */
    @Schema(description = "版本id（版本表主键id）")
    @TableField("version_id")
    private String versionId;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @TableField(value = "create_time", typeHandler = MyLocalDateTimeTypeHandler.class)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @TableField(value = "update_time", typeHandler = MyLocalDateTimeTypeHandler.class)
    private LocalDateTime updateTime;

    /**
     * 构建前孪生体数据
     */
    @Schema(description = "构建前孪生体数据")
    @TableField("data")
    private String data;


}