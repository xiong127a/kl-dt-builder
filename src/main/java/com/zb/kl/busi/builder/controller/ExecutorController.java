package com.zb.kl.busi.builder.controller;

import com.zb.kl.busi.builder.service.IExecutorService;
import com.zb.kl.busi.builder.vo.DigitalThreadDefinitionRequest;
import com.zb.kl.busi.builder.vo.DigitalThreadOnlineRequest;
import com.zb.kl.busi.builder.vo.DigitalThreadRequest;
import com.zb.kl.common.APIResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author: guo hao
 * @date: 2024/1/31 11:05
 * @description: 执行器 controller
 */
@Slf4j
@Api(tags = "执行器")
@RestController
@RequiredArgsConstructor
@RequestMapping("/executor")
public class ExecutorController {

    @Resource
    private final IExecutorService executorService;

    @ApiOperation(value = "发布数字线程")
    @PostMapping("/releaseDigitalThread")
    public APIResponse<Object> releaseDigitalThread(@RequestBody DigitalThreadDefinitionRequest request) {
        log.info("enter ExecutorController.releaseDigitalThread()");

        return this.executorService.releaseDigitalThread(request);
    }

    @ApiOperation(value = "撤销数字线程")
    @PostMapping("/revokeDigitalThread")
    public APIResponse<Object> revokeDigitalThread(@RequestBody DigitalThreadRequest request) {
        log.info("enter ExecutorController.revokeDigitalThread()");

        return this.executorService.revokeDigitalThread(request);
    }

    @ApiOperation(value = "上线数字线程")
    @PostMapping("/onlineDigitalThread")
    public APIResponse<Object> onlineDigitalThread(@RequestBody DigitalThreadOnlineRequest request) {
        log.info("enter ExecutorController.onlineDigitalThread()");

        return this.executorService.onlineDigitalThread(request);
    }

    @ApiOperation(value = "下线数字线程")
    @PostMapping("/offlineDigitalThread")
    public APIResponse<Object> offlineDigitalThread(@RequestBody DigitalThreadRequest request) {
        log.info("enter ExecutorController.offlineDigitalThread()");

        return this.executorService.offlineDigitalThread(request);
    }

}
