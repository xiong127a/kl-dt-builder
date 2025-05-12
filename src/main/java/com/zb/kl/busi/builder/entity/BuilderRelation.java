package com.zb.kl.busi.builder.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.ibatis.type.MyLocalDateTimeTypeHandler;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 构建关系管理表对象
 * </p>
 *
 * @author qianyue
 * @since 2024-04-01 17:49:36
 */
@Data
@TableName(value = "builder_relation", autoResultMap = true)
@Schema(title = "构建关系管理表对象", description = "构建关系管理表对象")
public class BuilderRelation implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
    */
    
    @Schema(description = "主键id")
    @TableId("id")
    private String id;

    /**
     * 主id
    */
    
    @Schema(description = "主id")
    @TableField("main_id")
    private String mainId;

    /**
     * 主名字
    */
    
    @Schema(description = "主编码")
    @TableField("main_code")
    private String mainCode;

    /**
     * 主类型
    */
    
    @Schema(description = "主类型")
    @TableField("main_type")
    private String mainType;

    /**
     * 引用id
    */
    
    @Schema(description = "引用id")
    @TableField("refer_id")
    private String referId;

    /**
     * 引用名字
    */
    
    @Schema(description = "引用编码")
    @TableField("refer_code")
    private String referCode;

    /**
     * 引用类型
    */
    
    @Schema(description = "引用类型")
    @TableField("refer_type")
    private String referType;

    /**
     * 关系类型
    */
    
    @Schema(description = "关系类型")
    @TableField("relation_type")
    private String relationType;

    /**
     * 提示
    */
    
    @Schema(description = "提示")
    @TableField("msg")
    private String msg;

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


}