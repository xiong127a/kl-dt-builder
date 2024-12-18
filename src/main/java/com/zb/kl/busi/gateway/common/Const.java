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
     * 直接调用孪生体
     * key=gateway:twinService:【能力中心id】_【twinCode】
     * hashKey=IP   value=【线程code】
     */
    public static final String GATEWAY_TWINSERVICE = "gateway:twinService:";

    /**
     * 记录孪生体所在节点IP
     */
    public static final String DIGITAL_TWIN = "DIGITAL:TWIN:";

}
