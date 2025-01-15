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

import java.io.Serial;
import java.util.*;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * builder_data_schema对象
 * </p>
 *
 * @author qianyue
 * @since 2024-09-24 18:00:33
 */
@Data
@TableName(value = "builder_data_schema", autoResultMap = true)
@ApiModel(value = "builder_data_schema对象", description = "builder_data_schema对象")
@Deprecated
public class BuilderDataSchema implements Serializable {

    @Serial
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
     * 构建前数字模型数据
     */

    @ApiModelProperty("构建前数据模型（原始）数据")
    @TableField("data")
    private String data;
}