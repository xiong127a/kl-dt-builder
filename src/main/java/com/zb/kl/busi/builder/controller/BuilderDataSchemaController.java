package com.zb.kl.busi.builder.controller;


import com.zb.kl.busi.builder.service.impl.BuilderDataSchemaServiceImpl;
import com.zb.kl.common.APIResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;

/**
 * <p>
 * builder_data_schema控制器
 * </p>
 *
 * @author qianyue
 * @since 2024-09-24 18:00:33
 */
@Slf4j
@Tag(name = "构建-数据模型（过期）",description = "构建-数据模型（过期）")
@RestController
@RequestMapping("/dataSchema")
@Deprecated
public class BuilderDataSchemaController {

    @Resource
    private BuilderDataSchemaServiceImpl dataSchemaService;

    @Operation(
            summary = "发布",
            description = "发布（DataSchema）",
            parameters = {
                    @Parameter(name = "text", description = "模型定义", required = true, in = ParameterIn.QUERY)
            }
    )
    @PostMapping(value = "/release")
    public APIResponse<Object> release(@RequestBody String text) {
        log.info("BuilderDataSchemaController.release:发布（数据模型）请求参数:text:{}", text);
        return dataSchemaService.release(text);
    }

    @Operation(
            summary = "删除",
            description = "删除（DataSchema）",
            parameters = {
                    @Parameter(name = "id", description = "模型定义id", required = true, in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/delete")
    public APIResponse<Object> delete(String id) {
        log.info("BuilderDataSchemaController.delete:删除（数字模型）请求参数:id:{}",  id);
        return dataSchemaService.delete(id);
    }

    @Operation(summary = "列表（自定义）", description = "数据模型列表（自定义）")
    @GetMapping(value = "/listModels")
    public APIResponse<Object> listModels() {
        return APIResponse.success(dataSchemaService.listModels());
    }

    @Operation(
            summary = "详情（id、自定义）",
            description = "根据id查询数据模型定义（自定义）",
            parameters = {
                    @Parameter(name = "id", description = "模型id", required = true, in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/detail")
    public APIResponse<Object> detail(@RequestParam("id") String id) {
        return APIResponse.success(dataSchemaService.getModelById(id));
    }
}
