package com.zb.kl.busi.builder.service;

import com.alibaba.fastjson.JSONObject;

import java.util.List;

/**
 * 统计服务接口
 *
 * @author qianyue
 * @since 2024-03-04
 */
public interface IStatService {

    /**
     * 根据名字和孪生体模型id统计在线运行孪生体和在线运行服务
     * @param name 孪生体名字
     * @param ids 孪生体id集合
     * @return 在线运行孪生体和在线运行服务信息
     */
    JSONObject stat(String name, List<String> ids);
}
