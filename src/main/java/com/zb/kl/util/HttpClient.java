package com.zb.kl.util;

import cn.hutool.core.net.url.UrlBuilder;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.Method;
import com.alibaba.fastjson.JSON;

import java.util.Map;

/**
 * Http Client.
 *
 * @author qianyue
 * @since 2024-07-05
 */
public class HttpClient {

    /**
     * 执行各种请求类型的请求
     * @param url 请求地址
     * @param method 请求类型
     * @param params 请求参数，可为null
     * @param headers 额外请求头，可为null
     * @param formFlag 是否表单提交
     * @return 响应结果
     */
    public static String execute(UrlBuilder url, Method method, Map<String, Object> params, Map<String, Object> headers, boolean formFlag) {
        HttpRequest httpRequest = new HttpRequest(url);
        httpRequest.setMethod(method);
        if (headers != null && !headers.isEmpty()) {
            for (String key : headers.keySet()) {
                httpRequest.header(key, (String) headers.get(key), false);
            }
        }
        if (params != null && !params.isEmpty()) {
            if (formFlag) {
                httpRequest.form(params);
            } else {
                String paramsJson = JSON.toJSONString(params);
                httpRequest.body(paramsJson);
            }
        }
        HttpResponse execute = httpRequest.execute();
        return execute.body();
    }

    /**
     * PUT 请求
     * @param url 请求地址
     * @param params 请求参数
     * @param headers 额外请求头
     * @return 响应结果
     */
    public static String put(String url, Map<String, Object> params, Map<String, Object> headers) {
        return execute(UrlBuilder.of(url), Method.PUT, params, headers, true);
    }

    public static String delete(String url, Map<String, Object> headers) {
        return execute(UrlBuilder.of(url), Method.DELETE, null, headers, true);
    }
}
