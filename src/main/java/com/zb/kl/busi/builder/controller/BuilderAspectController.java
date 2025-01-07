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
import java.util.List;

/**
 * <p>
 * 构建-数字模型控制器
 * </p>
 *
 * @author qianyue
 * @since 2024-01-26 16:57:49
 */
@Slf4j
@Api(value = "构建-数字模型",tags = "构建-数字模型")
@RestController
@RequestMapping("/aspect")
public class BuilderAspectController {

    @Resource
    private BuilderAspectServiceImpl aspectService;

    @ApiOperation(value = "发布", notes = "发布（数字模型）")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(paramType = "query", name = "text", value = "模型定义", required = true, dataType = "String")
    })
    @PostMapping(value = "/release")
    public APIResponse<Object> release(@RequestBody String text) {
        return aspectService.release(text);
    }

    @ApiOperation(value = "更新", notes = "更新（数字模型）")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(paramType = "query", name = "text", value = "模型定义", required = true, dataType = "String")
    })
    @PostMapping(value = "/upgrade")
    public APIResponse<Object> upgrade(@RequestBody String text) {
        log.info("BuilderAspectController.upgrade:更新（数字模型）请求参数:text:{}",  text);
        return aspectService.upgrade(text);
    }

    @ApiOperation(value = "删除", notes = "删除（数字模型）")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(paramType = "query", name = "id", value = "模型定义id", required = true, dataType = "String")
    })
    @GetMapping(value = "/delete")
    public APIResponse<Object> delete(String id) {
        log.info("BuilderAspectController.delete:删除（数字模型）请求参数:id:{}",  id);
        return aspectService.delete(id);
    }

    @ApiOperation(value = "删除（ByCode）", notes = "根据code删除（数字模型）")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(paramType = "query", name = "code", value = "模型定义code", required = true, dataType = "String")
    })
    @GetMapping(value = "/deleteByCode")
    public APIResponse<Object> deleteByCode(String code) {
        log.info("BuilderAspectController.deleteByCode:根据code删除（数字模型）请求参数:code:{}",  code);
        return aspectService.deleteByCode(code);
    }

    @ApiOperation(value = "模型查询（内置）", notes = "根据id查询内置孪生体")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(paramType = "query", name = "id", value = "模型id", required = true, dataType = "String")
    })
    @GetMapping(value = "/getBuiltinModelById")
    public APIResponse<Object> getBuiltinModelById(@RequestParam("id") String id) {
        return APIResponse.success(aspectService.getBuiltinModelById(id));
    }

    @ApiOperation(value = "数字模型列表（自定义）", notes = "数字模型列表（自定义）")
    @GetMapping(value = "/listModels")
    public APIResponse<Object> listModels() {
        return APIResponse.success(aspectService.listModels());
    }

    @ApiOperation(value = "模型查询（自定义）", notes = "根据id查询数字模型定义（自定义）")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(paramType = "query", name = "id", value = "模型id", required = true, dataType = "String")
    })
    @GetMapping(value = "/getModelById")
    public APIResponse<Object> getModelById(@RequestParam("id") String id) {
        return APIResponse.success(aspectService.getModelById(id));
    }

    @ApiOperation(value = "模型查询（ByCode、自定义）", notes = "根据code查询数字模型定义（ByCode、自定义）")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(paramType = "query", name = "code", value = "模型code", required = true, dataType = "String")
    })
    @GetMapping(value = "/getModelByCode")
    public APIResponse<Object> getModelByCode(@RequestParam("code") String code) {
        return APIResponse.success(aspectService.getModelByCode(code));
    }

    @ApiOperation(value = "模型查询（多，含内置、自定义）", notes = "根据id集合查询数字模型定义集合（含内置、自定义）")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(paramType = "query", name = "ids", value = "模型id集合", required = true, dataType = "String")
    })
    @GetMapping(value = "/listModelsByIds")
    public APIResponse<Object> listModelsByIds(@RequestParam("ids") List<String> ids) {
        return APIResponse.success(aspectService.listModelsByIds(ids));
    }

    @ApiOperation(value = "模型查询（ByCode、多、含内置、自定义）", notes = "根据code集合查询数字模型定义集合（含内置、自定义）")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(paramType = "query", name = "codes", value = "模型code集合", required = true, dataType = "String")
    })
    @GetMapping(value = "/listModelsByCodes")
    public APIResponse<Object> listModelsByCodes(@RequestParam("codes") List<String> codes) {
        return APIResponse.success(aspectService.listModelsByCodes(codes));
    }

    @ApiOperation(value = "模型查询（含内置、自定义）", notes = "根据id查询构建后的数字模型完整定义（含内置、自定义）")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(paramType = "query", name = "id", value = "模型id", required = true, dataType = "String")
    })
    @GetMapping(value = "/getAndBuildModelById")
    public APIResponse<Object> getAndBuildModelById(@RequestParam("id") String id) {
        return APIResponse.success(aspectService.getAndBuildModelById(id));
    }

    @ApiOperation(value = "模型查询（ByCode、含内置、自定义）", notes = "根据code查询构建后的数字模型完整定义（含内置、自定义）")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(paramType = "query", name = "code", value = "模型code", required = true, dataType = "String")
    })
    @GetMapping(value = "/getAndBuildModelByCode")
    public APIResponse<Object> getAndBuildModelByCode(@RequestParam("code") String code) {
        return APIResponse.success(aspectService.getAndBuildModelByCode(code));
    }

    @ApiOperation(value = "内置数字模型列表", notes = "内置数字模型列表")
    @GetMapping(value = "/listBuiltinModels")
    public APIResponse<Object> listBuiltinModels() {
        return APIResponse.success(aspectService.listBuiltinModels());
    }

    @ApiOperation(value = "数字模型列表（含内置、自定义）", notes = "数字模型列表（含内置、自定义）")
    @GetMapping(value = "/listModelsAll")
    public APIResponse<Object> listModelsAll() {
        return APIResponse.success(aspectService.listModelsAll());
    }
}
