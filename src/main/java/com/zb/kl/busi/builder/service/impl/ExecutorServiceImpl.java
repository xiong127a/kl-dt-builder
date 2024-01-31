package com.zb.kl.busi.builder.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.busi.builder.vo.DigitalThreadDefinitionRequest;
import com.zb.kl.busi.builder.vo.DigitalThreadOnlineRequest;
import com.zb.kl.busi.builder.vo.DigitalThreadRequest;
import com.zb.kl.busi.builder.vo.DolphinUserVo;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.Constant;
import com.zb.kl.common.StringEnum;
import com.zb.kl.busi.builder.service.IExecutorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

/**
 * @author: guo hao
 * @date: 2024/1/30 17:29
 * @description: 执行器 service impl
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ExecutorServiceImpl implements IExecutorService {

    private final RestTemplateBuilder restTemplateBuilder;

    private final RestTemplate restTemplate;

    private final ObjectMapper objectMapper;

    @Value("${app.dolphin.username}")
    private String dolphinUsername;

    @Value("${app.dolphin.password}")
    private String dolphinPassword;

    @Value("${app.http.dolphin-login-url}")
    private String dolphinLoginUrl;

    @Value("${app.http.dolphin-release-process-url}")
    private String dolphinReleaseProcessUrl;

    @Value("${app.http.dolphin-start-process-url}")
    private String dolphinStartProcessUrl;

    @Override
    public APIResponse<Object> releaseDigitalThread(DigitalThreadDefinitionRequest request) {
        log.info("enter ExecutorServiceImpl.releaseDigitalThread() request = {}", request);

        // todo 数字线程相关组件校验、构建

        try {

            String sessionId = this.dolphinLogin();

            if (!StringUtils.hasText(sessionId)) {
                log.error("Failed to post dolphin-login!");
                return APIResponse.failure();
            }

            String body = this.objectMapper.writeValueAsString(request);

            log.info("The post request is {}", body);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.add(Constant.DOLPHIN_SESSION_ID, sessionId);
            HttpEntity<String> requestEntity = new HttpEntity<>(body, headers);

            APIResponse response = restTemplate.postForObject(this.dolphinReleaseProcessUrl, requestEntity, APIResponse.class);
            if (ObjectUtils.isEmpty(response) || response.getFailed()) {
                return APIResponse.failure();
            }

            return APIResponse.success();
        } catch (Exception e) {
            log.error("Failed to post dolphin-release-process!", e);
            return APIResponse.failure();
        }
    }

    @Override
    public APIResponse<Object> revokeDigitalThread(DigitalThreadRequest request) {
        log.info("enter ExecutorServiceImpl.revokeDigitalThread() request = {} ", request);

        // todo 撤销已发布数字线程

        return APIResponse.success();
    }

    @Override
    public APIResponse<Object> onlineDigitalThread(DigitalThreadOnlineRequest request) {
        log.info("enter ExecutorServiceImpl.onlineDigitalThread()");

        // todo 校验数字线程中设计孪生体是否已发布 且设计服务存在且可用

        try {
            String sessionId = this.dolphinLogin();

            if (!StringUtils.hasText(sessionId)) {
                log.error("Failed to post dolphin-login!");
                return APIResponse.failure();
            }

            String body = this.objectMapper.writeValueAsString(request);

            log.info("The post request is {}", body);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.add(Constant.DOLPHIN_SESSION_ID, sessionId);
            HttpEntity<String> requestEntity = new HttpEntity<>(body, headers);

            APIResponse response = restTemplate.postForObject(this.dolphinStartProcessUrl, requestEntity, APIResponse.class);
            if (ObjectUtils.isEmpty(response) || response.getFailed()) {
                return APIResponse.failure();
            }

            return APIResponse.success();
        } catch (Exception e) {
            log.error("Failed to post dolphin-start-process!", e);
            return APIResponse.failure();
        }
    }

    @Override
    public APIResponse<Object> offlineDigitalThread(DigitalThreadRequest request) {
        log.info("enter ExecutorServiceImpl.offlineDigitalThread() request = {} ", request);

        // todo 下线数字线程

        return APIResponse.success();
    }

    /**
     * 多芬登录
     */
    private String dolphinLogin() {
        try {
            RestTemplate template = this.restTemplateBuilder.build();
            template.getClientHttpRequestInitializers().add(request -> {
                HttpHeaders headers = request.getHeaders();
                headers.add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_FORM_URLENCODED_VALUE);
            });

            MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
            params.add("userName", this.dolphinUsername);
            params.add("userPassword", this.dolphinPassword);

            APIResponse response = template.postForObject(this.dolphinLoginUrl, params, APIResponse.class);
            if (ObjectUtils.isEmpty(response) || response.getFailed()) {
                log.error("Failed to post dolphin!");
                return null;
            }

            DolphinUserVo userVo = this.objectMapper.convertValue(response.getData(), new TypeReference<DolphinUserVo>() {});
            return userVo.getSessionId();

        } catch (Exception e) {
            log.error("Failed to post dolphin!", e);
            return null;
        }
    }
}
