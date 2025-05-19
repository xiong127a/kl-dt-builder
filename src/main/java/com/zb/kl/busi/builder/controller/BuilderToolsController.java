package com.zb.kl.busi.builder.controller;

import com.zb.kl.busi.builder.service.IMagicAgentUserToolsService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
import com.zb.kl.kldtcommons.entity.MagicAgentUserTools;
import com.zb.kl.kldtskeleton.parser.managers.InternalAiToolsManager;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * 工具
 *
 * @author qianyue
 * @since 2025-03-20
 */
@Slf4j
@Tag(name = "构建-工具",description = "构建-工具")
@RestController
@RequestMapping("/tools")
public class BuilderToolsController {

    @Resource
    private InternalAiToolsManager manager;

    @Resource(name = "magicAgentUserToolsService")
    private IMagicAgentUserToolsService magicAgentUserToolsService;

    @Operation(summary = "列表（内置）", description = "工具列表（内置）")
    @GetMapping(value = "/list")
    public APIResponse<Object> list() {
        return APIResponse.success(manager.values());
    }

    @Operation(
            summary = "详情（内置）",
            description = "根据工具编码查询工具详情（内置）",
            parameters = {
                    @Parameter(name = "code", description = "工具code", required = true, in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/detail")
    public APIResponse<Object> detail(@RequestParam("code") String code) {
        return APIResponse.success(manager.get(code));
    }

    @Operation(summary = "通过工具code集合和用户id查询工具集列表", description = "通过工具code集合和用户id查询工具集列表")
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

    @Operation(summary = "列表（分页、含内置、自定义）", description = "列表（分页、含内置、自定义）")
    @GetMapping(value = "/fullPage")
    public APIResponse<Object> fullPage(@RequestParam List<String> toolCodes, @RequestParam String userId, @RequestParam Long current, @RequestParam Long size) {
        return APIResponse.success(magicAgentUserToolsService.fullPageTools(toolCodes, userId, current, size));
    }

    @Operation(summary = "列表（含内置、自定义）", description = "列表（含内置、自定义）")
    @GetMapping(value = "/fullList")
    public APIResponse<Object> fullList(@RequestParam List<String> toolCodes, @RequestParam String userId) {
        return APIResponse.success(magicAgentUserToolsService.fullListTools(toolCodes, userId));
    }
}
