package com.zb.kl.busi.gateway.controller;


import com.alibaba.fastjson.JSONObject;
import com.zb.kl.busi.gateway.service.IDigitalTwinServiceService;
import com.zb.kl.common.APIResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.annotation.Resource;

/**
 * <p>
 * 孪生体服务
 * </p>
 *
 */
@Slf4j
@Tag(name = "孪生体服务",description = "孪生体服务")
@RestController
@RequestMapping("/digitalTwinService")
public class DigitalTwinServiceController {

    @Resource
    private IDigitalTwinServiceService iDigitalTwinServiceService;

    @Operation(summary = "通过孪生体code初始化孪生体服务",description = "通过孪生体code初始化孪生体服务")
    @GetMapping(value = "/initTwinServiceByTwinCode/{twinCode}")
    public APIResponse<Object> initTwinServiceByTwinCode(@PathVariable("twinCode") String twinCode){
        log.info("DigitalTwinServiceController.initTwinServiceByTwinCode-通过孪生体code初始化孪生体服务请求参数为:twinCode={}", twinCode);
        APIResponse<Object> response = iDigitalTwinServiceService.initTwinServiceByTwinCode(twinCode);
        log.info("DigitalTwinServiceController.initTwinServiceByTwinCode-通过孪生体code初始化孪生体服务响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

}
