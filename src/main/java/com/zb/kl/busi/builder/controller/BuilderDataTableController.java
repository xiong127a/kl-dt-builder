package com.zb.kl.busi.builder.controller;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.zb.kl.busi.builder.service.impl.BuilderDataSchemaServiceImpl;
import com.zb.kl.busi.builder.service.impl.BuilderDataTableServiceImpl;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.builder.entity.BuilderDataTable;
import com.zb.kl.busi.builder.vo.BuilderDataTableVo;
import com.zb.kl.busi.builder.service.IBuilderDataTableService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.kldtmetadata.metadata.BaseModelDefinition;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.util.List;

/**
 * <p>
 * builder_data_table控制器
 * </p>
 *
 * @author qianyue
 * @since 2024-12-26 16:43:18
 */
@Slf4j
@Api(value = "构建-数据表模型（过期）",tags = "构建-数据表模型（过期）")
@RestController
@RequestMapping("/dataTable")
@Deprecated
public class BuilderDataTableController {

    @Resource
    private BuilderDataTableServiceImpl dataTableService;

    @ApiOperation(value = "发布", notes = "发布（DataTable）")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(paramType = "query", name = "text", value = "模型定义", required = true, dataType = "String")
    })
    @PostMapping(value = "/release")
    public APIResponse<Object> release(@RequestBody String text) {
        log.info("BuilderDataTableController.release:发布（数据模型）请求参数:text:{}", text);
        return dataTableService.release(text);
    }

    @ApiOperation(value = "删除", notes = "删除（数字模型）")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(paramType = "query", name = "id", value = "模型定义id", required = true, dataType = "String")
    })
    @GetMapping(value = "/delete")
    public APIResponse<Object> delete(String id) {
        log.info("BuilderDataTableController.delete:删除（数字模型）请求参数:id:{}",  id);
        return dataTableService.delete(id);
    }

    @ApiOperation(value = "列表（自定义）", notes = "数据模型列表（自定义）")
    @GetMapping(value = "/listModels")
    public APIResponse<Object> listModels() {
        return APIResponse.success(dataTableService.listModels());
    }

    @ApiOperation(value = "详情（id、自定义）", notes = "根据id查询数据模型定义（自定义）")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(paramType = "query", name = "id", value = "模型id", required = true, dataType = "String")
    })
    @GetMapping(value = "/detail")
    public APIResponse<Object> detail(@RequestParam("id") String id) {
        return APIResponse.success(dataTableService.getModelById(id));
    }



    @ApiOperation(value = "详情（ByCode、自定义）", notes = "根据code查询构建后的孪生体模型完整定义（自定义）")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(paramType = "query", name = "code", value = "模型编码Code", required = true, dataType = "String")
    })
    @GetMapping(value = "/detailByCode")
    public APIResponse<Object> detailByCode(@RequestParam("code") String code) {
        log.info("BuilderDataTableController.detailByCode:详情（ByCode、自定义）请求参数:code:{}", code);
        BaseModelDefinition definition = dataTableService.getModelByCode(code);
        log.info("BuilderDataTableController.detailByCode:详情（ByCode、自定义）请求结果:definition:{}", JSON.toJSONString(definition));
        return APIResponse.success(definition);
    }
   

}
