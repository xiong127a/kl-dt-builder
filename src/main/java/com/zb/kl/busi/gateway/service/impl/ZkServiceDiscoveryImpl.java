package com.zb.kl.busi.gateway.service.impl;

import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.curator.framework.CuratorFramework;
import org.apache.curator.x.discovery.ServiceDiscovery;
import org.apache.curator.x.discovery.ServiceDiscoveryBuilder;
import org.apache.curator.x.discovery.ServiceInstance;
import org.omg.CORBA.ServiceDetail;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

/**
 * 服务发现 （Springboot 启动成功后 监听服务注册）
 */
@Slf4j
@Component
public class ZkServiceDiscoveryImpl implements ApplicationRunner {

    public static final String KL_DT_ENGINE = "kl-dt-engine";
    @Resource
    private CuratorFramework client;
    private ServiceDiscovery<ServiceDetail> serviceDiscovery;

    //engine所在服务器IP列表,使用set去重
    public static Set<String> engineIpSet = new HashSet<>();

    /**
     * 扫描服务间隔,单位:ms
     */
    private static int scanServiceTime = 5000;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        try {
            serviceDiscovery = ServiceDiscoveryBuilder.builder(ServiceDetail.class)
                    .client(client)
                    .basePath(KL_DT_ENGINE)
                    .build();
            serviceDiscovery.start();

            // 每隔几秒获取服务列表
            new Thread(() -> {
                while (true) {
                    try {
                        engineIpSet.clear();
                        Collection<ServiceInstance<ServiceDetail>> services = serviceDiscovery.queryForInstances(KL_DT_ENGINE);
                        for(ServiceInstance<ServiceDetail> service : services) {
                            String ip = service.getAddress();
                            Integer port = service.getPort();
                            engineIpSet.add(ip);
                        }
                        if(engineIpSet.size() > 0) {
                            //["192.168.6.86","192.168.6.104","192.168.6.87"]
                            log.info("注册的执行引擎服务IP地址engineIpSet={}", JSON.toJSON(engineIpSet));
                        }
                        //停顿后继续扫描
                        Thread.sleep(scanServiceTime);
                    }  catch (Exception e) {
                        log.error("扫描注册的engine服务发生中断,e={}", e);
                    }
                }
            }).start();
        } catch (Exception e) {
            log.error("ZkServiceDiscoveryImpl.run异常,e={}", e);
        }

    }

    /**
     * 查询存活的服务
     * @return
     */
    public Collection<ServiceInstance<ServiceDetail>> queryServices() {
        try {
            return serviceDiscovery.queryForInstances(KL_DT_ENGINE);
        } catch (Exception e) {
            log.error("查询存活的服务异常,e={}", e);
        }
        return null;
    }

}

