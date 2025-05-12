package com.zb.kl.busi.builder.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.ibatis.type.MyLocalDateTimeTypeHandler;

import java.io.Serial;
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
@Schema(title = "builder_data_schema对象", description = "builder_data_schema对象")
@Deprecated
public class BuilderDataSchema implements Serializable {

    @Serial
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
     * 构建前数字模型数据
     */

    @Schema(description = "构建前数据模型（原始）数据")
    @TableField("data")
    private String data;
}