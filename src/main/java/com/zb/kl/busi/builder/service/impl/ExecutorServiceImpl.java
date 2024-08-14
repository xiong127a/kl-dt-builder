package com.zb.kl.busi.builder.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.busi.builder.entity.BuilderRelation;
import com.zb.kl.busi.builder.manager.AspectManager;
import com.zb.kl.busi.builder.manager.RelationManager;
import com.zb.kl.busi.builder.manager.RelationNode;
import com.zb.kl.busi.builder.manager.TwinningManager;
import com.zb.kl.busi.builder.service.IBuilderRelationService;
import com.zb.kl.busi.builder.vo.DigitalThreadDefinitionRequest;
import com.zb.kl.busi.builder.vo.DigitalThreadOnlineRequest;
import com.zb.kl.busi.builder.vo.DigitalThreadRequest;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.Constant;
import com.zb.kl.busi.builder.service.IExecutorService;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.kldtmetadata.metadata.AspectDefinition;
import com.zb.kl.kldtmetadata.metadata.PropertyBindingDefinition;
import com.zb.kl.kldtmetadata.metadata.SubscriptionDefinition;
import com.zb.kl.kldtmetadata.metadata.TwinningDefinition;
import com.zb.kl.kldtmetadata.types.ModelType;
import com.zb.kl.kldtmetadata.types.ProcessType;
import com.zb.kl.kldtmetadata.types.RelationshipType;
import com.zb.kl.util.DigitalTwinJsonUtil;
import com.zb.util.http.Httpclient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;

