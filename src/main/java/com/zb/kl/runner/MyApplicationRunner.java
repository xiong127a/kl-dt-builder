package com.zb.kl.runner;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.zb.kl.busi.builder.manager.TwinningManager;
import com.zb.kl.busi.builder.service.IBuilderRelationService;
import com.zb.kl.busi.builder.service.impl.BuilderAspectServiceImpl;
import com.zb.kl.busi.builder.service.impl.BuilderTwinningServiceImpl;
import com.zb.kl.busi.gateway.service.IDigitalTwinServiceService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.kldtcommons.entity.BuilderTwinning;
import com.zb.kl.kldtmetadata.metadata.TwinningDefinition;
import com.zb.kl.kldtmetadata.types.ModelType;
import com.zb.kl.kldtskeleton.parser.managers.InternalAspectManager;
import com.zb.kl.kldtskeleton.parser.managers.InternalDigitalSystemManager;
import com.zb.kl.kldtskeleton.parser.managers.InternalTwinningManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;

/**
 * 载入内置孪生体模型、数字模型
 *
 * @author qianyue
 * @since 2024-01-29
 */
@Slf4j
@Component
public class MyApplicationRunner implements ApplicationRunner {

    @Resource
    private TwinningManager twinningManager;
    @Resource
    private InternalTwinningManager internalTwinningManager;
    @Resource
    private InternalAspectManager internalAspectManager;
    @Resource
    private InternalDigitalSystemManager internalDigitalSystemManager;
    @Resource
    private BuilderTwinningServiceImpl twinningService;
    @Resource
    private BuilderAspectServiceImpl aspectService;
    @Resource
    private IBuilderRelationService relationService;
    @Resource
    private IDigitalTwinServiceService digitalTwinServiceService;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        runBuiltinModel();
        runRegainModel();
        runBuiltinTwinRelease();
    }

    /**
     * 内置孪生体模型、数字模型初始化
     */
    private void runBuiltinModel() {
//        twinningParser.init();
//        aspectParser.init();
//        digitalSystemParser.init();
        log.info("------- The built-in model initialization is complete! -------");
    }

    /**
     * 孪生体模型、数字模型重启恢复
     */
    private void runRegainModel() {
        int current = 1;
        int size = 100;
        aspectService.regain(current, size, null, true);
        twinningService.regain(current, size, null, true);
//        dataSchemaService.regain(current, size, null, true);
//        dataTableService.regain(current, size, null, true);
        log.info("------- Model regain completed! -------");
        relationService.regain();
        log.info("------- Relationship regain completed! -------");

        String s = "{\"code\":\"DT_test1_DT_wl\",\"createTime\":\"2024-12-19T15:39:08.528\",\"description\":\"\",\"entityReferences\":{\"lineages\":[],\"references\":[]},\"events\":[],\"fields\":[],\"id\":\"0c40da1d344146cebcaab922b8667dc5\",\"modelType\":\"DataTable\",\"name\":\"数据表测试1\",\"originType\":\"UserDef\",\"properties\":[{\"code\":\"Attr_test1\",\"createTime\":\"2024-12-19T15:39:08.528\",\"dataType\":\"JSON\",\"description\":\"\",\"extraInfos\":{},\"isEntityKey\":false,\"isLocalOnly\":false,\"isLogged\":false,\"isPersistent\":false,\"isPrivate\":false,\"isReadOnly\":false,\"name\":\"测试1\",\"order\":0,\"updateTime\":\"2024-12-19T15:39:08.528\"},{\"code\":\"Attr_t2\",\"createTime\":\"2024-12-19T15:39:08.528\",\"dataType\":\"Array\",\"description\":\"\",\"extraInfos\":{},\"isEntityKey\":false,\"isLocalOnly\":false,\"isLogged\":false,\"isPersistent\":false,\"isPrivate\":false,\"isReadOnly\":false,\"name\":\"t2\",\"order\":1,\"updateTime\":\"2024-12-19T15:39:08.528\"},{\"code\":\"Attr_test\",\"createTime\":\"2024-12-19T15:39:08.528\",\"dataType\":\"String\",\"description\":\"\",\"extraInfos\":{},\"isEntityKey\":false,\"isLocalOnly\":false,\"isLogged\":false,\"isPersistent\":false,\"isPrivate\":false,\"isReadOnly\":false,\"name\":\"test\",\"order\":2,\"updateTime\":\"2024-12-19T15:39:08.528\"}],\"serviceImplementations\":[],\"services\":[],\"subscriptions\":[],\"updateTime\":\"2024-12-19T15:39:08.528\"}";
    }

    /**
     * 将内置孪生体模型保存到IGNITE并发布
     */
    private void runBuiltinTwinRelease() {
        JSONArray array = twinningService.twinningTree(ModelType.DigitalTwin.name(), 0, true);
        runBuiltinTwinRelease2(array);
        log.info("------- The built-in twinning release completed! -------");
    }

    private void runBuiltinTwinRelease2(JSONArray array) {
        for (int i = 0; i < array.size(); i++) {
            JSONObject eleObj = array.getJSONObject(i);
            String code = eleObj.getString("code");
            BuilderTwinning twinning = twinningService.getById(code);
            if (twinning == null) {
                TwinningDefinition definition = internalTwinningManager.get(code);
                APIResponse<Object> releaseResp = twinningService.release(JSONArray.toJSONString(definition));
                if (ResponseCode.SUCCESS.getCode().equals(releaseResp.getCode())) {
                    digitalTwinServiceService.initTwinServiceByTwinCode(definition.getCode());
                }
                log.info("======== 内置孪生体发布 ======== >>>>>> " + definition.getCode());
            }
            JSONArray childrenArr = eleObj.getJSONArray("children");
            if (childrenArr != null && !childrenArr.isEmpty()) {
                runBuiltinTwinRelease2(childrenArr);
            }
        }
    }
}
