package com.zb.kl.busi.builder.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.builder.entity.BuilderDataTable;
import com.zb.kl.busi.builder.vo.BuilderDataTableVo;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;

import java.util.List;


/**
 * <p>
 * builder_data_table 服务类
 * </p>
 *
 * @author qianyue
 * @since 2024-12-26 16:43:18
 */
@Deprecated
public interface IBuilderDataTableService extends IService<BuilderDataTable> {


    /**
     * 按条件查询列表
     * @param builderDataTable 查询的数据的字段名和字段值
     * @return
     */
    APIResponse<List<BuilderDataTable>> getBuilderDataTableList(BuilderDataTable builderDataTable);

    /**
     * 根据id查询详情
     * @param id 主键id
     * @return
     */
    APIResponse<BuilderDataTable> getBuilderDataTableDetailById(String id);

    /**
     * 新增或者更新
     * @param builderDataTable 需要处理的对象
     * @return
     */
    APIResponse saveOrUpdateBuilderDataTable(BuilderDataTable builderDataTable);

    /**
     * 按条件进行删除
     * @param ids 主键id,多个之间用逗号分隔
     * @return
     */
    APIResponse deleteBuilderDataTable(String ids);

    
}