package com.zb.kl.busi.builder.controller;

import com.zb.kl.busi.builder.entity.MagicAgentUserTools;
import com.zb.kl.busi.builder.service.IMagicAgentUserToolsService;
import com.zb.kl.common.APIResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;
import java.util.UUID;

/**
 * MagicAgentUserTools 控制器
 */
@Slf4j
@Api(value = "MagicAgentUserTools", tags = "MagicAgentUserTools")
@RestController
@RequestMapping("/magicAgentUserTools")
public class MagicAgentUserToolsController {

    @Resource
    private IMagicAgentUserToolsService magicAgentUserToolsService;

    @ApiOperation(value = "保存用户制作的工具集", notes = "保存用户制作的工具集")
    @PostMapping(value = "/saveMagicAgentUserTools")
    public APIResponse<String> saveMagicAgentUserTools(@RequestBody MagicAgentUserTools vo) {
        log.info("MagicAgentUserToolsController.saveMagicAgentUserTools:保存MagicAgentUserTools的请求参数为:userId={},toolId={},toolName={},toolDesc={},toolState={},toolCategory={}",
                vo.getUserId(), vo.getToolId(), vo.getToolName(), vo.getToolDesc(), vo.getToolState(), vo.getToolCategory());
        vo.setId(UUID.randomUUID().toString());
        vo.setCreateTime(java.time.LocalDateTime.now());
        magicAgentUserToolsService.saveMagicAgentUserTools(vo);
        return APIResponse.success("保存成功");
    }

    @ApiOperation(value = "通过多个ID查询工具集列表", notes = "通过多个ID查询工具集列表")
    @PostMapping(value = "/getMagicAgentUserToolsByIds")
    public APIResponse<List<MagicAgentUserTools>> getMagicAgentUserToolsByIds(@RequestBody List<String> ids) {
        log.info("MagicAgentUserToolsController.getMagicAgentUserToolsByIds: 查询MagicAgentUserTools的请求参数为: ids={}", ids);
        List<MagicAgentUserTools> magicAgentUserToolsList = magicAgentUserToolsService.getMagicAgentUserToolsByIds(ids);
        return APIResponse.success(magicAgentUserToolsList);
    }

    @ApiOperation(value = "通过ID删除工具", notes = "通过ID删除工具")
    @PostMapping(value = "/deleteMagicAgentUserToolsById")
    public APIResponse<String> deleteMagicAgentUserToolsById(@RequestParam String id) {
        log.info("MagicAgentUserToolsController.deleteMagicAgentUserToolsById: 删除MagicAgentUserTools的请求参数为: id={}", id);
        magicAgentUserToolsService.deleteMagicAgentUserToolsById(id);
        return APIResponse.success("删除成功");
    }

    @ApiOperation(value = "更新工具状态", notes = "更新工具状态")
    @PostMapping(value = "/updateToolState")
    public APIResponse<String> updateToolState(@RequestParam String id, @RequestParam String toolState) {
        log.info("MagicAgentUserToolsController.updateToolState: 更新MagicAgentUserTools的请求参数为: id={}, toolState={}", id, toolState);
        magicAgentUserToolsService.updateToolState(id, toolState);
        return APIResponse.success("更新成功");
    }

}