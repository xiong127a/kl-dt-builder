package com.zb.kl.busi.builder.controller;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zb.kl.busi.builder.entity.BuilderTwinning;
import com.zb.kl.busi.builder.service.IBuilderTwinningService;
import com.zb.kl.busi.builder.service.impl.BuilderTwinningServiceImpl;
import com.zb.kl.common.APIResponse;
import com.zb.kl.kldtmetadata.metadata.BaseModelDefinition;
import com.zb.kl.kldtmetadata.types.ModelType;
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
 * 构建-孪生体控制器
 * </p>
 *
 * @author qianyue
 * @since 2024-01-24 11:20:36
 */
@Slf4j
@Api(value = "构建-孪生体模型",tags = "构建-孪生体模型")
@RestController
@RequestMapping("/twinning")
public class BuilderTwinningController {

    @Resource
    private BuilderTwinningServiceImpl twinningService;

    @ApiOperation(value = "发布", notes = "发布（孪生体模型）")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(paramType = "query", name = "text", value = "模型定义", required = true, dataType = "String")
    })
    @PostMapping(value = "/release")
    public APIResponse<Object> release(@RequestBody String text) {
        log.info("BuilderTwinningController.release:发布（孪生体模型）请求参数:text:{}",  text);
        return twinningService.release(text);
    }

    @ApiOperation(value = "更新", notes = "更新（孪生体模型）")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(paramType = "query", name = "text", value = "模型定义", required = true, dataType = "String")
    })
    @PostMapping(value = "/upgrade")
    public APIResponse<Object> upgrade(@RequestBody String text) {
        log.info("BuilderTwinningController.upgrade:更新（孪生体模型）请求参数:text:{}",  text);
        return twinningService.upgrade(text);
    }

    @ApiOperation(value = "删除", notes = "删除（孪生体模型）")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(paramType = "query", name = "id", value = "模型定义id", required = true, dataType = "String")
    })
    @GetMapping(value = "/delete")
    public APIResponse<Object> delete(String id) {
        log.info("BuilderTwinningController.delete:删除（孪生体模型）请求参数:id:{}",  id);
        return twinningService.delete(id);
    }

    @ApiOperation(value = "删除（ByCode）", notes = "根据code删除（孪生体模型）")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(paramType = "query", name = "code", value = "模型定义code", required = true, dataType = "String")
    })
    @GetMapping(value = "/deleteByCode")
    public APIResponse<Object> deleteByCode(String code) {
        log.info("BuilderTwinningController.deleteByCode:根据code删除（孪生体模型）请求参数:code:{}",  code);
        return twinningService.deleteByCode(code);
    }

    @ApiOperation(value = "撤销发布", notes = "撤销发布（孪生体模型）")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(paramType = "query", name = "id", value = "模型id", required = true, dataType = "String")
    })
    @GetMapping(value = "/unrelease")
    public APIResponse<Object> unrelease(String id) {
        log.info("BuilderTwinningController.unrelease:撤销发布（孪生体模型）请求参数:id:{}",  id);
        return twinningService.unrelease(id);
    }

    @ApiOperation(value = "发布测试", notes = "发布测试（孪生体模型）")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(paramType = "query", name = "text", value = "模型定义和参数", required = true, dataType = "String")
    })
    @PostMapping(value = "/releaseTest")
    public APIResponse<Object> releaseTest(@RequestBody String text) {
        return twinningService.releaseTest(text);
    }

    @ApiOperation(value = "孪生体模型列表（内置）", notes = "内置孪生体列表")
    @GetMapping(value = "/listBuiltinModels")
    public APIResponse<Object> listBuiltinModels() {
        return APIResponse.success(twinningService.listBuiltinModels());
    }

    @ApiOperation(value = "模型查询（内置孪生体）", notes = "根据id查询内置孪生体模型")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(paramType = "query", name = "id", value = "模型id", required = true, dataType = "String")
    })
    @GetMapping(value = "/getBuiltinModelById")
    public APIResponse<Object> getBuiltinModelById(@RequestParam("id") String id) {
        return APIResponse.success(twinningService.getBuiltinModelById(id));
    }

    @ApiOperation(value = "孪生体模型列表（自定义）", notes = "孪生体模型列表（自定义）")
    @GetMapping(value = "/listModels")
    public APIResponse<Object> listModels() {
        return APIResponse.success(twinningService.listModels());
    }

    @ApiOperation(value = "孪生体模型列表（能力中心、自定义）", notes = "根据能力中心查询孪生体模型列表（自定义）")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(paramType = "query", name = "centre", value = "能力中心id", required = true, dataType = "String")
    })
    @GetMapping(value = "/listModelByCentre")
    public APIResponse<Object> listModelByCentre(@RequestParam("centre") String centre) {
        return APIResponse.success(twinningService.listModelByCentre(centre));
    }

    @ApiOperation(value = "模型查询（自定义）", notes = "根据id查询孪生体模型定义（自定义）")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(paramType = "query", name = "id", value = "模型id", required = true, dataType = "String")
    })
    @GetMapping(value = "/getModelById")
    public APIResponse<Object> getModelById(@RequestParam("id") String id) {
        return APIResponse.success(twinningService.getModelById(id));
    }

    @ApiOperation(value = "模型查询（含内置、自定义）", notes = "根据id查询构建后的孪生体模型完整定义（含内置、自定义）")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(paramType = "query", name = "id", value = "模型id", required = true, dataType = "String")
    })
    @GetMapping(value = "/getAndBuildModelById")
    public APIResponse<Object> getAndBuildModelById(@RequestParam("id") String id) {
        log.info("BuilderTwinningController.getAndBuildModelById:模型查询（含内置、自定义）请求参数:id:{}", id);
        BaseModelDefinition definition = twinningService.getAndBuildModelById(id);
        log.info("BuilderTwinningController.getAndBuildModelById:模型查询（含内置、自定义）请求结果:definition:{}", JSON.toJSONString(definition));
        return APIResponse.success(definition);
    }

    @ApiOperation(value = "模型查询（ByCode、含内置、自定义）", notes = "根据code查询构建后的孪生体模型完整定义（含内置、自定义）")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(paramType = "query", name = "code", value = "模型编码Code", required = true, dataType = "String")
    })
    @GetMapping(value = "/getAndBuildModelByCode")
    public APIResponse<Object> getAndBuildModelByCode(@RequestParam("code") String code) {
        log.info("BuilderTwinningController.getAndBuildModelByCode:模型查询（ByCode、含内置、自定义）请求参数:code:{}", code);
        BaseModelDefinition definition = twinningService.getAndBuildModelByCode(code);
        log.info("BuilderTwinningController.getAndBuildModelByCode:模型查询（ByCode、含内置、自定义）请求结果:definition:{}", JSON.toJSONString(definition));
        return APIResponse.success(definition);
    }

    @ApiOperation(value = "模型查询（多，含内置、自定义）", notes = "根据id集合查询孪生体模型定义集合（多，含内置、自定义）")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(paramType = "query", name = "ids", value = "模型id集合", required = true, dataType = "String")
    })
    @GetMapping(value = "/listModelsByIds")
    public APIResponse<Object> listModelsByIds(@RequestParam("ids") List<String> ids) {
        log.info("BuilderTwinningController.listModelsByIds:模型查询（多，含内置、自定义）请求参数:ids:{}", ids);
        List<BaseModelDefinition> baseModelDefinitions = twinningService.listModelsByIds(ids);
        log.info("BuilderTwinningController.listModelsByIds:模型查询（多，含内置、自定义）请求结果:baseModelDefinitions:{}", JSON.toJSONString(baseModelDefinitions));
        return APIResponse.success(baseModelDefinitions);
    }

    @ApiOperation(value = "模型查询（ByCode、多、含内置、自定义）", notes = "根据code集合查询孪生体模型定义集合（多，含内置、自定义）")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(paramType = "query", name = "codes", value = "模型code集合", required = true, dataType = "String")
    })
    @GetMapping(value = "/listModelsByCodes")
    public APIResponse<Object> listModelsByCodes(@RequestParam("codes") List<String> codes) {
        log.info("BuilderTwinningController.listModelsByCodes:模型查询（ByCode、多、含内置、自定义）请求参数:codes:{}", codes);
        List<BaseModelDefinition> baseModelDefinitions = twinningService.listModelsByCodes(codes);
        log.info("BuilderTwinningController.listModelsByCodes:模型查询（ByCode、多、含内置、自定义）请求结果:baseModelDefinitions:{}", JSON.toJSONString(baseModelDefinitions));
        return APIResponse.success(baseModelDefinitions);
    }

    @ApiOperation(value = "孪生体树（含内置）", notes = "根据父模型id查询该父模型下孪生体模型树JSON")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(paramType = "query", name = "pid", value = "父模型id", required = false, dataType = "String"),
            @ApiImplicitParam(paramType = "query", name = "center", value = "能力中心id", required = true, dataType = "String")
    })
    @GetMapping(value = "/twinningTree")
    public APIResponse<Object> twinningTree(String pid, String center) {
        return APIResponse.success(twinningService.twinningTree(StrUtil.isNotEmpty(pid) ? pid : ModelType.DigitalTwin.name(), center));
    }

    @ApiOperation(value = "孪生体树（By条件、内、自、子）", notes = "动态根据条件查询该父模型下孪生体模型树JSON，可内置、自定义、是否含子节点")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(paramType = "query", name = "pid", value = "父模型id", required = false, dataType = "String"),
            @ApiImplicitParam(paramType = "query", name = "originType", value = "来源类型", required = false, dataType = "Integer"),
            @ApiImplicitParam(paramType = "query", name = "isChild", value = "是否包含子节点", required = false, dataType = "Boolean")
    })
    @GetMapping(value = "/twinningTreeBy")
    public APIResponse<Object> twinningTreeBy(@RequestParam(defaultValue = "") String pid, @RequestParam(defaultValue = "0")Integer originType, @RequestParam(defaultValue = "false")Boolean isChild) {
//        return APIResponse.success(twinningService.twinningTree(StrUtil.isNotEmpty(pid) ? pid : ModelType.DigitalTwin.name(), originType, isChild));
        return APIResponse.success(twinningService.twinningTree(pid, originType, isChild));
    }

    @ApiOperation(value = "构建列表（Builder数据）", notes = "查询Builder模块所有孪生体数据（非定义数据）")
    @GetMapping(value = "/list")
    public APIResponse<List<BuilderTwinning>> list() {
        return APIResponse.success(twinningService.list());
    }

    @ApiOperation(value = "构建列表（分页、Builder数据）", notes = "分页查询Builder模块孪生体数据（非定义数据）")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(paramType = "query", name = "current", value = "当前页", required = false, dataType = "Integer"),
            @ApiImplicitParam(paramType = "query", name = "size", value = "页大小", required = false, dataType = "Integer")
    })
    @GetMapping(value = "/page")
    public APIResponse<IPage<BuilderTwinning>> page(@RequestParam(defaultValue = "1") int current,
                                                    @RequestParam(defaultValue = "20") int size) {
        return APIResponse.success(twinningService.page(new Page<>(current, size)));
    }
}
