package com.zb.kl.busi.builder.entity;

import cn.afterturn.easypoi.excel.annotation.Excel;
import cn.afterturn.easypoi.excel.annotation.ExcelIgnore;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.util.*;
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
@TableName("builder_twinning")
@ApiModel(value = "构建-孪生体对象", description = "构建-孪生体对象")
public class BuilderTwinning implements Serializable {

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
     * 拥有人
    */
    
    @ApiModelProperty("拥有人")
    @TableField("owner")
    private String owner;

    /**
     * 构建前孪生体数据
    */
    
    @ApiModelProperty("构建前孪生体数据")
    @TableField("data")
    private String data;

    /**
     * 所属能力中心
    */
    
    @ApiModelProperty("所属能力中心")
    @TableField("ability")
    private String ability;


}