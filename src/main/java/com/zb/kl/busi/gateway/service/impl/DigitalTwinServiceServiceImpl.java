package com.zb.kl.busi.gateway.service.impl;

import cn.hutool.core.collection.CollUtil;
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
import com.zb.kl.kldtskeleton.utils.IgniteCacheAble;
import com.zb.kl.util.OkHttpCli;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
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
    @Resource
    private IgniteCacheAble igniteCacheAble;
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

            //调用请求不成功时
            if (!ResponseCode.SUCCESS.getCode().equals(apiResponse.getCode())) {
                log.error("initTwinServiceByTwinCode-调用engine失败,url={},入参={},结果={}", url, JSON.toJSON(requestParamDto), JSON.toJSON(apiResponse));
                return APIResponse.failure(1, "engine调用异常,url=" + url + ",入参=" + JSON.toJSON(requestParamDto) + ",结果=" + JSON.toJSON(apiResponse));
            }
            //成功时
            log.info("initTwinServiceByTwinCode-调用engine,url={},入参={},结果={}", url, JSON.toJSON(requestParamDto), JSON.toJSON(apiResponse));
            //判断执行引擎执行结果状态是否成功
            JSONObject twinResultJsonObj = JSON.parseObject((String) apiResponse.getData());
            if (twinResultJsonObj.containsKey("code") && twinResultJsonObj.get("code").equals(StatusConst.ENGINE_SUCCESS_CODE)) {
                JSONObject twinResultDataObj = twinResultJsonObj.getJSONObject("data");
                //创建孪生体实例计划
                createTwinInstancePlan(twinCode, serverIP);
                return APIResponse.success(twinResultDataObj);
            } else {
                String message = twinResultJsonObj.getString("message");
                return APIResponse.failure(-1, message);
            }
        } catch (Exception e) {
            log.error("initTwinServiceByTwinCode-调用engine异常,e={}", e);
            return APIResponse.failure(-1, "调用engine异常", e);
        }
    }

    /**
     * 创建拓扑计划，用于备份恢复
     * @param twinCode
     * @param serverIP
     *
     * key：digitalTwinInstancePlan
     * hashKey：1 //版本号，从1开始累加
     * hashValue：{"192.168.6.104":["twinCode_1","twinCode_2"],"192.168.6.87":["twinCode_3","twinCode_4","twinCode_5"],"192.168.6.86":["twinCode_6","twinCode_7"]}
     */
    private void createTwinInstancePlan(String twinCode, String serverIP) {
        try {
            Map<Integer, Map> digitalTwinInstancePlan = igniteCacheAble.getHashEntries(Const.DIGITAL_TWIN_INSTANCE_PLAN);
            if (CollUtil.isNotEmpty(digitalTwinInstancePlan)){
                //只保留最新版本，为防止出现垃圾数据，此处取数字最大的版本号
                Integer versionNum = Collections.max(digitalTwinInstancePlan.keySet());
                //digitalTwinInstanceMap结构：{"192.168.6.104":["twinCode_1","twinCode_2"],"192.168.6.87":["twinCode_3","twinCode_4","twinCode_5"],"192.168.6.86":["twinCode_6","twinCode_7"]}
                Map<String, Set<String>> digitalTwinInstanceMap = digitalTwinInstancePlan.get(versionNum);
                //serverIP相同、twinCode不同时
                if (digitalTwinInstanceMap.containsKey(serverIP)){
                    Set<String> twinCodeSet = digitalTwinInstanceMap.get(serverIP);
                    if (CollUtil.isNotEmpty(twinCodeSet)){
                        twinCodeSet.add(twinCode);
                    }else{
                        twinCodeSet = new HashSet<>();
                        twinCodeSet.add(twinCode);
                    }
                }else{
                    //serverIP、twinCode都不同时
                    Set<String> twinCodeSet = new HashSet<>();
                    twinCodeSet.add(twinCode);
                    digitalTwinInstanceMap.put(serverIP, twinCodeSet);
                }
                igniteCacheAble.addHashValue(Const.DIGITAL_TWIN_INSTANCE_PLAN, versionNum, digitalTwinInstanceMap);
            }else{
                //拓扑计划初次生成,版本号为1
                Map<String, Set> digitalTwinInstanceMap = new HashMap<>();
                Set<String> twinCodeSet = new HashSet<>();
                twinCodeSet.add(twinCode);
                digitalTwinInstanceMap.put(serverIP, twinCodeSet);
                igniteCacheAble.addHashValue(Const.DIGITAL_TWIN_INSTANCE_PLAN, 1, digitalTwinInstanceMap);
            }
        } catch (Exception e) {
            log.error("createTwinInstancePlan异常,e={}", e);
        }
    }

}