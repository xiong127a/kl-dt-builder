package com.zb.kl.busi.demo.Entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.io.Serializable;


@Schema(title = "demo_test对象", description = "")
@Data
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("demo_test")
public class DemoEntity implements Serializable {

    private static final long serialVersionUID = -6515355025424622609L;

    @TableId("id")
    private String id;

    @TableField("name")
    private String name;

}
