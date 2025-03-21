package com.zb.kl.busi.builder.controller;

import com.zb.kl.common.APIResponse;
import com.zb.kl.kldtskeleton.parser.managers.InternalAiToolsManager;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 工具
 *
 * @author qianyue
 * @since 2025-03-20
 */
@Slf4j
@Api(value = "构建-工具",tags = "构建-工具")
@RestController
@RequestMapping("/tools")
public class BuilderToolsController {

    @Resource
    private InternalAiToolsManager manager;

    @ApiOperation(value = "列表（内置）", notes = "工具列表（内置）")
    @GetMapping(value = "/list")
    public APIResponse<Object> list() {
        return APIResponse.success(manager.values());
    }

    @ApiOperation(value = "详情（内置）", notes = "根据工具编码查询工具详情（内置）")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(paramType = "query", name = "code", value = "工具code", required = true, dataType = "String")
    })
    @GetMapping(value = "/detail")
    public APIResponse<Object> detail(@RequestParam("code") String code) {
        return APIResponse.success(manager.get(code));
    }
}
