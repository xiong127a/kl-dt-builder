package com.zb.kl.listener;

import com.zb.kl.busi.builder.service.IDigitalSystemPathService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

/**
 * @author: guo hao
 * @date: 2024/2/2 16:43
 * @description: application started event listener
 */
@Slf4j
@Component
@RequiredArgsConstructor
@Deprecated
public class ApplicationStartedEventListener implements ApplicationListener<ApplicationStartedEvent> {

    private final IDigitalSystemPathService digitalSystemPathService;

    @Override
    public void onApplicationEvent(@NotNull ApplicationStartedEvent event) {
        log.info("resolving digital-system-definition");

        this.digitalSystemPathService.resolver("");
    }
}
