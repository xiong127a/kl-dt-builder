package com.zb.kl.busi.builder.controller;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zb.kl.busi.builder.entity.BuilderTwinning;
import com.zb.kl.busi.builder.service.impl.BuilderTwinningServiceImpl;
import com.zb.kl.common.APIResponse;
import com.zb.kl.kldtmetadata.metadata.BaseModelDefinition;
import com.zb.kl.kldtmetadata.types.ModelType;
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
 * 构建-孪生体控制器
 * </p>
 *
 * @author qianyue
 * @since 2024-01-24 11:20:36
 */
@Slf4j
@Tag(name = "构建-孪生体模型",description = "构建-孪生体模型")
@RestController
@RequestMapping("/twinning")
public class BuilderTwinningController {

    @Resource
    private BuilderTwinningServiceImpl twinningService;

    @Operation(
            summary = "发布",
            description = "发布（孪生体模型）",
            parameters = {
                    @Parameter(name = "text", description = "模型定义", required = true, in = ParameterIn.QUERY)
            }
    )
    @PostMapping(value = "/release")
    public APIResponse<Object> release(@RequestBody String text) {
        log.info("BuilderTwinningController.release:发布（孪生体模型）请求参数:text:{}",  text);
        return twinningService.release(text);
    }

    @Operation(
            summary = "更新",
            description = "更新（孪生体模型）",
            parameters = {
                    @Parameter(name = "text", description = "模型定义", required = true, in = ParameterIn.QUERY)
            }
    )
    @PostMapping(value = "/upgrade")
    public APIResponse<Object> upgrade(@RequestBody String text) {
        log.info("BuilderTwinningController.upgrade:更新（孪生体模型）请求参数:text:{}",  text);
        return twinningService.upgrade(text);
    }

