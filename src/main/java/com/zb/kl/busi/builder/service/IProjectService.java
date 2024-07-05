package com.zb.kl.busi.builder.service;


import com.zb.kl.busi.builder.vo.ProjectVo;
import com.zb.kl.busi.builder.vo.QueryProjectVo;
import com.zb.kl.busi.builder.vo.SaveProjectVo;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author: gxc
 * @date: 2024/1/30 17:29
 * @description: 项目执行器 service
 */
public interface IProjectService {

    /**
     * 项目分页查询
     * @param queryProjectVo 查询条件
     * @return 项目列表
     */
    PageInfo<ProjectVo> findProjectPage(QueryProjectVo queryProjectVo);

    /**
     * 项目保存
     * @param projectVo 保存项目对象
     */
    void saveProject(SaveProjectVo projectVo);

    /**
     * 更新项目
     * @param projectVo 要更新的项目对象
     */
    APIResponse<Object> updateProject(SaveProjectVo projectVo);

    /**
     * 根据 ids 获取能力中心简介列表
     * @param ids
     * @return
     */
    Object listAbilityCenterByIds(Set<Long> ids);

    /**
     * 删除项目
     */
    void deleteProject(String id);

    /**
     * 实例统计
     * @param abilityCenterCodes
     * @param start
     * @param end
     * @return
     */
    Object instanceStatistics(Long[] abilityCenterCodes, String start, String end);
}
