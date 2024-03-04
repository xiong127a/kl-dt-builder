package com.zb.kl.busi.builder.service.impl;

import com.zb.kl.busi.builder.service.IDigitalSystemService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.Constant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.ObjectUtils;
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

    private final RestTemplate restTemplate;

    @Value("${app.http.dolphin-digital-system-check-url}")
    private String dolphinDigitalSystemCheckUrl;

    @Value("${app.http.dolphin-digital-system-test-connect-url}")
    private String dolphinDigitalSystemTestConnectUrl;

    @Value("${app.http.dolphin-digital-system-list-url}")
    private String dolphinDigitalSystemListUrl;

    @Value("${app.dolphin.token}")
    private String dolphinToken;

    @Override
    public APIResponse<Object> checkDigitalSystem(String dataSourceParam) {
        log.info("enter DigitalSystemServiceImpl.checkDigitalSystem() params = {}", dataSourceParam);

        try {

            this.restTemplate.getClientHttpRequestInitializers().add(request -> {
                HttpHeaders headers = request.getHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.add(Constant.DOLPHIN_TOKEN, this.dolphinToken);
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

            this.restTemplate.getClientHttpRequestInitializers().add(request -> {
                HttpHeaders headers = request.getHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.add(Constant.DOLPHIN_TOKEN, this.dolphinToken);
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

    @Override
    public APIResponse<Object> listDataSource(String name) {
        log.info("enter DigitalSystemServiceImpl.listDataSource() name = {}", name);

        try {

            this.restTemplate.getClientHttpRequestInitializers().add(request -> {
                HttpHeaders headers = request.getHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.add(Constant.DOLPHIN_TOKEN, this.dolphinToken);
            });

            MultiValueMap<String, Object> params = new LinkedMultiValueMap<>();
            if(StringUtils.isNotEmpty(name)){
                params.add(Constant.DIGITAL_SYSTEM_PARAM_NAME, name);
            }

            APIResponse response = this.restTemplate.postForObject(this.dolphinDigitalSystemListUrl, params, APIResponse.class);
            if (ObjectUtils.isEmpty(response) || response.getFailed()) {
                return APIResponse.failure();
            }

            return APIResponse.success(response.getData());
        } catch (Exception e) {
            log.error("Failed to post dolphin-digital-system-list-url!", e);
            return APIResponse.failure();
        }
    }
}
