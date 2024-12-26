package com.zb.kl.busi.gateway.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.zb.kl.busi.gateway.common.Const;
import com.zb.kl.busi.gateway.service.IDigitalTwinServiceService;
import com.zb.kl.kldtskeleton.utils.IgniteCacheAble;
import lombok.extern.slf4j.Slf4j;
import org.apache.curator.framework.CuratorFramework;
import org.apache.curator.x.discovery.ServiceDiscovery;
import org.apache.curator.x.discovery.ServiceDiscoveryBuilder;
import org.apache.curator.x.discovery.ServiceInstance;
import org.omg.CORBA.ServiceDetail;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;

/**
 * 服务发现 （Springboot 启动成功后 监听服务注册）
 */
@Slf4j
@Component
public class ZkServiceDiscoveryImpl implements ApplicationRunner {

    public static final String KL_DT_ENGINE = "kl-dt-engine";
    @Resource
    private CuratorFramework client;
    @Resource
    private IgniteCacheAble igniteCacheAble;
    @Resource
    private IDigitalTwinServiceService digitalTwinServiceService;
    private ServiceDiscovery<ServiceDetail> serviceDiscovery;
    @Value("${engine.allEngineIps}")
    private String allEngineIps;
    //注册的engine服务IP列表,使用set去重
    public static Set<String> registeredEngineIpSet = new HashSet<>();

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
                        registeredEngineIpSet.clear();
                        Collection<ServiceInstance<ServiceDetail>> services = serviceDiscovery.queryForInstances(KL_DT_ENGINE);
                        for(ServiceInstance<ServiceDetail> service : services) {
                            String ip = service.getAddress();
                            Integer port = service.getPort();
                            registeredEngineIpSet.add(ip);
                        }
                        if(registeredEngineIpSet.size() > 0) {
                            //["192.168.6.86","192.168.6.104","192.168.6.87"]
                            log.info("注册的执行引擎服务IP地址engineIpSet={}", JSON.toJSON(registeredEngineIpSet));
                        }else{
                            log.info("没有注册的执行引擎服务,请检查engine服务是否正常");
                        }

                        if (StrUtil.isNotEmpty(allEngineIps)){
                            List<String> allEngineIpList = List.of(allEngineIps.split(","));
                            //engine数量减少：即当前注册的engine服务有下线的
                            if (registeredEngineIpSet.size() < allEngineIpList.size()){
                                log.info("等待1分钟再检测是否有下线,减少因导致的的故障迁移,计时开始");
                                //Thread.sleep(60000);
                                Thread.sleep(6000);
                                log.info("等待1分钟再检测是否有下线,减少因导致的的故障迁移,计时结束");
                                //如果注册的引擎服务节点数小于正常的引擎数,则进行故障迁移,将非正常节点的孪生体服务转移到其它节点
                                if (registeredEngineIpSet.size() < allEngineIpList.size() && allEngineIpList.containsAll(registeredEngineIpSet)) {
                                    //找出registeredEngineIpSet中缺少哪些IP,将非正常节点的孪生体服务转移到其它节点
                                    Set<String> failureEngineIps = new HashSet<>(allEngineIpList);
                                    failureEngineIps.removeAll(registeredEngineIpSet);
                                    //进行故障恢复
                                    this.failureRecovery(failureEngineIps);
                                }
                            }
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
     * 进行故障恢复，将离线的engine节点孪生体服务转移到其它节点
     * @param failureEngineIps
     */
    private void failureRecovery(Set<String> failureEngineIps) {
        log.info("注册的engine服务节点数小于正常engine服务节点数,进行engine服务转移,离线的engine节点={}", JSON.toJSON(failureEngineIps));
        try {
            Map<Integer, Map> digitalTwinInstancePlan = igniteCacheAble.getHashEntries(Const.DIGITAL_TWIN_INSTANCE_PLAN);
            //取数字最大的版本号
            Integer versionNum = Collections.max(digitalTwinInstancePlan.keySet());
            //当前版本的拓扑计划
            Map<String, Set<String>> digitalTwinInstanceMapOld = igniteCacheAble.getHashValue(Const.DIGITAL_TWIN_INSTANCE_PLAN, versionNum);
            //版本号+1后的拓扑计划
            Map<String, Set<String>> digitalTwinInstanceMapNew = new HashMap<>(digitalTwinInstanceMapOld);
            //备份旧的拓扑计划,移除了离线的engine节点
            //igniteCacheAble.addHashValue(Const.DIGITAL_TWIN_INSTANCE_PLAN+"_bak", versionNum, digitalTwinInstanceMapOld);
            //进行故障转移标志,防止节点未恢复一直故障转移,engine有节点下线后只转移一次
            boolean failureRecoveryFlag = false;
            for (String failureEngineIp : failureEngineIps) {
                if (digitalTwinInstanceMapNew.containsKey(failureEngineIp)){
                    //将离线的engine节点从拓扑计划删除
                    digitalTwinInstanceMapNew.remove(failureEngineIp);
                    failureRecoveryFlag = true;
                }
            }
            if (!failureRecoveryFlag){
                return;
            }
            //更新现有的拓扑计划，版本号+1
            igniteCacheAble.addHashValue(Const.DIGITAL_TWIN_INSTANCE_PLAN, versionNum+1, digitalTwinInstanceMapNew);
            //删除旧的拓扑计划
            igniteCacheAble.hashDel(Const.DIGITAL_TWIN_INSTANCE_PLAN, versionNum);

            //TODO 进行孪生体迁移,测试用，后面需要改为engine通过事件监听自己初始化
            for (String failureEngineIp : failureEngineIps) {
                if (CollUtil.isNotEmpty(digitalTwinInstancePlan)) {
                    if (digitalTwinInstanceMapOld.containsKey(failureEngineIp)) {
                        //需要转移的孪生体,将这些孪生体重新初始化到其它节点
                        Set<String> twinCodeSet = digitalTwinInstanceMapOld.get(failureEngineIp);
                        if (CollUtil.isNotEmpty(twinCodeSet)){
                            for (String twinCode : twinCodeSet) {
                                digitalTwinServiceService.initTwinServiceByTwinCode(twinCode);
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error("failureRecovery异常,e={}", e);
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

