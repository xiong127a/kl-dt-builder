package com.zb.kl.busi.builder.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;
import java.util.Date;

/**
 * @author: guo hao
 * @date: 2024/2/2 16:05
 * @description: digital system path entity
 */
@Data
@ToString
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@TableName("digital_system_path")
@Deprecated
public class DigitalSystemPathEntity implements Serializable {

    private static final long serialVersionUID = -242292702457819076L;

    /**
     * id 主键 自增
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 数字系统 code
     */
    private String digitalSystemCode;

    /**
     * 数字系统定义实现类全类名
     */
    private String digitalSystemPath;

    /**
     * 数字系统连接参数实现类全类名
     */
    private String digitalSystemConnectionPath;

    /**
     * 逻辑删除 0: 未删除; 1: 已删除
     */
    @TableLogic
    private Integer deleteFlag;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;

}
