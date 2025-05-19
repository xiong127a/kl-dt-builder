package com.zb.kl.busi.builder.controller;

import com.zb.kl.busi.builder.service.impl.BuilderAspectServiceImpl;
import com.zb.kl.common.APIResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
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
@Tag(name = "构建-数字模型",description = "构建-数字模型")
@RestController
@RequestMapping("/aspect")
public class BuilderAspectController {

    @Resource
    private BuilderAspectServiceImpl aspectService;

    @Operation(
            summary = "发布",
            description = "发布（数字模型）",
            parameters = {
                    @Parameter(name = "text", description = "模型定义", required = true, in = ParameterIn.QUERY)
            }
    )
    @PostMapping(value = "/release")
    public APIResponse<Object> release(@RequestBody String text) {
        return aspectService.release(text);
    }

    @Operation(
            summary = "更新",
            description = "更新（数字模型）",
            parameters = {
                    @Parameter(name = "text", description = "模型定义", required = true, in = ParameterIn.QUERY)
            }
    )
    @PostMapping(value = "/upgrade")
    public APIResponse<Object> upgrade(@RequestBody String text) {
        log.info("BuilderAspectController.upgrade:更新（数字模型）请求参数:text:{}",  text);
        return aspectService.upgrade(text);
    }

    @Operation(
            summary = "删除",
            description = "删除（数字模型）",
            parameters = {
                    @Parameter(name = "id", description = "模型定义id", required = true, in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/delete")
    public APIResponse<Object> delete(String id) {
        log.info("BuilderAspectController.delete:删除（数字模型）请求参数:id:{}",  id);
        return aspectService.delete(id);
    }

    @Operation(
            summary = "删除（ByCode）",
            description = "根据code删除（数字模型）",
            parameters = {
                    @Parameter(name = "code", description = "模型定义code", required = true, in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/deleteByCode")
    public APIResponse<Object> deleteByCode(String code) {
        log.info("BuilderAspectController.deleteByCode:根据code删除（数字模型）请求参数:code:{}",  code);
        return aspectService.deleteByCode(code);
    }

    @Operation(
            summary = "模型查询（内置）",
            description = "根据id查询内置孪生体",
            parameters = {
                    @Parameter(name = "id", description = "模型id", required = true, in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/getBuiltinModelById")
    public APIResponse<Object> getBuiltinModelById(@RequestParam("id") String id) {
        return APIResponse.success(aspectService.getBuiltinModelById(id));
    }

    @Operation(summary = "数字模型列表（自定义）", description = "数字模型列表（自定义）")
    @GetMapping(value = "/listModels")
    public APIResponse<Object> listModels() {
        return APIResponse.success(aspectService.listModels());
    }

    @Operation(
            summary = "模型查询（自定义）",
            description = "根据id查询数字模型定义（自定义）",
            parameters = {
                    @Parameter(name = "id", description = "模型id", required = true, in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/getModelById")
    public APIResponse<Object> getModelById(@RequestParam("id") String id) {
        return APIResponse.success(aspectService.getModelById(id));
    }

    @Operation(
            summary = "模型查询（ByCode、自定义）",
            description = "根据code查询数字模型定义（ByCode、自定义）",
            parameters = {
                    @Parameter(name = "code", description = "模型code", required = true, in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/getModelByCode")
    public APIResponse<Object> getModelByCode(@RequestParam("code") String code) {
        return APIResponse.success(aspectService.getModelByCode(code));
    }

    @Operation(
            summary = "模型查询（多，含内置、自定义）",
            description = "根据id集合查询数字模型定义集合（含内置、自定义）",
            parameters = {
                    @Parameter(name = "ids", description = "模型id集合", required = true, in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/listModelsByIds")
    public APIResponse<Object> listModelsByIds(@RequestParam("ids") List<String> ids) {
        return APIResponse.success(aspectService.listModelsByIds(ids));
    }

    @Operation(
            summary = "模型查询（ByCode、多、含内置、自定义）",
            description = "根据code集合查询数字模型定义集合（含内置、自定义）",
            parameters = {
                    @Parameter(name = "codes", description = "模型code集合", required = true, in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/listModelsByCodes")
    public APIResponse<Object> listModelsByCodes(@RequestParam("codes") List<String> codes) {
        return APIResponse.success(aspectService.listModelsByCodes(codes));
    }

    @Operation(
            summary = "模型查询（含内置、自定义）",
            description = "根据id查询构建后的数字模型完整定义（含内置、自定义）",
            parameters = {
                    @Parameter(name = "id", description = "模型id", required = true, in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/getAndBuildModelById")
    public APIResponse<Object> getAndBuildModelById(@RequestParam("id") String id) {
        return APIResponse.success(aspectService.getAndBuildModelById(id));
    }

    @Operation(
            summary = "模型查询（ByCode、含内置、自定义）",
            description = "根据code查询构建后的数字模型完整定义（含内置、自定义）",
            parameters = {
                    @Parameter(name = "code", description = "模型code", required = true, in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/getAndBuildModelByCode")
    public APIResponse<Object> getAndBuildModelByCode(@RequestParam("code") String code) {
        return APIResponse.success(aspectService.getAndBuildModelByCode(code));
    }

    @Operation(summary = "内置数字模型列表", description = "内置数字模型列表")
    @GetMapping(value = "/listBuiltinModels")
    public APIResponse<Object> listBuiltinModels() {
        return APIResponse.success(aspectService.listBuiltinModels());
    }

    @Operation(summary = "数字模型列表（含内置、自定义）", description = "数字模型列表（含内置、自定义）")
    @GetMapping(value = "/listModelsAll")
    public APIResponse<Object> listModelsAll() {
        return APIResponse.success(aspectService.listModelsAll());
    }
}
