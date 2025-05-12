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
 * 构建-数字模型对象
 * </p>
 *
 * @author qianyue
 * @since 2024-01-26 16:57:49
 */
@Data
@TableName(value = "builder_aspect", autoResultMap = true)
@Schema(title = "构建-数字模型对象", description = "构建-数字模型对象")
public class BuilderAspect implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
    */
    
    @Schema(description = "主键id")
    @TableField("id")
    private String id;

    /**
     * 编码
     */
    @Schema(description = "编码")
    @TableField("code")
    private String code;

    /**
     * 名称
     */
    @Schema(description = "名称")
    @TableField("name")
    private String name;

    /**
     * 种类
     */
    @Schema(description = "种类")
    @TableField("category")
    private String category;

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
     * 拥有人
    */
    
    @Schema(description = "拥有人")
    @TableField("owner")
    private String owner;

    /**
     * 构建前数字模型数据
    */
    
    @Schema(description = "构建前数字模型数据")
    @TableField("data")
    private String data;

    /**
     * 所属能力中心
    */
    
    @Schema(description = "所属能力中心")
    @TableField("ability")
    private String ability;


}