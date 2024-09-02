package com.zb.kl.busi.builder.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.busi.builder.service.IProjectService;
import com.zb.kl.busi.builder.vo.ProjectVo;
import com.zb.kl.busi.builder.vo.QueryProjectVo;
import com.zb.kl.busi.builder.vo.SaveProjectVo;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.kldtcommons.utils.HttpClient;
import com.zb.util.ObjectValue.GetDataByObjectUtill;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.*;


/**
 * @author: gxc
 * @date: 2024/1/30 17:29
 * @description: 项目执行器 service impl
 */
@Slf4j
@Service
public class ProjectServiceImpl implements IProjectService {
    @Autowired
    private ObjectMapper objectMapper;


    @Value("${app.http.dolphin-query-project-url}")
    private String projectListUrl;

    @Value("${app.http.dolphin-save-project-url}")
    private String projectSaveUrl;
    @Value("${app.http.dolphin-update-project-url}")
    private String projectUpdateUrl;
    @Value("${app.http.dolphin-delete-project-url}")
    private String projectDeleteUrl;
    @Value("${app.dolphin.username}")
    private String dolphinUsername;

    @Value("${app.dolphin.token}")
    private String dolphinToken;

    @Value("${app.http.dolphin-ability-center-list-by-ids}")
    private String listAbilityCenterByIdsUrl;

    @Value("${app.http.dolphin-ability-center-instance-statistics}")
    private String instanceStatistics;

    /**
     * 调用外部接口
     *
     * @return Httpclient
     */
    private HttpClient httpclient() {
        Map<String, String> token = new HashMap<>();
        token.put("token", this.dolphinToken);
        return new HttpClient(token);
    }

    private Map<String, Object> getTokenHeader() {
        Map<String, Object> token = new HashMap<>();
        token.put("token", this.dolphinToken);
        return token;
    }

    @Override
    public PageInfo<ProjectVo> findProjectPage(QueryProjectVo queryProjectVo) {
        String projectList = projectPage(queryProjectVo);
        if (StringUtils.isEmpty(projectList)) {
            return new PageInfo<>(null, 0L, 0L, queryProjectVo.getPageNo(), queryProjectVo.getPageSize());
        }
        JSONObject json = JSONObject.parseObject(projectList);
        Long total = json.getLong("total");
        Long totalPage = json.getLong("totalPage");
        List<ProjectVo> totalList = objectMapper.convertValue(json.getJSONArray("totalList"), new TypeReference<List<ProjectVo>>() {
        });
        return new PageInfo<>(totalList, total, totalPage, queryProjectVo.getPageNo(), queryProjectVo.getPageSize());
    }

    private String projectPage(QueryProjectVo query) {

        log.info("ProjectServiceImpl.ProjectPage,分页查询项目列表接口请求参数:{}", JSONObject.toJSONString(query));
        String url = projectListUrl+ "?pageSize=" + query.getPageSize() + "&pageNo=" + query.getPageNo();
        if (StringUtils.isNotEmpty(query.getProjectName())) {
            url = url + "&searchVal=" + query.getProjectName();
        }
        if (StringUtils.isNotEmpty(query.getIds())) {
            url = url + "&ids=" + query.getIds();
        }
        if (StringUtils.isNotEmpty(query.getCodes())) {
            url = url + "&codes=" + query.getCodes();
        }
        String result = httpclient().get(url);
        log.info("projectPage.result:{}", result);
        if (StrUtil.isBlank(result)) {
            throw new GlobalException("分页查询项目列表失败!");
        }
        JSONObject responseJson = JSONObject.parseObject(result);

        String invokeResMsg = GetDataByObjectUtill.getStringToObject(responseJson, "msg");
        String invokeResCode = GetDataByObjectUtill.getStringToObject(responseJson, "code");
        if (ObjectUtil.isEmpty(responseJson) || !"0".equals(invokeResCode)) {
            log.error("调用接口失败!响应码为:{},错误原因为:{}", invokeResCode, invokeResMsg);
            throw new GlobalException("分页查询项目列表失败" + result);
        }
        return GetDataByObjectUtill.getStringToObject(responseJson, "data");
    }

