package com.zb.kl.busi.builder.controller;


import com.zb.kl.busi.builder.service.IBuilderTwinningVersionService;
import com.zb.kl.common.APIResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * <p>
 * builder_twinning_version控制器
 * </p>
 *
 * @author qianyue
 * @since 2024-02-22 14:51:34
 */
@Slf4j
@Api(value = "构建-孪生体模型版本",tags = "构建-孪生体模型版本")
@RestController
@RequestMapping("/builderTwinningVersion")
public class BuilderTwinningVersionController {

    @Resource
    private IBuilderTwinningVersionService twinningVersionService;

    @ApiOperation(value = "孪生体模型版本", notes = "根据孪生体模型id查询该孪生体模型的版本集合")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(paramType = "query", name = "tid", value = "孪生体模型id", required = true, dataType = "String")
    })
    @GetMapping(value = "/listByTid")
    public APIResponse<Object> listByTid(@RequestParam("tid") String tid) {
        return APIResponse.success(twinningVersionService.listByTid(tid));
    }

}
