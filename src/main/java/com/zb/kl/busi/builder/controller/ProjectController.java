package com.zb.kl.busi.builder.controller;

import com.alibaba.fastjson.JSONObject;
import com.zb.kl.busi.builder.service.IProjectService;
import com.zb.kl.busi.builder.vo.ProjectVo;
import com.zb.kl.busi.builder.vo.QueryProjectVo;
import com.zb.kl.busi.builder.vo.SaveProjectVo;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.apache.bcel.classfile.Code;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.Set;

/**
 * @author: gxc
 * @date: 2024/1/31 11:05
 * @description: 项目相关执行器 controller
 */
@Slf4j
@Api(tags = "项目相关执行器")
@RestController
@RequiredArgsConstructor
@RequestMapping("/project")
public class ProjectController {

    @Autowired
    public IProjectService projectService;

    @ApiOperation(value = "保存项目",notes = "保存项目")
    @PostMapping(value = "/saveProject")
    public APIResponse<String> saveProject(@ModelAttribute SaveProjectVo vo){
        log.info("ProjectController.saveProject:保存项目的请求参数为:code={},projectName={},description={},userName={},fileName={}",
                vo.getCode(), vo.getProjectName(), vo.getDescription(), vo.getUserName(), vo.getFileName());
        projectService.saveProject(vo);
        return APIResponse.success("保存成功");
    }

    @ApiOperation(value = "更新项目",notes = "更新项目")
    @PostMapping(value = "/updateProject")
    public APIResponse<Object> updateProject(@ModelAttribute SaveProjectVo vo){
        log.info("ProjectController.saveProject:保存项目的请求参数为:code={},projectName={},description={},userName={},fileName={}",
                vo.getCode(), vo.getProjectName(), vo.getDescription(), vo.getUserName(), vo.getFileName());
        APIResponse<Object> response = projectService.updateProject(vo);
        log.info("ProjectController.updateProject:更新项目的请求结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "查询项目列表",notes = "查询项目列表")
    @GetMapping(value = "/findProjectPage")
    public APIResponse<PageInfo<ProjectVo>> findProjectPage(QueryProjectVo projectVo){
        log.info("ProjectController.findProjectPage:查询项目列表的请求参数为:{}", JSONObject.toJSONString(projectVo));
        APIResponse<PageInfo<ProjectVo>> response = APIResponse.success(projectService.findProjectPage(projectVo));
        log.info("ProjectController.findProjectPage:查询项目列表的请求结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "删除项目",notes = "删除项目")
    @GetMapping(value = "/deleteProject")
    public APIResponse<Void> deleteProject(String id){
        log.info("ProjectController.deleteProject:删除项目的请求参数id:{}", id);
        projectService.deleteProject(id);
        return APIResponse.success();
    }

    @ApiOperation(value = "根据能力中心 ids 获取能力中心简介列表")
    @PostMapping("/listAbilityCenterByIds")
    public APIResponse<Object> listAbilityCenterByIds(@RequestBody Set<Long> ids) {
        log.info("enter ProjectController.listAbilityCenterByIds()");

        return APIResponse.success(this.projectService.listAbilityCenterByIds(ids));
    }

    @ApiOperation(value = "计算概览")
    @PostMapping("/instanceStatistics")
    public APIResponse<Object> instanceStatistics(@RequestParam("abilityCenterCodes") Long[] abilityCenterCodes,
                                                      @RequestParam("start") String start,
                                                      @RequestParam("end") String end) {
        log.info("enter ProjectController.instanceStatistics()");

        return APIResponse.success(this.projectService.instanceStatistics(abilityCenterCodes, start, end));
    }
}
