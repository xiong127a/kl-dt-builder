package com.zb.kl.busi.builder.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zb.kl.busi.builder.entity.Apple;
import com.zb.kl.busi.builder.service.IAppleService;
import com.zb.kl.busi.builder.service.IAppleTemplateService;
import com.zb.kl.common.APIResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * .
 *
 * @author qianyue
 * @since 2024-07-30
 */
@Slf4j
@Api(value = "苹果测试",tags = "苹果测试")
@RestController
@RequestMapping("/apple")
public class AppleController {

    @Resource
    private IAppleService appleService;
    @Resource
    private IAppleTemplateService appleTemplateService;

    @ApiOperation(value = "list", notes = "list")
    @PostMapping(value = "/list")
    public APIResponse<List<Apple>> list() {
        return APIResponse.success(appleService.list());
    }

    @ApiOperation(value = "save", notes = "save")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(paramType = "query", name = "entity", value = "实体json", required = true, dataType = "String")
    })
    @PostMapping(value = "/save")
    public APIResponse<Object> save(@RequestBody Apple entity) {
        return APIResponse.success(appleService.saveOrUpdate(entity));
    }

    @ApiOperation(value = "save2", notes = "save2")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(paramType = "query", name = "entity", value = "实体json", required = true)
    })
    @PostMapping(value = "/save2")
    public APIResponse<Object> save2(@RequestBody String entity) {
        System.out.println("save2 -> " + entity);
        return APIResponse.success();
    }

    @ApiOperation(value = "list-template", notes = "list-template")
    @PostMapping(value = "/listTemplate")
    public APIResponse<List<Apple>> listTemplate() {
        return APIResponse.success(appleTemplateService.list());
    }

    @ApiOperation(value = "page", notes = "page")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(paramType = "query", name = "current", value = "当前页", required = true, dataType = "Integer"),
            @ApiImplicitParam(paramType = "query", name = "size", value = "页大小", required = true, dataType = "Integer")
    })
    @PostMapping(value = "/page")
    public APIResponse<Object> page(int current, int size) {
        return APIResponse.success(appleService.page(new Page<>(current, size)));
    }
}
