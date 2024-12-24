package com.zb.kl.busi.gateway.common;

/**
 * 常量类
 */
public class Const {

    //接口调用方式
    public static final String REQUEST_TYPE_POST = "POST";
    public static final String REQUEST_TYPE_GET = "GET";

    /**
     * 通过twinCode调用孪生体服务轮询策略
     */
    public static final String TWIN_SERVICE_BY_TWIN_CODE_ROUND_ROBIN = "twinServiceByTwinCodeRoundRobin";

    /**
     *  数字线程中执行孪生体
     *  key=gateway:twinIp:【能力中心id】_【线程code】
     *  gateway:twinIp:12771259453344_1549904591648
     * 	hashKey=twinId   value=IP
     */
    public static final String GATEWAY_TWINIP = "gateway:twinIp:";

    /**
     * 记录孪生体所在节点IP，DIGITAL:TWIN:【twinCode】
     * key：DIGITAL:TWIN:DT_approachTower
     * hashKey：192.168.6.104
     * hashValue：3
     */
    public static final String DIGITAL_TWIN = "DIGITAL:TWIN:";

    /**
     * 孪生体实例分布信息
     * key：digitalTwinInstancePlan
     * hashKey：1 //版本号，从1开始累加
     * hashValue：{"192.168.6.104":["twinCode_1","twinCode_2"],"192.168.6.87":["twinCode_3","twinCode_4","twinCode_5"],"192.168.6.86":["twinCode_6","twinCode_7"]}
     */
    public static final String DIGITAL_TWIN_INSTANCE_PLAN = "digitalTwinInstancePlan";

}