    @Override
    public void saveProject(SaveProjectVo projectVo) {
        Map<String, Object> param = new HashMap<>();
        param.put("code", projectVo.getCode());
        param.put("description", projectVo.getDescription());
        param.put("projectName", projectVo.getProjectName());
        param.put("userName", projectVo.getUserName());
        param.put("fileName", projectVo.getFileName());
        MultipartFile multipartFile = projectVo.getFile();
        if(multipartFile != null){
            File file = HttpClient.multiToFile(multipartFile);
            param.put("file", file);
        }
        String result = httpclient().postForm(projectSaveUrl, param);
        log.info("saveProject.result:{}", result);
        if (StrUtil.isBlank(result)) {
            throw new GlobalException("调用保存项目接口失败!");
        }
        JSONObject responseJson = JSONObject.parseObject(result);

        String invokeResMsg = GetDataByObjectUtill.getStringToObject(responseJson, "msg");
        String invokeResCode = GetDataByObjectUtill.getStringToObject(responseJson, "code");
        if (ObjectUtil.isEmpty(responseJson) || !"0".equals(invokeResCode)) {
            log.error("调用保存项目接口失败!响应码为:{},错误原因为:{}", invokeResCode, invokeResMsg);
            throw new GlobalException(invokeResMsg);
        }
    }

    @Override
    public APIResponse<Object> updateProject(SaveProjectVo projectVo) {
        Map<String, Object> param = new HashMap<>();
        param.put("code", projectVo.getCode());
        param.put("description", projectVo.getDescription());
        param.put("projectName", projectVo.getProjectName());
        param.put("fileName", projectVo.getFileName());
        param.put("userName", dolphinUsername);
        MultipartFile multipartFile = projectVo.getFile();
        if(multipartFile != null){
            File file = HttpClient.multiToFile(multipartFile);
            param.put("file", file);
        }
        String result = httpclient().put(String.format(projectUpdateUrl, projectVo.getCode()), param, true);
        log.info("updateProject.result:{}", result);
        if (StrUtil.isBlank(result)) {
            throw new GlobalException("调用更新项目接口失败!");
        }
        return JSONObject.parseObject(result, APIResponse.class);
    }

    @Override
    public Object listAbilityCenterByIds(Set<Long> ids) {
        log.info("enter ProjectServiceImpl.listAbilityCenterByIds() ids = {}", ids);

        Map<String, Object> params = new HashMap<>();
        params.put("ids", ids);

        HttpClient httpclient = httpclient();

        String result = httpclient.postForm(this.listAbilityCenterByIdsUrl, params);
        if (!org.springframework.util.StringUtils.hasText(result)) {
            return null;
        }

        APIResponse<Object> response;
        try {
            response = this.objectMapper.readValue(result, new TypeReference<APIResponse<Object>>() {
            });
            if (ObjectUtil.isEmpty(response) || !response.getSuccess()) {
                throw new GlobalException("Failed to post dolphin-twinAbilityCenter-listAbilityCenterByIds!");
            }

            return response.getData();
        } catch (Exception e) {
            throw new GlobalException(e);
        }
    }

    @Override
    public void deleteProject(String id) {
        log.info("enter ProjectServiceImpl.deleteProject() id = {}", id);

        String result = httpclient().delete(String.format(projectDeleteUrl, id));
//        String result = httpclient().get(String.format(this.projectDeleteUrl, id), null);
        if (StringUtils.isEmpty(result)) {
            throw new GlobalException("删除项目失败!");
        }

        JSONObject responseJson = JSONObject.parseObject(result);

        String invokeResMsg = GetDataByObjectUtill.getStringToObject(responseJson, "msg");
        String invokeResCode = GetDataByObjectUtill.getStringToObject(responseJson, "code");
        if (ObjectUtil.isEmpty(responseJson) || !"0".equals(invokeResCode)) {
            log.error("删除项目失败!响应码为:{},错误原因为:{}", invokeResCode, invokeResMsg);
            throw new GlobalException(invokeResMsg);
        }
    }

    @Override
    public Object instanceStatistics(Long[] abilityCenterCodes, String start, String end) {
        log.info("enter ProjectServiceImpl.instanceStatistics() abilityCenterCodes = {} start = {} end = {}",
                abilityCenterCodes, start, end);

        Map<String, Object> params = new HashMap<>();
        params.put("abilityCenterCodes", abilityCenterCodes);
        params.put("start", start);
        params.put("end", end);

        HttpClient httpclient = httpclient();

        String result;
        String failureMsg = "Failed to post dolphin-twinAbilityCenter-instanceStatistics！";
        try {
            result = httpclient.postForm(this.instanceStatistics, params);
            if (!org.springframework.util.StringUtils.hasText(result)) {
                throw new GlobalException(failureMsg);
            }

            APIResponse<Object> response = this.objectMapper.readValue(result, new TypeReference<>() {});
            if (ObjectUtil.isEmpty(response) || !response.getSuccess()) {
                throw new GlobalException(failureMsg);
            }

            return response.getData();
        } catch (Exception e) {
            throw new GlobalException(failureMsg, e);
        }
    }
}
