package com.zb.kl.busi.builder.controller;

import com.zb.kl.busi.builder.service.IDigitalSystemService;
import com.zb.kl.common.APIResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * @author: guo hao
 * @date: 2024/2/22 15:48
 * @description: digital system controller
 */
@Slf4j
@Tag(name = "数字系统")
@RestController
@RequiredArgsConstructor
@RequestMapping("/digitalSystem")
public class DigitalSystemController {

    private final IDigitalSystemService digitalSystemService;

    @Operation(summary = "校验数字系统参数")
    @PostMapping("/checkDigitalSystem")
    public APIResponse<Object> checkDigitalSystem(@RequestParam("digitalSystemParam") String digitalSystemParam) {
        log.info("enter DigitalSystemController.checkDigitalSystem()");

        return this.digitalSystemService.checkDigitalSystem(digitalSystemParam);
    }

    @Operation(summary = "测试连接")
    @PostMapping("/testConnect")
    public APIResponse<Object> testConnect(@RequestParam("digitalSystemParam") String digitalSystemParam) {
        log.info("enter DigitalSystemController.testConnect()");

        return this.digitalSystemService.testConnect(digitalSystemParam);
    }

    @Operation(summary = "数字系统列表")
    @PostMapping("/listDataSource")
    public APIResponse<Object> listDataSource(@RequestParam("name") String name) {
        log.info("enter DigitalSystemController.listDataSource()");

        return this.digitalSystemService.listDataSource(name);
    }

    @Operation(summary = "数字系统模型列表")
    @PostMapping("/listModels")
    public APIResponse<Object> listModels() {
        log.info("enter DigitalSystemController.listModels()");

        return APIResponse.success(this.digitalSystemService.listModels());
    }

    @Operation(
            summary = "模型查询",
            description = "根据id查询数字系统模型定义（id）",
            parameters = {
                    @Parameter(name = "id", description = "数字系统模型id", required = true, in = ParameterIn.QUERY)
            }
    )
    @GetMapping("/getModelById")
    public APIResponse<Object> getModelById(String id) {
        log.info("enter DigitalSystemController.getModelById()");

        return APIResponse.success(this.digitalSystemService.getModelById(id));
    }

}
