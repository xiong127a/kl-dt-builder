package com.zb.kl.busi.builder.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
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
@ApiModel(value = "构建关系管理表对象", description = "构建关系管理表对象")
public class BuilderRelation implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
    */
    
    @ApiModelProperty("主键id")
    @TableId("id")
    private String id;

    /**
     * 主id
    */
    
    @ApiModelProperty("主id")
    @TableField("main_id")
    private String mainId;

    /**
     * 主名字
    */
    
    @ApiModelProperty("主编码")
    @TableField("main_code")
    private String mainCode;

    /**
     * 主类型
    */
    
    @ApiModelProperty("主类型")
    @TableField("main_type")
    private String mainType;

    /**
     * 引用id
    */
    
    @ApiModelProperty("引用id")
    @TableField("refer_id")
    private String referId;

    /**
     * 引用名字
    */
    
    @ApiModelProperty("引用编码")
    @TableField("refer_code")
    private String referCode;

    /**
     * 引用类型
    */
    
    @ApiModelProperty("引用类型")
    @TableField("refer_type")
    private String referType;

    /**
     * 关系类型
    */
    
    @ApiModelProperty("关系类型")
    @TableField("relation_type")
    private String relationType;

    /**
     * 提示
    */
    
    @ApiModelProperty("提示")
    @TableField("msg")
    private String msg;

    /**
     * 创建时间
     */

    @ApiModelProperty("创建时间")
    @TableField(value = "create_time", typeHandler = MyLocalDateTimeTypeHandler.class)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */

    @ApiModelProperty("更新时间")
    @TableField(value = "update_time", typeHandler = MyLocalDateTimeTypeHandler.class)
    private LocalDateTime updateTime;


}