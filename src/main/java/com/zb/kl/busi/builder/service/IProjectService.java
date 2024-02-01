package com.zb.kl.busi.builder.service;


import com.zb.kl.busi.builder.vo.ProjectVo;
import com.zb.kl.busi.builder.vo.QueryProjectVo;
import com.zb.kl.busi.builder.vo.SaveProjectVo;
import com.zb.kl.common.PageInfo;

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
}
