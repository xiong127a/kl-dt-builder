package com.zb.kl.busi.builder.controller;

import com.zb.kl.busi.builder.service.impl.BuilderAspectServiceImpl;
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
 * 构建-数字模型控制器
 * </p>
 *
 * @author qianyue
 * @since 2024-01-26 16:57:49
 */
@Slf4j
@Api(value = "构建-数字模型",tags = "构建-数字模型控制器")
@RestController
@RequestMapping("/builderAspect")
public class BuilderAspectController {

    @Resource
    private BuilderAspectServiceImpl aspectService;

    @ApiOperation(value = "构建", notes = "构建数字模型")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(paramType = "query", name = "text", value = "模型定义", required = true, dataType = "String")
    })
    @GetMapping(value = "/build")
    public APIResponse<Boolean> build(@RequestParam("text") String text) {
        return aspectService.build(text);
    }


   

}
