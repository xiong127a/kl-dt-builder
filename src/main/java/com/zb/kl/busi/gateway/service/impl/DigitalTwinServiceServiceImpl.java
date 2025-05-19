package com.zb.kl.busi.gateway.service.impl;

import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.busi.gateway.common.Const;
import com.zb.kl.busi.gateway.common.StatusConst;
import com.zb.kl.busi.gateway.enums.LoadStrategyEnum;
import com.zb.kl.busi.gateway.service.IDigitalTwinServiceService;
import com.zb.kl.busi.gateway.service.LoadService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.kldtcommons.entity.dto.RequestParamDto;
import com.zb.kl.util.OkHttpCli;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeoutException;

/**
 * <p>
 * 孪生体服务的表 服务实现类
 * </p>
 *
 * @author hhw
 * @since 2024-01-23 10:57:52
 */
@Slf4j
@Service
public class DigitalTwinServiceServiceImpl implements IDigitalTwinServiceService {

    @Resource
    private  ObjectMapper objectMapper;
    @Resource
    private OkHttpCli okHttpCli;
    public static final String PROTOCOL = "http://";
    //接口调用最大次数限制
    private static int maxRetries = 2;

    /**
     * 通过twinCode初始化孪生体实体
     * @param twinCode
     * @return
     */
    @Override
    public APIResponse initTwinServiceByTwinCode(String twinCode) {
        try {
            RequestParamDto requestParamDto = RequestParamDto.builder()
                    .twinCode(twinCode)
                    .port("7667")
                    .method("kunlun/digitalTwin/create")
                    .requestType("POST")
                    .build();
            Map methodParam = new HashMap();
            methodParam.put("twinCode", twinCode);
            requestParamDto.setParams(JSON.toJSONString(methodParam));

            //轮询获取服务器IP
            LoadService loadService = LoadStrategyEnum.getByType(Const.TWIN_SERVICE_BY_TWIN_CODE_ROUND_ROBIN);
            String serverIP = loadService.getServerIP(requestParamDto);
            String method = requestParamDto.getMethod();
            //方法名前带/时去掉,拼URL时会加上,此处带不带/都兼容下
            method = CharSequenceUtil.removePrefix(method, "/");
            //端口号,可能有,可能无
            String port = requestParamDto.getPort();
            //拼接后的完整接口URL地址
            String url;
            if (CharSequenceUtil.isNotEmpty(port)) {
                url = PROTOCOL + serverIP + ":" + port + "/" + method;
            } else {
                url = PROTOCOL + serverIP + "/" + method;
            }
            //当前重试次数
            int currentRetry = 0;
            APIResponse apiResponse = new APIResponse();
            while (currentRetry <= maxRetries) {
                //判断是POST还是GET请求
                try {
                    if (Const.REQUEST_TYPE_POST.equalsIgnoreCase(requestParamDto.getRequestType())) {
                        apiResponse = okHttpCli.doPostJson(url, requestParamDto.getParams());
                    } else {
                        apiResponse = okHttpCli.doGet(url);
                    }
                    // 如果请求成功，则跳出循环
                    break;
                } catch (TimeoutException e) {
                    currentRetry++; // 增加重试次数
                    log.error("initTwinServiceByTwinCode-调用engine超时（尝试次数：{}）,url={},入参={},e={}", currentRetry, url, JSON.toJSON(requestParamDto), e);
                    return APIResponse.failure(StatusConst.GATEWAY_TIMEOUT_CODE, "调用外部接口超时（尝试次数=" + currentRetry + "）,url=" + url + ",入参=" + JSON.toJSON(apiResponse) + ",原因=" + e);
                } catch (Exception e) {
                    log.error("initTwinServiceByTwinCode-调用engine异常,url={},入参={},e={}", url, JSON.toJSON(requestParamDto), e);
                    return APIResponse.failure(StatusConst.GATEWAY_FAIL_CODE, "调用engine异常,url=" + url + ",入参=" + JSON.toJSON(apiResponse) + ",原因=" + e);
                }
            }

            //请求不成功时
            if (!ResponseCode.SUCCESS.getCode().equals(apiResponse.getCode())) {
                log.error("initTwinServiceByTwinCode-调用engine失败,url={},入参={},结果={}", url, JSON.toJSON(requestParamDto), JSON.toJSON(apiResponse));
                return APIResponse.failure(1, "engine调用异常,url=" + url + ",入参=" + JSON.toJSON(requestParamDto) + ",结果=" + JSON.toJSON(apiResponse));
            }

            //http调用engine成功时,注:只是调用成功,引擎业务执行状态也要判断
            log.info("initTwinServiceByTwinCode-调用engine完毕,url={},入参={},结果={}", url, JSON.toJSON(requestParamDto), JSON.toJSON(apiResponse));
            try {
                if (apiResponse.getData() != null) {
                    JSONObject twinResultJsonObj = JSON.parseObject((String) apiResponse.getData());
                    /**
                     * twinResultJsonObj有2种结构：
                     * 1.dataset结构,data是数组,{\"code\":100000,\"data\":{\"schema\":[{\"dataType\":\"STRING\",\"name\":\"showName\",\"description\":\"AspectModel show name\",\"order\":0},{\"dataType\":\"DOUBLE\",\"name\":\"latitude\",\"description\":\"latitude\",\"order\":0},{\"dataType\":\"STRING\",\"name\":\"name\",\"description\":\"AspectModel name\",\"order\":0},{\"dataType\":\"STRING\",\"name\":\"description\",\"description\":\"AspectModel description\",\"order\":0},{\"dataType\":\"STRING\",\"name\":\"flightId\",\"description\":\"flightId\",\"order\":0},{\"dataType\":\"DOUBLE\",\"name\":\"height\",\"description\":\"height\",\"order\":0},{\"dataType\":\"DOUBLE\",\"name\":\"longitude\",\"description\":\"longitude\",\"order\":0}],\"data\":[{\"latitude\":117.6,\"flightId\":\"202405101650\",\"height\":10000.0,\"longitude\":40.07}]},\"message\":\"请求成功\"}
                     * 2.JsonObject结构，无嵌套，{"latitude":117.6,"flightId":"202405101650","height":10000.0,"longitude":40.07}
                     */
                    //判断执行引擎执行结果状态是否成功
                    if (twinResultJsonObj.containsKey("code") && twinResultJsonObj.get("code").equals(StatusConst.ENGINE_SUCCESS_CODE)) {
                        JSONObject data = twinResultJsonObj.getJSONObject("data");
                        //成功时返回{"code":0,"msg":"请求成功！","data":{"schema":[{"code":"result","dataType":"STRING","name":"result","description":"result","ordinal":0}],"data":[{"result":"DigitalTwin"}]}}
                        return APIResponse.success(data);
                    } else {
                        Integer code = twinResultJsonObj.getInteger("code");
                        String message = twinResultJsonObj.getString("message");
                        //失败时返回：
//                        return APIResponse.failure(code, "引擎执行失败,结果：" + message, data);
                        return APIResponse.failure(ResponseCode.FAILED.getCode(), "engine引擎执行失败,结果：" + message, "引擎执行失败,结果：" + message);
                    }
                }
            } catch (Exception e) {
                log.error("解析engine执行结果异常,apiResponse={},e={}", JSON.toJSON(apiResponse), e);
            }
            return apiResponse;

        } catch (Exception e) {
            log.error("initTwinServiceByTwinCode-调用engine异常,e={}", e);
            return APIResponse.failure(-1, "调用engine异常", e);
        }
    }

}