package com.zb.kl.busi.builder.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.zb.kl.busi.builder.manager.DigitalSystemManager;
import com.zb.kl.busi.builder.service.IDigitalSystemService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.Constant;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.kldtmetadata.metadata.BaseModelDefinition;
import com.zb.util.http.Httpclient;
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

import jakarta.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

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

    @Resource
    private DigitalSystemManager digitalSystemManager;

    /**
     * 调用外部接口
     *
     * @return Httpclient
     */
    private Httpclient httpclient() {
        Map<String, String> map = new HashMap<>();
        map.put(Constant.DOLPHIN_TOKEN, this.dolphinToken);
        return new Httpclient(map);
    }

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

            String url;
            if (StringUtils.isNotEmpty(name)) {
                url = dolphinDigitalSystemListUrl + "?name=" + name;
            } else {
                url = dolphinDigitalSystemListUrl + "?name=";
            }
            String result =httpclient().postJSON(url, null);
            if (StringUtils.isEmpty(result)) {
                throw new GlobalException("数字系统列表失败");
            }
            JSONObject jsonObject = JSONObject.parseObject(result);
            Integer code = jsonObject.getInteger("code");
            if (!Objects.equals(code, ResponseCode.SUCCESS.getCode())) {
                throw new GlobalException("数字系统列表失败" + result);
            }

            return APIResponse.success(jsonObject.getJSONArray("data"));
        } catch (Exception e) {
            log.error("Failed to post dolphin-digital-system-list-url!", e);
            return APIResponse.failure();
        }
    }

    @Override
    public List<BaseModelDefinition> listModels() {
        return digitalSystemManager.list();
    }

    @Override
    public BaseModelDefinition getModelById(String id) {
        return digitalSystemManager.get(id);
    }
}