    @Operation(
            summary = "删除",
            description = "删除（孪生体模型）",
            parameters = {
                    @Parameter(name = "id", description = "模型定义id", required = true, in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/delete")
    public APIResponse<Object> delete(String id) {
        log.info("BuilderTwinningController.delete:删除（孪生体模型）请求参数:id:{}",  id);
        return twinningService.delete(id);
    }

    @Operation(
            summary = "删除（ByCode）",
            description = "根据code删除（孪生体模型）",
            parameters = {
                    @Parameter(name = "code", description = "模型定义code", required = true, in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/deleteByCode")
    public APIResponse<Object> deleteByCode(String code) {
        log.info("BuilderTwinningController.deleteByCode:根据code删除（孪生体模型）请求参数:code:{}",  code);
        return twinningService.deleteByCode(code);
    }

    @Operation(
            summary = "撤销发布",
            description = "撤销发布（孪生体模型）",
            parameters = {
                    @Parameter(name = "id", description = "模型id", required = true, in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/unrelease")
    public APIResponse<Object> unrelease(String id) {
        log.info("BuilderTwinningController.unrelease:撤销发布（孪生体模型）请求参数:id:{}",  id);
        return twinningService.unrelease(id);
    }

    @Operation(
            summary = "发布测试",
            description = "发布测试（孪生体模型）",
            parameters = {
                    @Parameter(name = "text", description = "模型定义和参数", required = true, in = ParameterIn.QUERY)
            }
    )
    @PostMapping(value = "/releaseTest")
    public APIResponse<Object> releaseTest(@RequestBody String text) {
        return twinningService.releaseTest(text);
    }

    @Operation(summary = "孪生体模型列表（内置）", description = "内置孪生体列表")
    @GetMapping(value = "/listBuiltinModels")
    public APIResponse<Object> listBuiltinModels() {
        return APIResponse.success(twinningService.listBuiltinModels());
    }

    @Operation(
            summary = "模型查询（内置孪生体）",
            description = "根据id查询内置孪生体模型",
            parameters = {
                    @Parameter(name = "id", description = "模型id", required = true, in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/getBuiltinModelById")
    public APIResponse<Object> getBuiltinModelById(@RequestParam("id") String id) {
        return APIResponse.success(twinningService.getBuiltinModelById(id));
    }

    @Operation(summary = "孪生体模型列表（自定义）", description = "孪生体模型列表（自定义）")
    @GetMapping(value = "/listModels")
    public APIResponse<Object> listModels() {
        return APIResponse.success(twinningService.listModels());
    }

    @Operation(
            summary = "孪生体模型列表（能力中心、自定义）",
            description = "根据能力中心查询孪生体模型列表（自定义）",
            parameters = {
                    @Parameter(name = "centre", description = "能力中心id", required = true, in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/listModelByCentre")
    public APIResponse<Object> listModelByCentre(@RequestParam("centre") String centre) {
        return APIResponse.success(twinningService.listModelByCentre(centre));
    }

    @Operation(
            summary = "模型查询（自定义）",
            description = "根据id查询孪生体模型定义（自定义）",
            parameters = {
                    @Parameter(name = "id", description = "模型id", required = true, in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/getModelById")
    public APIResponse<Object> getModelById(@RequestParam("id") String id) {
        return APIResponse.success(twinningService.getModelById(id));
    }

    @Operation(
            summary = "模型查询（含内置、自定义）",
            description = "根据id查询构建后的孪生体模型完整定义（含内置、自定义）",
            parameters = {
                    @Parameter(name = "id", description = "模型id", required = true, in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/getAndBuildModelById")
    public APIResponse<Object> getAndBuildModelById(@RequestParam("id") String id) {
        log.info("BuilderTwinningController.getAndBuildModelById:模型查询（含内置、自定义）请求参数:id:{}", id);
        BaseModelDefinition definition = twinningService.getAndBuildModelById(id);
        log.info("BuilderTwinningController.getAndBuildModelById:模型查询（含内置、自定义）请求结果:definition:{}", JSON.toJSONString(definition));
        return APIResponse.success(definition);
    }

    @Operation(
            summary = "模型查询（ByCode、含内置、自定义）",
            description = "根据code查询构建后的孪生体模型完整定义（含内置、自定义）",
            parameters = {
                    @Parameter(name = "code", description = "模型编码Code", required = true, in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/getAndBuildModelByCode")
    public APIResponse<Object> getAndBuildModelByCode(@RequestParam("code") String code) {
        log.info("BuilderTwinningController.getAndBuildModelByCode:模型查询（ByCode、含内置、自定义）请求参数:code:{}", code);
        BaseModelDefinition definition = twinningService.getAndBuildModelByCode(code);
        log.info("BuilderTwinningController.getAndBuildModelByCode:模型查询（ByCode、含内置、自定义）请求结果:definition:{}", JSON.toJSONString(definition));
        return APIResponse.success(definition);
    }

    @Operation(
            summary = "模型查询（多，含内置、自定义）",
            description = "根据id集合查询孪生体模型定义集合（多，含内置、自定义）",
            parameters = {
                    @Parameter(name = "ids", description = "模型id集合", required = true, in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/listModelsByIds")
    public APIResponse<Object> listModelsByIds(@RequestParam("ids") List<String> ids) {
        log.info("BuilderTwinningController.listModelsByIds:模型查询（多，含内置、自定义）请求参数:ids:{}", ids);
        List<BaseModelDefinition> baseModelDefinitions = twinningService.listModelsByIds(ids);
        log.info("BuilderTwinningController.listModelsByIds:模型查询（多，含内置、自定义）请求结果:baseModelDefinitions:{}", JSON.toJSONString(baseModelDefinitions));
        return APIResponse.success(baseModelDefinitions);
    }

    @Operation(
            summary = "模型查询（ByCode、多、含内置、自定义）",
            description = "根据code集合查询孪生体模型定义集合（多，含内置、自定义）",
            parameters = {
                    @Parameter(name = "codes", description = "模型code集合", required = true, in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/listModelsByCodes")
    public APIResponse<Object> listModelsByCodes(@RequestParam("codes") List<String> codes) {
        log.info("BuilderTwinningController.listModelsByCodes:模型查询（ByCode、多、含内置、自定义）请求参数:codes:{}", codes);
        List<BaseModelDefinition> baseModelDefinitions = twinningService.listModelsByCodes(codes);
        log.info("BuilderTwinningController.listModelsByCodes:模型查询（ByCode、多、含内置、自定义）请求结果:baseModelDefinitions:{}", JSON.toJSONString(baseModelDefinitions));
        return APIResponse.success(baseModelDefinitions);
    }

    @Operation(
            summary = "孪生体树（含内置）",
            description = "根据父模型id查询该父模型下孪生体模型树JSON",
            parameters = {
                    @Parameter(name = "pid", description = "父模型id", required = false, in = ParameterIn.QUERY),
                    @Parameter(name = "center", description = "能力中心id", required = true, in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/twinningTree")
    public APIResponse<Object> twinningTree(String pid, String center) {
        return APIResponse.success(twinningService.twinningTree(StrUtil.isNotEmpty(pid) ? pid : ModelType.DigitalTwin.name(), center));
    }

    @Operation(
            summary = "孪生体树（By条件、内、自、子）",
            description = "动态根据条件查询该父模型下孪生体模型树JSON，可内置、自定义、是否含子节点",
            parameters = {
                    @Parameter(name = "pid", description = "父模型id", required = false, in = ParameterIn.QUERY),
                    @Parameter(name = "originType", description = "来源类型", required = false, in = ParameterIn.QUERY),
                    @Parameter(name = "isChild", description = "是否包含子节点", required = false, in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/twinningTreeBy")
    public APIResponse<Object> twinningTreeBy(@RequestParam(defaultValue = "") String pid, @RequestParam(defaultValue = "0")Integer originType, @RequestParam(defaultValue = "false")Boolean isChild) {
//        return APIResponse.success(twinningService.twinningTree(StrUtil.isNotEmpty(pid) ? pid : ModelType.DigitalTwin.name(), originType, isChild));
        return APIResponse.success(twinningService.twinningTree(pid, originType, isChild));
    }

    @Operation(summary = "构建列表（Builder数据）", description = "查询Builder模块所有孪生体数据（非定义数据）")
    @GetMapping(value = "/list")
    public APIResponse<List<BuilderTwinning>> list() {
        return APIResponse.success(twinningService.list());
    }

    @Operation(
            summary = "构建列表（分页、Builder数据）",
            description = "分页查询Builder模块孪生体数据（非定义数据）",
            parameters = {
                    @Parameter(name = "current", description = "当前页", required = false, example = "1", in = ParameterIn.QUERY),
                    @Parameter(name = "size", description = "页大小", required = false, example = "20", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/page")
    public APIResponse<IPage<BuilderTwinning>> page(@RequestParam(defaultValue = "1") int current,
                                                    @RequestParam(defaultValue = "20") int size) {
        return APIResponse.success(twinningService.page(new Page<>(current, size)));
    }
}
