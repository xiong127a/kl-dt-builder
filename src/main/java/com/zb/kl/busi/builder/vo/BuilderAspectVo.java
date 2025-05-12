package com.zb.kl.busi.builder.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.builder.entity.BuilderAspect;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;



/**
 * <p>
 * 构建-数字模型 请求参数对象
 * </p>
 *
 * @author qianyue
 * @since 2024-01-26 16:57:49
 */
@Schema(title = "构建-数字模型请求对象",description = "构建-数字模型请求对象")
@Data
public class BuilderAspectVo extends BuilderAspect implements Serializable {

    @TableField(exist = false)
    @Schema(description = "当前页数")
    private Long pageNo;

    @TableField(exist = false)
    @Schema(description = "每页显示条数")
    private Long pageSize;

   

}
