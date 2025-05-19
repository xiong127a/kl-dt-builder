package com.zb.kl.busi.demo.Entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Schema(title = "示例demo的接口交互实体")
@Getter
@Setter
public class DemoVo  implements Serializable {

    private static final long serialVersionUID = -6515355025424622609L;

    @Schema(description = "id")
    private String id;


    @Schema(description = "名称")
    private String name;

}