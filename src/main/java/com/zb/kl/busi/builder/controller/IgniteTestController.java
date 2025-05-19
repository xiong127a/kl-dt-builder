package com.zb.kl.busi.builder.controller;

import com.zb.kl.kldtcommons.utils.response.Response;
import com.zb.kl.util.IgniteCacheUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;

@Slf4j
@Tag(name = "ignite测试接口",description = "ignite测试接口")
@RestController
@RequestMapping("/igniteTest")
public class IgniteTestController {

    @Operation(summary = "setCache",description = "setCache")
    @GetMapping(value = "/setCache/{key}/{value}")
    public Response setCache(@PathVariable("key") String key, @PathVariable("value") String value) {
        IgniteCacheUtil.addValue(key, value);
        return null;
    }

    @Operation(summary = "getCache",description = "getCache")
    @GetMapping(value = "/getCache/{key}")
    public Response getCache(@PathVariable("key") String key) {
        Object value = IgniteCacheUtil.getObjValue(key);
        return Response.success(value);
    }

}
