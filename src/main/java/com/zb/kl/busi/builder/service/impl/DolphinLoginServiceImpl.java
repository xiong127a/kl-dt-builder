package com.zb.kl.busi.builder.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.busi.builder.vo.DolphinUserVo;
import com.zb.kl.common.APIResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.ObjectUtils;
import org.springframework.web.client.RestTemplate;

/**
 * @author: guo hao
 * @date: 2024/2/22 15:27
 * @description:
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DolphinLoginServiceImpl {

    private final RestTemplateBuilder restTemplateBuilder;

    public final ObjectMapper objectMapper;

    @Value("${app.dolphin.username}")
    private String dolphinUsername;

    @Value("${app.dolphin.password}")
    private String dolphinPassword;

    @Value("${app.http.dolphin-login-url}")
    private String dolphinLoginUrl;

    /**
     * 多芬登录
     */
    public String dolphinLogin() {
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
                log.error("Failed to post dolphin-login!");
                return null;
            }

            DolphinUserVo userVo = this.objectMapper.convertValue(response.getData(), new TypeReference<DolphinUserVo>() {});
            return userVo.getSessionId();

        } catch (Exception e) {
            log.error("Failed to post dolphin-login", e);
            return null;
        }
    }

}
