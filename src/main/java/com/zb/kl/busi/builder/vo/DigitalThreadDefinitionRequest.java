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

    private String name;

    private String taskDefinitionJson;

    private String relationJson;

    private String locations;

    private ExecutionTypeEnum executionType;

    private String globalParams;

    private String otherParamsJson;

    private String description;

}
