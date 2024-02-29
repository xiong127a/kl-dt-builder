package com.zb.kl.busi.builder.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.builder.entity.InstanceTwin;
import com.zb.kl.busi.builder.vo.InstanceTwinCountVo;
import com.zb.kl.common.PageInfo;

/**
 * <p>
 * 构建-数字模型 服务类
 * </p>
 *
 * @author guoxinchao
 * @since 2024-01-26 16:57:49
 */
public interface IInstanceTwinService extends IService<InstanceTwin> {

    /**
     * 分页查询
     *
     * @param pageNo 当前页数
     * @param pageSize 分页大小
     * @param twinId 孪生体定义id
     * @param name 孪生体名称
     * @return 孪生体实例列表
     */
    PageInfo<InstanceTwin> findPage(Integer pageNo, Integer pageSize, String twinId, String name);

    /**
     * 分页查询
     *
     * @param instanceTwin 孪生体实体
     */
    void saveInstanceTwin(InstanceTwin instanceTwin);

    /**
     * 孪生体数量请求参数
     * @param instanceTwinCountVo 孪生体数量请求参数
     * @return 孪生体实体数量
     */
    Long instanceTwinCount(InstanceTwinCountVo instanceTwinCountVo);
}
