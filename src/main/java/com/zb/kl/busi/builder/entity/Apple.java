package com.zb.kl.busi.builder.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import org.apache.ibatis.type.MyLocalDateTimeTypeHandler;
import org.apache.ignite.internal.util.typedef.internal.D;

import java.time.LocalDateTime;
import java.util.Date;

/**
 * .
 *
 * @author qianyue
 * @since 2024-07-30
 */
@Data
@TableName(value = "APPLE", autoResultMap = true)
public class Apple {

    private String id;
    private String name;

    @TableField(value = "CREATE_TIME", typeHandler = MyLocalDateTimeTypeHandler.class)
    private LocalDateTime createTime;
}
