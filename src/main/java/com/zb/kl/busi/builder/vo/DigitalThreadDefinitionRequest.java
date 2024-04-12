package com.zb.kl.busi.builder.vo;

import com.zb.kl.kldtcommons.enums.ExecutionTypeEnum;
import lombok.*;
import lombok.experimental.SuperBuilder;

/**
 * @author: guo hao
 * @date: 2024/1/31 10:54
 * @description: digital thread definition request
 */
@Data
@ToString(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class DigitalThreadDefinitionRequest extends DigitalThreadRequest {

    private static final long serialVersionUID = 3459389775143336892L;

    //数字线程名字
    private String name;

    //任务
    private String taskDefinitionJson;

    //数字线程任务关系
    private String relationJson;

    //任务节点位置信息
    private String locations;

    //执行类型 0: 并行; 1: 串行等待; 2: 串行抛弃; 3: 串行优先
    private ExecutionTypeEnum executionType;

    //全局参数
    private String globalParams;

    private String otherParamsJson;

    //描述
    private String description;

}
