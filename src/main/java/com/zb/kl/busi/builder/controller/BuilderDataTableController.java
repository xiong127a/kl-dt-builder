package com.zb.kl.busi.builder.controller;


import com.alibaba.fastjson.JSON;
import com.zb.kl.busi.builder.service.impl.BuilderDataTableServiceImpl;
import com.zb.kl.common.APIResponse;
import com.zb.kl.kldtmetadata.metadata.BaseModelDefinition;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;

/**
 * <p>
 * builder_data_table控制器
 * </p>
 *
 * @author qianyue
 * @since 2024-12-26 16:43:18
 */
@Slf4j
@Tag(name = "构建-数据表模型（过期）",description = "构建-数据表模型（过期）")
@RestController
@RequestMapping("/dataTable")
@Deprecated
public class BuilderDataTableController {

    @Resource
    private BuilderDataTableServiceImpl dataTableService;

    @Operation(
            summary = "发布",
            description = "发布（DataTable）",
            parameters = {
                    @Parameter(name = "text", description = "模型定义", required = true, in = ParameterIn.QUERY)
            }
    )
    @PostMapping(value = "/release")
    public APIResponse<Object> release(@RequestBody String text) {
        log.info("BuilderDataTableController.release:发布（数据表模型）请求参数:text:{}", text);
        return dataTableService.release(text);
    }

    @Operation(
            summary = "删除",
            description = "删除（DataTable）",
            parameters = {
                    @Parameter(name = "id", description = "模型定义id", required = true, in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/delete")
    public APIResponse<Object> delete(String id) {
        log.info("BuilderDataTableController.delete:删除（数据表模型）请求参数:id:{}",  id);
        return dataTableService.delete(id);
    }

    @Operation(summary = "列表（自定义）", description = "数据表模型列表（自定义）")
    @GetMapping(value = "/listModels")
    public APIResponse<Object> listModels() {
        return APIResponse.success(dataTableService.listModels());
    }

    @Operation(
            summary = "详情（id、自定义）",
            description = "根据id查询数据表模型定义（自定义）",
            parameters = {
                    @Parameter(name = "id", description = "模型id", required = true, in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/detail")
    public APIResponse<Object> detail(@RequestParam("id") String id) {
        return APIResponse.success(dataTableService.getModelById(id));
    }



    @Operation(
            summary = "详情（ByCode、自定义）",
            description = "根据code查询构建后的孪生体模型完整定义（自定义）",
            parameters = {
                    @Parameter(name = "code", description = "模型编码Code", required = true, in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/detailByCode")
    public APIResponse<Object> detailByCode(@RequestParam("code") String code) {
        log.info("BuilderDataTableController.detailByCode:详情（ByCode、自定义）请求参数:code:{}", code);
        BaseModelDefinition definition = dataTableService.getModelByCode(code);
        log.info("BuilderDataTableController.detailByCode:详情（ByCode、自定义）请求结果:definition:{}", JSON.toJSONString(definition));
        return APIResponse.success(definition);
    }
   

}
