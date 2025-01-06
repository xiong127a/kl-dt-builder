package com.zb.kl.busi.gateway.service.impl;

import cn.hutool.core.collection.CollUtil;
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
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * 服务发现 （Springboot 启动成功后 监听服务注册）
 */
@Slf4j
@Component
public class ZkServiceDiscoveryImpl implements ApplicationRunner {

    //engine往zk注册的命名空间
    public static final String KL_DT_ENGINE = "kl-dt-engine";
    @Resource
    private CuratorFramework client;
    @Resource
    private IgniteCacheAble igniteCacheAble;
    @Resource
    private IDigitalTwinServiceService digitalTwinServiceService;
    private ServiceDiscovery<ServiceDetail> serviceDiscovery;
    //全量的在线engine节点,用于判断是否发生engine节点下线,builder启动3分钟后扫描的engine节点,扫描时只新增不移除,只有故障转移时才会移除
    private Set<String> allEngineIpSet = new HashSet<>();
    //注册的engine服务IP列表,每5s扫描一次,使用set去重
    public static Set<String> registeredEngineIpSet = new HashSet<>();
    //上一次注册的engine服务IP列表,用于判断是否增加engine节点
    private Set<String> previousRegisteredEngineIpSet = new HashSet<>();

    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

    /**
     * 扫描服务间隔,单位:s
     */
    private static int scanServiceTime = 5;

    @Override
    public void run(ApplicationArguments args) {
        try {
            serviceDiscovery = ServiceDiscoveryBuilder.builder(ServiceDetail.class)
                    .client(client)
                    .basePath(KL_DT_ENGINE)
                    .build();
            serviceDiscovery.start();

            // 每隔几秒获取服务列表
            scheduler.scheduleAtFixedRate(() -> {
                try {
                    //获取已注册的engine节点
                    getRegisteredEngines();
                    if(CollUtil.isNotEmpty(registeredEngineIpSet)) {
                        //["192.168.6.86","192.168.6.104","192.168.6.87"]
                        log.info("注册的执行引擎服务IP地址engineIpSet={}", JSON.toJSON(registeredEngineIpSet));
                    }else{
                        log.info("没有注册的执行引擎服务,请检查engine服务是否正常");
                        //进行下一次循环
                        return;
                    }
                }  catch (Exception e) {
                    log.error("扫描注册的engine服务发生中断,e={}", e);
                }
            }, 0, scanServiceTime, TimeUnit.SECONDS);

            /**
             * 检测是否进行故障转移任务
             * 服务启动5分钟后开始扫描，每10s扫描一次（启动3分钟后认为所有engine节点都已启动完毕）
             */
            scheduler.scheduleAtFixedRate(() -> {
                try {
                    /**
                     * engine节点增加：负载均衡
                     */
                    this.loadBalance();

                    /**
                     * engine节点减少：故障转移
                     */
                    this.failOver();
                } catch (Exception e) {
                    log.error("故障转移扫描任务异常,e={}", e);
                }
            }, 60, 10, TimeUnit.SECONDS);
            //TODO 记得放开
            //}, 300, 10, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.error("ZkServiceDiscoveryImpl.run异常,e={}", e);
        }
    }

    /**
     * engine节点减少：故障转移
     */
    private void failOver() {
        try {
            //没有engine在线时不进行故障转移
            if (CollUtil.isEmpty(registeredEngineIpSet) || CollUtil.isEmpty(allEngineIpSet)){
                return;
            }
            //engine数量减少：即当前注册的engine服务有下线时,才判断是否要故障转移
            if (registeredEngineIpSet.size() < allEngineIpSet.size()){
                //TODO 此处测试，先暂时时间小些，记得放开
                long sleepTime = 6000;
                //long sleepTime = 180000;
                log.info("注册的engine服务节点数小于正常engine服务节点数,等待3分后再进行故障转移,以排除engine重启,注册的engine节点={},所有的engine节点={}", JSON.toJSON(registeredEngineIpSet), JSON.toJSON(allEngineIpSet));
                Thread.sleep(sleepTime);
                //重新获取已注册的engine节点
                getRegisteredEngines();
                if (CollUtil.isNotEmpty(registeredEngineIpSet) && CollUtil.isNotEmpty(allEngineIpSet)
                        && registeredEngineIpSet.size() < allEngineIpSet.size()) {
                    log.info("等待{}ms后注册的engine服务节点数小于正常engine服务节点数,进行engine服务转移,注册的engine节点={},所有的engine节点={}", sleepTime, JSON.toJSON(registeredEngineIpSet), JSON.toJSON(allEngineIpSet));
                    //failureEngineIps:下线的engine节点
                    Set<String> failureEngineIps = new HashSet<>(allEngineIpSet);
                    failureEngineIps.removeAll(registeredEngineIpSet);
                    //进行故障转移
                    this.doFailureOver(failureEngineIps);
                    //故障转移完后将下线的engine节点从全量engine节点中移除,下次就不会再进行转移
                    allEngineIpSet.removeAll(failureEngineIps);
                }
            }
        } catch (Exception e) {
            log.error("failOver故障转移异常,e={}", e);
        }
    }

