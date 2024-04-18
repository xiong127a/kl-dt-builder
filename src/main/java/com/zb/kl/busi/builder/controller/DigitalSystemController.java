package com.zb.kl.busi.builder.controller;

import com.zb.kl.busi.builder.service.IDigitalSystemService;
import com.zb.kl.common.APIResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author: guo hao
 * @date: 2024/2/22 15:48
 * @description: digital system controller
 */
@Slf4j
@Api(tags = "数字系统")
@RestController
@RequiredArgsConstructor
@RequestMapping("/digitalSystem")
public class DigitalSystemController {

    private final IDigitalSystemService digitalSystemService;

    @ApiOperation(value = "校验数字系统参数")
    @PostMapping("/checkDigitalSystem")
    public APIResponse<Object> checkDigitalSystem(@RequestParam("digitalSystemParam") String digitalSystemParam) {
        log.info("enter DigitalSystemController.checkDigitalSystem()");

        return this.digitalSystemService.checkDigitalSystem(digitalSystemParam);
    }

    @ApiOperation(value = "测试连接")
    @PostMapping("/testConnect")
    public APIResponse<Object> testConnect(@RequestParam("digitalSystemParam") String digitalSystemParam) {
        log.info("enter DigitalSystemController.testConnect()");

        return this.digitalSystemService.testConnect(digitalSystemParam);
    }

    @ApiOperation(value = "数字系统列表")
    @PostMapping("/listDataSource")
    public APIResponse<Object> listDataSource(@RequestParam("name") String name) {
        log.info("enter DigitalSystemController.listDataSource()");

        return this.digitalSystemService.listDataSource(name);
    }

    @ApiOperation(value = "数字系统模型列表")
    @PostMapping("/listModels")
    public APIResponse<Object> listModels() {
        log.info("enter DigitalSystemController.listModels()");

        return APIResponse.success(this.digitalSystemService.listModels());
    }

}
