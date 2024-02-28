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
import com.zb.util.ObjectValue.GetDataByObjectUtill;
import com.zb.util.http.Httpclient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;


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
    @Value("${app.http.dolphin-login-url}")
    private String loginUrl;
    @Value("${app.dolphin.username}")
    private String userName;
    @Value("${app.dolphin.password}")
    private String password;

    @Value("${app.dolphin.token}")
    private String dolphinToken;

    @Value("${app.http.dolphin-ability-center-list-by-ids}")
    private String listAbilityCenterByIdsUrl;

    /**
     * 调用外部接口
     *
     * @return Httpclient
     */
    private Httpclient httpclient() {
        Map<String, String> token = new HashMap<>();
        token.put("token", this.dolphinToken);
        return new Httpclient(token);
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
        String url = projectListUrl;
        if(StringUtils.isEmpty(query.getProjectName())){
            url = url +"?pageSize="+query.getPageSize()+"&pageNo="+query.getPageNo();
        }else{
            url = url +"?pageSize="+query.getPageSize()+"&pageNo="+query.getPageNo()+"&searchVal="+query.getProjectName();

        }
        String result = httpclient().get(url);
        log.info("projectPage.result:{}", result);
        if (StrUtil.isNotBlank(result)) {
            JSONObject responseJson = JSONObject.parseObject(result);

            String invokeResMsg = GetDataByObjectUtill.getStringToObject(responseJson, "msg");
            String invokeResCode = GetDataByObjectUtill.getStringToObject(responseJson, "code");
            if (ObjectUtil.isEmpty(responseJson) || !"0".equals(invokeResCode)) {
                log.error("调用接口失败!响应码为:{},错误原因为:{}", invokeResCode, invokeResMsg);
                throw new RuntimeException("分页查询项目列表失败"+result);
            }
            return GetDataByObjectUtill.getStringToObject(responseJson, "data");
        }

        return null;
    }

    @Override
    public void saveProject(SaveProjectVo projectVo) {

        log.info("ProjectServiceImpl.saveProject,保存项目接口请求参数:{}", JSONObject.toJSONString(projectVo));
        Map<String, Object> param = JSONObject.parseObject(JSONObject.toJSONString(projectVo), Map.class);
        String result = httpclient().postForm(projectSaveUrl, param);
        log.info("saveProject.result:{}", result);
        if (StrUtil.isNotBlank(result)) {
            JSONObject responseJson = JSONObject.parseObject(result);

            String invokeResMsg = GetDataByObjectUtill.getStringToObject(responseJson, "msg");
            String invokeResCode = GetDataByObjectUtill.getStringToObject(responseJson, "code");
            if (ObjectUtil.isEmpty(responseJson) || !"0".equals(invokeResCode)) {
                log.error("调用接口失败!响应码为:{},错误原因为:{}", invokeResCode, invokeResMsg);
                throw new RuntimeException("保存失败");
            }
        }

    }

    @Override
    public Object listAbilityCenterByIds(Set<Integer> ids) {
        log.info("enter ProjectServiceImpl.listAbilityCenterByIds() ids = {}", ids);

        Map<String, Object> params = new HashMap<>();
        params.put("ids", ids);

        Httpclient httpclient = httpclient();

        String result = httpclient.postForm(this.listAbilityCenterByIdsUrl, params);
        if (!org.springframework.util.StringUtils.hasText(result)) {
            return null;
        }

        APIResponse<Object> response;
        try {
            response = this.objectMapper.readValue(result, new TypeReference<APIResponse<Object>>() {});
            if (ObjectUtil.isEmpty(response) || !response.getSuccess()) {
                throw new RuntimeException("Failed to post dolphin-twinAbilityCenter-listAbilityCenterByIds!");
            }

            return response.getData();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 登录接口
     */
    private String login() {
        String sessionId = null;
        try {
            Map<String, Object> map = new HashMap<>();
            map.put("userName", userName);
            map.put("userPassword", password);
            Httpclient httpclient = new Httpclient();
            String result = httpclient.postForm(loginUrl, map);
            if (StrUtil.isNotBlank(result)) {
                JSONObject responseJson = JSONObject.parseObject(result);

                String invokeResMsg = GetDataByObjectUtill.getStringToObject(responseJson, "msg");
                String invokeResCode = GetDataByObjectUtill.getStringToObject(responseJson, "code");
                if (ObjectUtil.isEmpty(responseJson) || !"0".equals(invokeResCode)) {
                    log.error("调用接口失败!响应码为:{},错误原因为:{}", invokeResCode, invokeResMsg);
                    throw new RuntimeException("登录异常");
                } else {
                    sessionId = responseJson.getJSONObject("data").getString("sessionId");
                }
            }
        } catch (Exception e) {
            log.error("登录失败，失败原因为:{}", e.getMessage(), e);
        }
        return sessionId;
    }
}