    /**
     * engine节点增加：负载均衡
     */
    private void loadBalance() {
        try {
            //当前注册的engine节点有新增且大于上次注册的节点时,才进行负载均衡
            if (CollUtil.isNotEmpty(previousRegisteredEngineIpSet) && registeredEngineIpSet.size() > previousRegisteredEngineIpSet.size()){
                //newEngineIps:新上线的engine节点
                Set<String> newEngineIps = new HashSet<>(registeredEngineIpSet);
                newEngineIps.removeAll(previousRegisteredEngineIpSet);
                //进行负载均衡
                this.doLoadBalance(newEngineIps);
            }
            // 更新previousRegisteredEngineIpSet为当前的registeredEngineIpSet
            previousRegisteredEngineIpSet = new HashSet<>(registeredEngineIpSet);
        } catch (Exception e) {
            log.error("loadBalance负载均衡异常,e={}", e);
        }
    }

    /**
     * 获取已注册的engine节点
     */
    public void getRegisteredEngines() {
        try {
            //每次扫描时都清空,只记录当前注册的engine节点
            registeredEngineIpSet.clear();
            Collection<ServiceInstance<ServiceDetail>> services = serviceDiscovery.queryForInstances(KL_DT_ENGINE);
            for(ServiceInstance<ServiceDetail> service : services) {
                String ip = service.getAddress();
                Integer port = service.getPort();
                registeredEngineIpSet.add(ip);
                //全量的engine节点,它每次扫描只会新增,只有在故障转移完后才会移除
                allEngineIpSet.add(ip);
            }
        } catch (Exception e) {
            log.error("getRegisteredEnginds异常,e={}", e);
        }
    }

    /**
     * 进行故障恢复，将离线的engine节点孪生体服务转移到其它节点
     * @param failureEngineIps
     */
    public void doFailureOver(Set<String> failureEngineIps) {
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
     * 进行负载均衡
     * @param newEngineIpSet
     */
    public void doLoadBalance(Set<String> newEngineIpSet) {
        log.info("注册的engine服务节点数大于上次扫描的节点数,进行engine服务负载均衡,增加的engine节点={}", JSON.toJSON(newEngineIpSet));
        try {
            Map<Integer, Map> digitalTwinInstancePlan = igniteCacheAble.getHashEntries(Const.DIGITAL_TWIN_INSTANCE_PLAN);
            //取数字最大的版本号
            Integer versionNum = Collections.max(digitalTwinInstancePlan.keySet());
            //当前版本的拓扑计划
            Map<String, Set<String>> digitalTwinInstanceMapOld = igniteCacheAble.getHashValue(Const.DIGITAL_TWIN_INSTANCE_PLAN, versionNum);
            //版本号+1后的拓扑计划
            Map<String, Set<String>> digitalTwinInstanceMapNew = new HashMap<>(digitalTwinInstanceMapOld);

            // 获取所有现有的value
            List<String> allValues = new ArrayList<>();
            for (Set<String> values : digitalTwinInstanceMapNew.values()) {
                allValues.addAll(values);
            }

            Set<String> allNodesSet = new HashSet<>();
            allNodesSet.addAll(digitalTwinInstanceMapOld.keySet());
            allNodesSet.addAll(newEngineIpSet);

            // 清空原有map
            digitalTwinInstanceMapNew.clear();

            // 计算每个节点应该分配的value数量
            int numberOfNodes = digitalTwinInstanceMapNew.size() + newEngineIpSet.size();
            int valuesPerNode = allValues.size() / numberOfNodes;
            int remainder = allValues.size() % numberOfNodes;

            // 分配value到每个现有节点
            Iterator<String> valueIterator = allValues.iterator();
            for (String node : allNodesSet) {
                Set<String> nodeValues = new HashSet<>();
                for (int i = 0; i < valuesPerNode; i++) {
                    if (valueIterator.hasNext()) {
                        nodeValues.add(valueIterator.next());
                        //去除已添加的孪生体
                        valueIterator.remove();
                    }
                }
                digitalTwinInstanceMapNew.put(node, nodeValues);
            }

            // 分配value到每个新节点
            List<String> newNodeList = new ArrayList<>(newEngineIpSet);
            int newNodeIndex = 0;
            while (remainder > 0) {
                String newNode = newNodeList.get(newNodeIndex);
                Set<String> newNodeValues = digitalTwinInstanceMapNew.getOrDefault(newNode, new HashSet<>());
                if (valueIterator.hasNext()) {
                    newNodeValues.add(valueIterator.next());
                    digitalTwinInstanceMapNew.put(newNode, newNodeValues);
                    remainder--;
                }
                //不够均分时，多余的孪生体遍历新节点放
                newNodeIndex = (newNodeIndex + 1) % newNodeList.size();
            }

            //更新现有的拓扑计划，版本号+1
            igniteCacheAble.addHashValue(Const.DIGITAL_TWIN_INSTANCE_PLAN, versionNum+1, digitalTwinInstanceMapNew);
            //删除旧的拓扑计划
            igniteCacheAble.hashDel(Const.DIGITAL_TWIN_INSTANCE_PLAN, versionNum);

            //TODO 进行新节点孪生体初始化,测试用，后面需要改为engine通过事件监听自己初始化
            for (String newEngineIp : newEngineIpSet) {
                if (CollUtil.isNotEmpty(digitalTwinInstancePlan)) {
                    if (digitalTwinInstanceMapOld.containsKey(newEngineIp)) {
                        //需要转移的孪生体,将这些孪生体重新初始化到其它节点
                        Set<String> twinCodeSet = digitalTwinInstanceMapOld.get(newEngineIp);
                        if (CollUtil.isNotEmpty(twinCodeSet)){
                            for (String twinCode : twinCodeSet) {
                                digitalTwinServiceService.initTwinServiceByTwinCode(twinCode);
                            }
                        }
                    }
                }
            }
        }catch (Exception e){
            log.error("doLoadBalance异常,e={}", e);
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

