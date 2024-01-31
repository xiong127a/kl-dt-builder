package com.zb.kl.busi.builder.vo;

import com.zb.kl.kldtcommons.enums.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

/**
 * @author: guo hao
 * @date: 2024/1/31 10:56
 * @description: digital thread online request
 */
@Data
@ToString(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class DigitalThreadOnlineRequest extends DigitalThreadRequest {

    private static final long serialVersionUID = -6356238606765678915L;

    private FailureStrategyEnum failureStrategy;

    private String scheduleTime;

    private Integer testFlag;

    private NoticeStrategyEnum noticeStrategy;

    private String startNodeList;

    private Integer expectedParallelismNumber;

    private String startParams;

    private RunningTypeEnum runningType;

    private DependentTypeEnum dependentType;

    private PriorityEnum instancePriority;

    private String workerGroup;

    private Integer warningGroupId;

    private String tenantCode;

    private Long environmentCode;

    private Integer dryRun;

    private ExecutionOrder executionOrder;

    private RunModeEnum runModeEnum;

    private ComplementDependentMode complementDependentMode;

    private Boolean allLevelDependent;

}
