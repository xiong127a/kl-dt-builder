package com.zb.kl.busi.builder.controller;


import com.zb.kl.busi.builder.service.IBuilderTwinningVersionService;
import com.zb.kl.common.APIResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;

/**
 * <p>
 * builder_twinning_version控制器
 * </p>
 *
 * @author qianyue
 * @since 2024-02-22 14:51:34
 */
@Slf4j
@Tag(name = "构建-孪生体模型版本",description = "构建-孪生体模型版本")
@RestController
@RequestMapping("/builderTwinningVersion")
public class BuilderTwinningVersionController {

    @Resource
    private IBuilderTwinningVersionService twinningVersionService;

    @Operation(
            summary = "孪生体模型版本",
            description = "根据孪生体模型id查询该孪生体模型的版本集合",
            parameters = {
                    @Parameter(name = "tid", description = "孪生体模型id", required = true, in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/listByTid")
    public APIResponse<Object> listByTid(@RequestParam("tid") String tid) {
        return APIResponse.success(twinningVersionService.listByTid(tid));
    }

}
