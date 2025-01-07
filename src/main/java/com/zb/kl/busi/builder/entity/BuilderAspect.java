package com.zb.kl.busi.builder.entity;

import cn.afterturn.easypoi.excel.annotation.Excel;
import cn.afterturn.easypoi.excel.annotation.ExcelIgnore;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.ibatis.type.MyLocalDateTimeTypeHandler;

import java.util.*;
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
@ApiModel(value = "构建-数字模型对象", description = "构建-数字模型对象")
public class BuilderAspect implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
    */
    
    @ApiModelProperty("主键id")
    @TableField("id")
    private String id;

    /**
     * 编码
     */
    @ApiModelProperty("编码")
    @TableField("code")
    private String code;

    /**
     * 名称
     */
    @ApiModelProperty("名称")
    @TableField("name")
    private String name;

    /**
     * 种类
     */
    @ApiModelProperty("种类")
    @TableField("category")
    private String category;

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

    /**
     * 拥有人
    */
    
    @ApiModelProperty("拥有人")
    @TableField("owner")
    private String owner;

    /**
     * 构建前数字模型数据
    */
    
    @ApiModelProperty("构建前数字模型数据")
    @TableField("data")
    private String data;

    /**
     * 所属能力中心
    */
    
    @ApiModelProperty("所属能力中心")
    @TableField("ability")
    private String ability;


}