/**
 * @author: guo hao
 * @date: 2024/1/30 17:29
 * @description: 执行器 service impl
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ExecutorServiceImpl implements IExecutorService {

    private final DolphinLoginServiceImpl dolphinLoginService;

    private final RestTemplate restTemplate;

    public final ObjectMapper objectMapper;

    @Resource
    private TwinningManager twinningManager;
    @Resource
    private AspectManager aspectManager;
    @Resource
    private RelationManager relationManager;
    @Resource
    private DigitalTwinJsonUtil digitalTwinJsonUtil;
    @Resource
    private IBuilderRelationService builderRelationService;

    @Value("${app.http.dolphin-release-process-url}")
    private String dolphinReleaseProcessUrl;

    @Value("${app.http.dolphin-delete-process-url}")
    private String dolphinDeleteProcessUrl;

    @Value("${app.http.dolphin-start-process-url}")
    private String dolphinStartProcessUrl;

    @Value("${app.http.dolphin-stop-process-url}")
    private String dolphinStopProcessUrl;

    @Value("${app.http.dolphin-datasources-get}")
    private String dolphinDataSourcesGetUrl;

    @Value("${app.dolphin.token}")
    private String dolphinToken;

    @Override
    public APIResponse<Object> releaseDigitalThread(DigitalThreadDefinitionRequest request) {
        log.info("enter ExecutorServiceImpl.releaseDigitalThread() request = {}", request);

        // todo 数字线程相关组件校验、构建
        APIResponse<Object> buildResp = this.doBuild(request);
        if (buildResp != null) {
            return buildResp;
        }

        APIResponse<Object> resp = this.doRelationBind(request);
        if (resp != null) {
            return resp;
        }

        try {

            return this.process(this.dolphinReleaseProcessUrl, request);

        } catch (Exception e) {
            log.error("Failed to post dolphin-release-process!", e);
            return APIResponse.failure();
        }
    }

    @Override
    public APIResponse<Object> revokeDigitalThread(DigitalThreadRequest request) {
        log.info("enter ExecutorServiceImpl.revokeDigitalThread() request = {} ", request);

        // 调用数字线程和孪生体关系管理方法，解除数字线程和孪生体的关系
        APIResponse<Object> resp = this.doRelationUnbind(request);

        //删除DS工作流
        try {
            APIResponse<Object> apiResponse = this.process(this.dolphinDeleteProcessUrl, request);
        } catch (Exception e) {
            log.error("Failed to delete DS digital thread!", e);
            return APIResponse.failure();
        }

        return APIResponse.success();
    }

    @Override
    public APIResponse<Object> onlineDigitalThread(DigitalThreadOnlineRequest request) {
        log.info("enter ExecutorServiceImpl.onlineDigitalThread() request = {} ", request);

        // todo 校验数字线程中设计孪生体是否已发布 且设计服务存在且可用

        try {

            return this.process(this.dolphinStartProcessUrl, request);

        } catch (Exception e) {
            log.error("Failed to post dolphin-start-process!", e);
            return APIResponse.failure();
        }
    }

    @Override
    public APIResponse<Object> offlineDigitalThread(DigitalThreadRequest request) {
        log.info("enter ExecutorServiceImpl.offlineDigitalThread() request = {} ", request);

        try {

            return this.process(this.dolphinStopProcessUrl, request);

        } catch (Exception e) {
            log.error("Failed to post dolphin-stop-process!", e);
            return APIResponse.failure();
        }
    }

    /**
     * 发送请求
     * @param url
     * @param request
     * @return
     * @throws Exception
     */
    public APIResponse<Object> process(String url, DigitalThreadRequest request) throws Exception {
        String body = this.objectMapper.writeValueAsString(request);

        log.info("调用DS开始,url={},The post request is {}", url, body);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.add(Constant.DOLPHIN_TOKEN, this.dolphinToken);
        HttpEntity<String> requestEntity = new HttpEntity<>(body, headers);

        APIResponse response = restTemplate.postForObject(url, requestEntity, APIResponse.class);
        if (ObjectUtils.isEmpty(response) || response.getFailed()) {
            if (ObjectUtils.isEmpty(response)) {
                return APIResponse.failure(-1, "响应为null");
            } else {
                log.info("调用DS失败,url={},requestEntity={},原因={}", url, JSON.toJSON(requestEntity), response.getMsg());
                return APIResponse.failure(-1, response.getMsg());
            }
        }

        return APIResponse.success("delete DS digital thread success");
    }

    private APIResponse<Object> doBuild(DigitalThreadDefinitionRequest request) {
        String taskDefinitionJson = request.getTaskDefinitionJson();
        JSONArray jsonArr = JSONArray.parseArray(taskDefinitionJson);
        for (int i = 0; i < jsonArr.size(); i++) {
            JSONObject eleObj = jsonArr.getJSONObject(i);
            String taskType = eleObj.getString("taskType");
            if (!ModelType.DigitalTwin.name().equalsIgnoreCase(taskType)) {
                continue;
            }
            JSONObject taskParamsObj = eleObj.getJSONObject("taskParams");
            JSONObject dtDefineObj = taskParamsObj.getJSONObject("dtDefine");
            JSONObject twinObj = dtDefineObj.getJSONObject("twin");
            String id = twinObj.getString("id");
            if (StrUtil.isEmpty(id)) {
                return APIResponse.failure(ResponseCode.FAILED.getCode(), "孪生体模型id不存在！[taskParams -> dtDefine -> twin -> id]");
            }
            collectSend(id, id, null);
        }
        return null;
    }

    @Override
    public boolean collectSend(TwinningDefinition twinningDefinition, String objectName, AspectDefinition aspectDefinition) {
        JSONObject dtDefineObj = new JSONObject();
        // 取孪生体完整定义替换  添加关联的数字模型定义
        JSONArray aspectArr = new JSONArray();
        JSONArray digitalSystemArr = new JSONArray();
        for (int j = 0; j < twinningDefinition.getPropertyBindings().size(); j++) {
            PropertyBindingDefinition propertyBindingDefinition = twinningDefinition.getPropertyBindings().get(j);
            String aspectId = propertyBindingDefinition.getAspectId();
            if (StrUtil.isEmpty(aspectId)) {
                log.warn("孪生体{}绑定的数字模型不存在！", twinningDefinition.getCode());
                continue;
            }
            // 需要使用最新的数字模型定义，修复数字模型更新时此处获取的上一版的模型定义（最新的数字模型定义还未存到缓存）
            AspectDefinition aspectDefinitionTemp;
            if (aspectDefinition != null && aspectId.equals(aspectDefinition.getId())) {
                aspectDefinitionTemp = aspectDefinition;
            } else {
                aspectDefinitionTemp = (AspectDefinition) aspectManager.getBuiltModelInAllScopesById(aspectId);
            }
            String s = JSONObject.toJSONString(aspectDefinitionTemp);
            aspectDefinitionTemp = JSONObject.parseObject(s, AspectDefinition.class);

            // TODO 模拟订阅 （包含内置数字模型、自定义数字模型模拟）
           /*  List<SubscriptionDefinition> subscriptions = aspectDefinition.getSubscriptions();
           if (subscriptions.isEmpty()) {
                SubscriptionDefinition subscriptionDefinition = new SubscriptionDefinition();
                subscriptionDefinition.setSourceEntity("NOAH");
                subscriptionDefinition.setSourceType(ModelType.DigitalSystem);
                subscriptionDefinition.setEventName("FlightPathDataEvent");
                subscriptionDefinition.setName("mock subscribe");
                subscriptionDefinition.setEnabled(true);
                subscriptionDefinition.setProcessType(ProcessType.JS);
                Map<String, Object> extraInfo = new HashMap<>();
                extraInfo.put("code", "result = eventData;");
                subscriptionDefinition.setExtraInfos(extraInfo);
                aspectDefinition.getSubscriptions().add(subscriptionDefinition);
            }*/

            aspectArr.add(aspectDefinitionTemp);
            String digitalSystemId = propertyBindingDefinition.getDigitalSystemID();
            if (StrUtil.isNotEmpty(digitalSystemId)) {
                JSONObject digitalSystemObj = doDigitalSystem(digitalSystemId);
                if (digitalSystemObj != null) {
                    log.info("digitalSystemObj -> " + digitalSystemObj.toJSONString());
                    digitalSystemArr.add(digitalSystemObj);
                }
            }
        }
        dtDefineObj.put("aspect", aspectArr);
        dtDefineObj.put("twin", twinningDefinition);
        dtDefineObj.put("system", digitalSystemArr);
        log.info("发送给引擎的完整dtDefineObj -> " + dtDefineObj.toJSONString());
        // MinIO传递
        return digitalTwinJsonUtil.uploadDigitalTwinDefine(objectName == null ? twinningDefinition.getId() : objectName, dtDefineObj.toJSONString());
    }

    /**
     * 搜集数据并上传MinIO
     * @param id 孪生体模型id
     * @param objectName MinIO对象名字，若为null则使用id做为名字
     * @return 是否成功
     */
    @Override
    public boolean collectSend(String id, String objectName, AspectDefinition aspectDefinition) {
        TwinningDefinition twinningDefinition = (TwinningDefinition) twinningManager.getBuiltModelInAllScopesById(id);
        return collectSend(twinningDefinition, objectName, aspectDefinition);
    }

    private JSONObject doDigitalSystem(String digitalSystemId) {
        /*
        "system": [
            {
                "digitalSystemData": {
                    "digitalSystemCode": "NOAH",
                    "digitalSystemPath": "com.zb.kl.kldtcommons.digital_system.instance.noah.NoahDigitalSystem",
                    "digitalSystemConnectionPath": "com.zb.kl.kldtcommons.digital_system.instance.noah.NoahDigitalSystemConnParam",
                    "id": ""
                },
                "digitalSystemConnParam": {
                    "host": "192.168.1.214",
                    "port": "39080",
                    "connectionParams": "{\"url\":\"http://192.168.1.214:39080\",\"systemKey\":\"d6ed2c7d43ef4ac0bab87c890343f616\", \"kafkaUrl\":\"192.168.5.169:9092,192.168.5.170:9092,192.168.5.171:9092\"}",
                    "dbType": "NOAH"
                }
            }
        ]
         */
        JSONObject digitalSystemObj = new JSONObject();
        String result = httpclient().get(String.format(this.dolphinDataSourcesGetUrl, digitalSystemId), null);
        log.info("datasources -> " + String.format(this.dolphinDataSourcesGetUrl, digitalSystemId));
        if (StrUtil.isNotEmpty(result)) {
            JSONObject resultObj = JSONObject.parseObject(result);
            int code = resultObj.getIntValue("code");
            if (code == 0) {
                JSONObject dataObj = resultObj.getJSONObject("data");
                String host = dataObj.getString("host");
                String port = dataObj.getString("port");
                String type = dataObj.getString("type");
//                String url = dataObj.getString("url");
//                String topicName = dataObj.getString("topicName");
//                String systemKey = dataObj.getString("systemKey");
//                String kafkaUrl = dataObj.getString("kafkaUrl");
                String connectionParams = dataObj.getString("connectionParams");

                JSONObject digitalSystemConnParamObj = new JSONObject();
                digitalSystemConnParamObj.put("host", host);
                digitalSystemConnParamObj.put("port", port);
                digitalSystemConnParamObj.put("dbType", type);

//                JSONObject connectionParamsObj = new JSONObject();
//                connectionParamsObj.put("url", url);
//                connectionParamsObj.put("systemKey", systemKey);
//                connectionParamsObj.put("kafkaUrl", kafkaUrl);
//                connectionParamsObj.put("topicName", topicName);
                JSONObject connectionParamsObj = JSON.parseObject(connectionParams);
                if (dataObj.containsKey("isSendEvent")) {
                    connectionParamsObj.put("isSendEvent", dataObj.get("isSendEvent"));
                }
                digitalSystemConnParamObj.put("connectionParams", connectionParamsObj.toJSONString());
                digitalSystemConnParamObj.put("id", digitalSystemId);
                digitalSystemObj.put("digitalSystemConnParam", digitalSystemConnParamObj);

                return digitalSystemObj;
//                Set<String> types = new HashSet<>();
//                types.add(type);
//                Map<String, DigitalSystemPathEntity> digitalSystemMap = digitalSystemPathService.getDigitalSystemByModels(types);
//                DigitalSystemPathEntity digitalSystemPathEntity = digitalSystemMap.get(type);
//                if (digitalSystemPathEntity != null) {
//                    log.info("digitalSystemPathEntity -> " + digitalSystemPathEntity);
//                    JSONObject digitalSystemDataObj = new JSONObject();
//                    digitalSystemDataObj.put("id", digitalSystemId);
//                    digitalSystemDataObj.put("digitalSystemCode", digitalSystemPathEntity.getDigitalSystemCode());
//                    digitalSystemDataObj.put("digitalSystemPath", digitalSystemPathEntity.getDigitalSystemPath());
//                    digitalSystemDataObj.put("digitalSystemConnectionPath", digitalSystemPathEntity.getDigitalSystemConnectionPath());
//                    digitalSystemObj.put("digitalSystemData", digitalSystemDataObj);
//                    return digitalSystemObj;
//                }
            }
        }
        return null;
    }

    private APIResponse<Object> doRelationBind(DigitalThreadDefinitionRequest request) {
        String taskDefinitionJson = request.getTaskDefinitionJson();
        Long digitalThreadCode = request.getDigitalThreadCode();
        Long projectCode = request.getProjectCode();
        String code = request.getName();
        JSONArray jsonArr = JSONArray.parseArray(taskDefinitionJson);
        for (int i = 0; i < jsonArr.size(); i++) {
            JSONObject eleObj = jsonArr.getJSONObject(i);
            String taskType = eleObj.getString("taskType");
            if (!ModelType.DigitalTwin.name().equalsIgnoreCase(taskType)) {
                continue;
            }
            JSONObject taskParamsObj = eleObj.getJSONObject("taskParams");
            JSONObject dtDefineObj = taskParamsObj.getJSONObject("dtDefine");
            JSONObject twinObj = dtDefineObj.getJSONObject("twin");
            String id = twinObj.getString("id");
            if (StrUtil.isEmpty(id)) {
                return APIResponse.failure();
            }

            TwinningDefinition twinningDefinition = (TwinningDefinition) twinningManager.getBuiltModelInAllScopesById(id);
            RelationNode relationNode = new RelationNode();
            relationNode.setId(digitalThreadCode + "");
            relationNode.setCode(code);
            relationNode.setModelType(ModelType.DigitalThread);
            relationNode.setRelationshipType(RelationshipType.DEPENDENCY);
            relationManager.addBeRefersNode(twinningDefinition, relationNode);
            RelationNode refersRelationNode = new RelationNode();
            refersRelationNode.setId(twinningDefinition.getId());
            refersRelationNode.setCode(twinningDefinition.getCode());
            refersRelationNode.setModelType(twinningDefinition.getModelType());
            relationManager.addRefersNode(relationNode.alias(), refersRelationNode);

            LambdaQueryWrapper<BuilderRelation> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(BuilderRelation::getMainId, relationNode.getId());
            wrapper.eq(BuilderRelation::getReferId, twinningDefinition.getId());
            wrapper.eq(BuilderRelation::getRelationType, relationNode.getRelationshipType().name());
            BuilderRelation builderRelation = builderRelationService.getOne(wrapper);
            if (builderRelation == null) {
                builderRelation = new BuilderRelation();
                builderRelation.setId(IdUtil.fastUUID());
                builderRelation.setCreateTime(LocalDateTime.now());
            }
            builderRelation.setMainId(relationNode.getId());
            builderRelation.setMainCode(relationNode.getCode());
            builderRelation.setMainType(relationNode.getModelType().name());
            builderRelation.setReferId(twinningDefinition.getId());
            builderRelation.setReferCode(twinningDefinition.getCode());
            builderRelation.setReferType(twinningDefinition.getModelType().name());
            builderRelation.setRelationType(relationNode.getRelationshipType().name());
            builderRelation.setUpdateTime(LocalDateTime.now());
            builderRelationService.saveOrUpdate(builderRelation);
        }
        return null;
    }

    private APIResponse<Object> doRelationUnbind(DigitalThreadRequest request) {
        // 能力中心code
        Long projectCode = request.getProjectCode();
        // 数字线程code
        Long digitalThreadCode = request.getDigitalThreadCode();
        LambdaQueryWrapper<BuilderRelation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BuilderRelation::getMainId, digitalThreadCode + "");
        wrapper.eq(BuilderRelation::getMainType, ModelType.DigitalThread.name());
        wrapper.eq(BuilderRelation::getRelationType, RelationshipType.DEPENDENCY.name());
        wrapper.eq(BuilderRelation::getReferType, ModelType.DigitalTwin.name());
        List<BuilderRelation> relationList = builderRelationService.list(wrapper);
        // 遍历该数字线程关联的所有孪生体模型
        for (BuilderRelation relation : relationList) {
            TwinningDefinition twinningDefinition = (TwinningDefinition) twinningManager.getBuiltModelInAllScopesById(relation.getReferId());
            if (twinningDefinition == null) {
                log.error("数字模型关联的孪生体不存在！relation.getMainId:{}, relation.getReferId:{}", relation.getMainId(), relation.getReferId());
                continue;
            }
            RelationNode relationNode = new RelationNode();
            relationNode.setId(digitalThreadCode + "");
            relationNode.setCode(relation.getMainCode());
            relationNode.setModelType(ModelType.DigitalThread);
            relationManager.removeBeRefersNode(twinningDefinition, relationNode);
            RelationNode refersRelationNode = new RelationNode();
            refersRelationNode.setId(twinningDefinition.getId());
            refersRelationNode.setCode(twinningDefinition.getCode());
            refersRelationNode.setModelType(twinningDefinition.getModelType());
            relationManager.removeRefersNode(relationNode.alias(), refersRelationNode);
            builderRelationService.removeById(relation.getId());
        }
        return APIResponse.success();
    }

    private Httpclient httpclient() {
        Map<String, String> token = new HashMap<>();
        token.put("token", this.dolphinToken);
        return new Httpclient(token);
    }
}

