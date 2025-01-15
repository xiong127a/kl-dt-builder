package com.zb.kl.busi.builder.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.builder.entity.BuilderDataSchema;
import com.zb.kl.busi.builder.vo.BuilderDataSchemaVo;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;

import java.util.List;


/**
 * <p>
 * builder_data_schema 服务类
 * </p>
 *
 * @author qianyue
 * @since 2024-09-24 18:00:33
 */
@Deprecated
public interface IBuilderDataSchemaService extends IService<BuilderDataSchema> {

    /**
     * 按条件查询列表
     * @param builderDataSchema 查询的数据的字段名和字段值
     * @return
     */
    APIResponse<List<BuilderDataSchema>> getBuilderDataSchemaList(BuilderDataSchema builderDataSchema);

    /**
     * 根据id查询详情
     * @param id 主键id
     * @return
     */
    APIResponse<BuilderDataSchema> getBuilderDataSchemaDetailById(String id);

    /**
     * 新增或者更新
     * @param builderDataSchema 需要处理的对象
     * @return
     */
    APIResponse saveOrUpdateBuilderDataSchema(BuilderDataSchema builderDataSchema);

    /**
     * 按条件进行删除
     * @param ids 主键id,多个之间用逗号分隔
     * @return
     */
    APIResponse deleteBuilderDataSchema(String ids);

    
}