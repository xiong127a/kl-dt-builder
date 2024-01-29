package com.zb.kl.busi.builder.controller;

import com.zb.kl.busi.builder.service.IBuilderTwinningService;
import com.zb.kl.busi.builder.service.impl.BuilderTwinningServiceImpl;
import com.zb.kl.common.APIResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;

/**
 * <p>
 * 构建-孪生体控制器
 * </p>
 *
 * @author qianyue
 * @since 2024-01-24 11:20:36
 */
@Slf4j
@Api(value = "构建-孪生体",tags = "构建-孪生体控制器")
@RestController
@RequestMapping("/builderTwinning")
public class BuilderTwinningController {

    @Resource
    private BuilderTwinningServiceImpl twinningService;

    @ApiOperation(value = "构建", notes = "构建（孪生体）")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(paramType = "query", name = "text", value = "模型定义", required = true, dataType = "String")
    })
    @GetMapping(value = "/build")
    public APIResponse<Boolean> build(@RequestParam("text") String text) {
        return twinningService.build(text);
    }
}
