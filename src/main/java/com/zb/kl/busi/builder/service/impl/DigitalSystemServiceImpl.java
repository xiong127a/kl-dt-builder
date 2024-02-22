package com.zb.kl.busi.builder.service.impl;

import com.zb.kl.busi.builder.service.IDigitalSystemService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.Constant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.ClientHttpRequest;
import org.springframework.http.client.ClientHttpRequestInitializer;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

/**
 * @author: guo hao
 * @date: 2024/2/22 15:26
 * @description: digital system service impl
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DigitalSystemServiceImpl implements IDigitalSystemService {

    private final DolphinLoginServiceImpl dolphinLoginService;

    private final RestTemplate restTemplate;

    @Value("${app.http.dolphin-digital-system-check-url}")
    private String dolphinDigitalSystemCheckUrl;

    @Value("${app.http.dolphin-digital-system-test-connect-url}")
    private String dolphinDigitalSystemTestConnectUrl;

    @Override
    public APIResponse<Object> checkDigitalSystem(String dataSourceParam) {
        log.info("enter DigitalSystemServiceImpl.checkDigitalSystem() params = {}", dataSourceParam);

        try {
            String sessionId;
            if (!StringUtils.hasText(sessionId = this.dolphinLoginService.dolphinLogin())) {
                log.error("Failed to post dolphin-login!");
                return APIResponse.failure();
            }

            this.restTemplate.getClientHttpRequestInitializers().add(request -> {
                HttpHeaders headers = request.getHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.add(Constant.DOLPHIN_SESSION_ID, sessionId);
            });

            MultiValueMap<String, Object> params = new LinkedMultiValueMap<>();
            params.add(Constant.DIGITAL_SYSTEM_PARAM, dataSourceParam);

            APIResponse response = this.restTemplate.postForObject(this.dolphinDigitalSystemCheckUrl, params, APIResponse.class);
            if (ObjectUtils.isEmpty(response) || response.getFailed()) {
                return APIResponse.failure();
            }

            return APIResponse.success(response.getData());
        } catch (Exception e) {
            log.error("Failed to post dolphin-digital-system-check-url!", e);
            return APIResponse.failure();
        }
    }

    @Override
    public APIResponse<Object> testConnect(String dataSourceParam) {
        log.info("enter DigitalSystemServiceImpl.testConnect() params = {}", dataSourceParam);

        try {
            String sessionId;
            if (!StringUtils.hasText(sessionId = this.dolphinLoginService.dolphinLogin())) {
                log.error("Failed to post dolphin-login!");
                return APIResponse.failure();
            }

            this.restTemplate.getClientHttpRequestInitializers().add(request -> {
                HttpHeaders headers = request.getHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.add(Constant.DOLPHIN_SESSION_ID, sessionId);
            });

            MultiValueMap<String, Object> params = new LinkedMultiValueMap<>();
            params.add(Constant.DIGITAL_SYSTEM_PARAM, dataSourceParam);

            APIResponse response = this.restTemplate.postForObject(this.dolphinDigitalSystemTestConnectUrl, params, APIResponse.class);
            if (ObjectUtils.isEmpty(response) || response.getFailed()) {
                return APIResponse.failure();
            }

            return APIResponse.success(response.getData());
        } catch (Exception e) {
            log.error("Failed to post dolphin-digital-system-check-url!", e);
            return APIResponse.failure();
        }
    }
}
