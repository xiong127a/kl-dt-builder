package com.zb.kl.busi.builder.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zb.kl.busi.builder.entity.Apple;
import com.zb.kl.busi.builder.service.IAppleService;
import com.zb.kl.busi.builder.service.IAppleTemplateService;
import com.zb.kl.common.APIResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * .
 *
 * @author qianyue
 * @since 2024-07-30
 */
@Slf4j
@Tag(name = "苹果测试",description = "苹果测试")
@RestController
@RequestMapping("/apple")
public class AppleController {

    @Resource
    private IAppleService appleService;
    @Resource
    private IAppleTemplateService appleTemplateService;

    @Operation(summary = "list", description = "list")
    @PostMapping(value = "/list")
    public APIResponse<List<Apple>> list() {
        return APIResponse.success(appleService.list());
    }

    @Operation(
            summary = "save",
            description = "save",
            parameters = {
                    @Parameter(name = "entity", description = "实体json", required = true, in = ParameterIn.QUERY)
            }
    )
    @PostMapping(value = "/save")
    public APIResponse<Object> save(@RequestBody Apple entity) {
        return APIResponse.success(appleService.saveOrUpdate(entity));
    }

    @Operation(
            summary = "save2",
            description = "save2",
            parameters = {
                    @Parameter(name = "entity", description = "实体json", required = true, in = ParameterIn.QUERY)
            }
    )
    @PostMapping(value = "/save2")
    public APIResponse<Object> save2(@RequestBody String entity) {
        System.out.println("save2 -> " + entity);
        return APIResponse.success();
    }

    @Operation(summary = "list-template", description = "list-template")
    @PostMapping(value = "/listTemplate")
    public APIResponse<List<Apple>> listTemplate() {
        return APIResponse.success(appleTemplateService.list());
    }

    @Operation(
            summary = "page",
            description = "分页查询接口",
            parameters = {
                    @Parameter(name = "current", description = "当前页", required = true, example = "1", in = ParameterIn.QUERY),
                    @Parameter(name = "size", description = "页大小", required = true, example = "10", in = ParameterIn.QUERY)
            }
    )
    @PostMapping(value = "/page")
    public APIResponse<Object> page(int current, int size) {
        return APIResponse.success(appleService.page(new Page<>(current, size)));
    }
}
