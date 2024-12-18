package com.zb.kl.busi.gateway.enums;

import com.zb.kl.busi.gateway.common.Const;
import com.zb.kl.busi.gateway.service.LoadService;
import com.zb.kl.busi.gateway.service.impl.TwinServiceByTwinCodeRoundRobinService;
import com.zb.kl.util.ApplicationContextBeanUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;


/**
 * 负载策略
 * key为MsgType,value为处理类
 * @description
 */
@AllArgsConstructor
@Getter
public enum LoadStrategyEnum {

    /**
     * 孪生体服务轮询策略
     */
    //TWIN_SERVICE_ROUND_ROBIN(Const.TWIN_SERVICE_ROUND_ROBIN, ApplicationContextBeanUtil.getBean(TwinServiceRoundRobinService.class)),

    /**
     * 通过twinCode调用孪生体服务轮询策略
     */
    TWIN_SERVICE_BY_TWIN_CODE_ROUND_ROBIN(Const.TWIN_SERVICE_BY_TWIN_CODE_ROUND_ROBIN, ApplicationContextBeanUtil.getBean(TwinServiceByTwinCodeRoundRobinService.class)),
    ;

    /**
     * 通过对象名称获取处理类
     * @param type
     * @return
     */
    public static LoadService getByType(String type){
        for (LoadStrategyEnum value : LoadStrategyEnum.values()) {
            if(value.getType().equals(type)){
                return value.getLoadService();
            }
        }
        //未命中时
        return null;
    }

    private final String type;

    private final LoadService loadService;
}
