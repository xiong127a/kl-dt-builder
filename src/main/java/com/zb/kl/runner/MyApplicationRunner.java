package com.zb.kl.runner;

import com.zb.kl.busi.builder.service.IBuilderDataSchemaService;
import com.zb.kl.busi.builder.service.IBuilderRelationService;
import com.zb.kl.busi.builder.service.impl.BuilderAspectServiceImpl;
import com.zb.kl.busi.builder.service.impl.BuilderDataSchemaServiceImpl;
import com.zb.kl.busi.builder.service.impl.BuilderTwinningServiceImpl;
import com.zb.kl.kldtskeleton.parser.managers.InternalAspectManager;
import com.zb.kl.kldtskeleton.parser.managers.InternalDigitalSystemManager;
import com.zb.kl.kldtskeleton.parser.managers.InternalTwinningManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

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
    private BuilderDataSchemaServiceImpl dataSchemaService;
    @Resource
    private IBuilderRelationService relationService;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        runBuiltinModel();
        runRegainModel();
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
        dataSchemaService.regain(current, size, null, true);
        log.info("------- Model regain completed! -------");
        relationService.regain();
        log.info("------- Relationship regain completed! -------");
    }
}
