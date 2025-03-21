package com.zb.kl.busi.builder.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.builder.entity.BuilderTwinning;
import com.zb.kl.common.APIResponse;


/**
 * <p>
 * 构建-孪生体 服务类
 * </p>
 *
 * @author qianyue
 * @since 2024-01-24 11:20:36
 */
public interface IBuilderTwinningService extends IService<BuilderTwinning> {

    /**
     * 孪生体服务测试发布
     * @param text 变生体模型定义和参数Json
     * @return 是否发布成功
     */
    APIResponse<Object> releaseTest(String text);

    /**
     * 根据父模型id查询该父模型下孪生体模型树JSON
     * @param pid 父模型id
     * @param center 能力中心id
     * @return 孪生体模型树JSON
     */
    JSONArray twinningTree(String pid, String center);

    /**
     * 根据父模型id查询该父模型下孪生体模型树JSON
     * @param pid 父模型id
     * @param originType 来源类型（0:内置、1:自定义、2:全部）
     * @param isChild 是否包含子节点
     * @return 孪生体模型树JSON
     */
    JSONArray twinningTree(String pid, int originType, boolean isChild);
}