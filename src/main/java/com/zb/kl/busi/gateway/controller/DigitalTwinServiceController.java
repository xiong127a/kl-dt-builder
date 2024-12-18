package com.zb.kl.busi.gateway.controller;


import com.alibaba.fastjson.JSONObject;
import com.zb.kl.busi.gateway.service.IDigitalTwinServiceService;
import com.zb.kl.common.APIResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import javax.annotation.Resource;

/**
 * <p>
 * 孪生体服务
 * </p>
 *
 */
@Slf4j
@Api(value = "孪生体服务",tags = "孪生体服务")
@RestController
@RequestMapping("/gigitalTwinService")
public class DigitalTwinServiceController {

    @Resource
    private IDigitalTwinServiceService iDigitalTwinServiceService;

    @ApiOperation(value = "通过孪生体code初始化孪生体服务",notes = "通过孪生体code初始化孪生体服务")
    @GetMapping(value = "/initTwinServiceByTwinCode/{twinCode}")
    public APIResponse<Object> initTwinServiceByTwinCode(@PathVariable("twinCode") String twinCode){
        log.info("DigitalTwinServiceController.initTwinServiceByTwinCode-通过孪生体code初始化孪生体服务请求参数为:twinCode={}", twinCode);
        APIResponse<Object> response = iDigitalTwinServiceService.initTwinServiceByTwinCode(twinCode);
        log.info("DigitalTwinServiceController.initTwinServiceByTwinCode-通过孪生体code初始化孪生体服务响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

}
