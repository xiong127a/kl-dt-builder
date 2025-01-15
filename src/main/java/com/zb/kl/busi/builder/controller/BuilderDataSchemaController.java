package com.zb.kl.busi.builder.controller;


import com.alibaba.fastjson.JSONObject;
import com.zb.kl.busi.builder.service.impl.BuilderDataSchemaServiceImpl;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.builder.entity.BuilderDataSchema;
import com.zb.kl.busi.builder.vo.BuilderDataSchemaVo;
import com.zb.kl.busi.builder.service.IBuilderDataSchemaService;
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
 * builder_data_schema控制器
 * </p>
 *
 * @author qianyue
 * @since 2024-09-24 18:00:33
 */
@Slf4j
@Api(value = "构建-数据模型（过期）",tags = "构建-数据模型（过期）")
@RestController
@RequestMapping("/dataSchema")
@Deprecated
public class BuilderDataSchemaController {

    @Resource
    private BuilderDataSchemaServiceImpl dataSchemaService;

    @ApiOperation(value = "发布", notes = "发布（DataSchema）")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(paramType = "query", name = "text", value = "模型定义", required = true, dataType = "String")
    })
    @PostMapping(value = "/release")
    public APIResponse<Object> release(@RequestBody String text) {
        log.info("BuilderDataSchemaController.release:发布（数据模型）请求参数:text:{}", text);
        return dataSchemaService.release(text);
    }

    @ApiOperation(value = "删除", notes = "删除（数字模型）")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(paramType = "query", name = "id", value = "模型定义id", required = true, dataType = "String")
    })
    @GetMapping(value = "/delete")
    public APIResponse<Object> delete(String id) {
        log.info("BuilderDataSchemaController.delete:删除（数字模型）请求参数:id:{}",  id);
        return dataSchemaService.delete(id);
    }

    @ApiOperation(value = "列表（自定义）", notes = "数据模型列表（自定义）")
    @GetMapping(value = "/listModels")
    public APIResponse<Object> listModels() {
        return APIResponse.success(dataSchemaService.listModels());
    }

    @ApiOperation(value = "详情（id、自定义）", notes = "根据id查询数据模型定义（自定义）")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(paramType = "query", name = "id", value = "模型id", required = true, dataType = "String")
    })
    @GetMapping(value = "/detail")
    public APIResponse<Object> detail(@RequestParam("id") String id) {
        return APIResponse.success(dataSchemaService.getModelById(id));
    }
}
