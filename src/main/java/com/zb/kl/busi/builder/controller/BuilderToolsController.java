package com.zb.kl.busi.builder.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zb.kl.busi.builder.service.IMagicAgentUserToolsService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
import com.zb.kl.kldtcommons.entity.MagicAgentUserTools;
import com.zb.kl.kldtmetadata.metadata.AiToolsDefinition;
import com.zb.kl.kldtskeleton.parser.managers.InternalAiToolsManager;
import com.zb.kl.util.PageUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.formula.functions.T;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * 工具
 *
 * @author qianyue
 * @since 2025-03-20
 */
@Slf4j
@Api(value = "构建-工具",tags = "构建-工具")
@RestController
@RequestMapping("/tools")
public class BuilderToolsController {

    @Resource
    private InternalAiToolsManager manager;

    @Resource
    private IMagicAgentUserToolsService magicAgentUserToolsService;

    @ApiOperation(value = "列表（内置）", notes = "工具列表（内置）")
    @GetMapping(value = "/list")
    public APIResponse<Object> list() {
        return APIResponse.success(manager.values());
    }

    @ApiOperation(value = "详情（内置）", notes = "根据工具编码查询工具详情（内置）")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(paramType = "query", name = "code", value = "工具code", required = true, dataType = "String")
    })
    @GetMapping(value = "/detail")
    public APIResponse<Object> detail(@RequestParam("code") String code) {
        return APIResponse.success(manager.get(code));
    }

    @ApiOperation(value = "通过工具code集合和用户id查询工具集列表", notes = "通过工具code集合和用户id查询工具集列表")
    @PostMapping(value = "/findToolsPageByToolCodesAndUserId")
    public APIResponse<PageInfo<MagicAgentUserTools>> findToolsPageByToolCodesAndUserId(@RequestParam List<String> toolCodes, @RequestParam String userId,
                                                                                     @RequestParam Long pageNo, @RequestParam Long pageSize){
        try {
            return APIResponse.success(magicAgentUserToolsService.findToolsPageByToolCodesAndUserId(toolCodes, userId, pageNo, pageSize));
        } catch (Exception e) {
            log.error("MagicAgentUserToolsController.findToolsPageByToolCodesAndUserId error,e={}", e.getMessage());
            return APIResponse.failure(-1, String.format("MagicAgentUserToolsController.findToolsPageByToolCodesAndUserId error. Error reason is [%s]", e.getMessage()));
        }
    }

    @ApiOperation(value = "列表（分页、含内置、自定义）", notes = "列表（分页、含内置、自定义）")
    @GetMapping(value = "/fullPage")
    public APIResponse<Object> fullPage(@RequestParam List<String> toolCodes, @RequestParam String userId, @RequestParam Long current, @RequestParam Long size) {
        return APIResponse.success(magicAgentUserToolsService.fullPageTools(toolCodes, userId, current, size));
    }

    @ApiOperation(value = "列表（含内置、自定义）", notes = "列表（含内置、自定义）")
    @GetMapping(value = "/fullList")
    public APIResponse<Object> fullList(@RequestParam List<String> toolCodes, @RequestParam String userId) {
        return APIResponse.success(magicAgentUserToolsService.fullListTools(toolCodes, userId));
    }
}
