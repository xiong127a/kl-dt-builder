package com.zb.kl.busi.builder.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.busi.builder.entity.BuilderDataTable;
import com.zb.kl.busi.builder.manager.DataTableManager;
import com.zb.kl.busi.builder.mapper.BuilderDataTableMapper;
import com.zb.kl.busi.builder.service.IBuilderDataTableService;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.kldtmetadata.metadata.AspectDefinition;
import com.zb.kl.kldtmetadata.metadata.BaseModelDefinition;
import com.zb.kl.kldtmetadata.metadata.DataSchemaDefinition;
import com.zb.kl.kldtmetadata.metadata.DataTableDefinition;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import com.zb.kl.common.APIResponse;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

/**
 * <p>
 * builder_data_table 服务实现类
 * </p>
 *
 * @author qianyue
 * @since 2024-12-26 16:43:18
 */
@Slf4j
@Service
@Transactional
@Deprecated
public class BuilderDataTableServiceImpl extends ModelServiceImpl<BuilderDataTableMapper, BuilderDataTable> implements IBuilderDataTableService {

    @Autowired
    private  ObjectMapper objectMapper;

    @Resource
    private DataTableManager dataTableManager;

    @Override
    public APIResponse<List<BuilderDataTable>> getBuilderDataTableList(BuilderDataTable builderDataTable){
        APIResponse<List<BuilderDataTable>> response=new APIResponse<>();
        try{
            log.info("BuilderDataTableServiceImpl.getBuilderDataTableList,builder_data_table查询列表的请求参数为:{}",JSONObject.toJSONString(builderDataTable));
            List<BuilderDataTable> list=new ArrayList<>();
            if(ObjectUtil.isNotEmpty(builderDataTable)){
                Map<String, Object> map = objectMapper.convertValue(builderDataTable, new TypeReference<Map<String, Object>>() {
                });
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())).collect(Collectors.toMap(k -> StrUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                list = this.listByMap(columnMap);
                response=APIResponse.success(list);
            }
            log.info("BuilderDataTableServiceImpl.getBuilderDataTableList,builder_data_table查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("BuilderDataTableServiceImpl.getBuilderDataTableList,builder_data_table查询列表异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<BuilderDataTable> getBuilderDataTableDetailById(String id) {
        APIResponse<BuilderDataTable> response = new APIResponse<>();
        try {
            log.info("BuilderDataTableServiceImpl.getBuilderDataTableDetailById,builder_data_table的详情的请求参数id为:{}", id);
            BuilderDataTable builderDataTable = new BuilderDataTable();
            if (StrUtil.isNotBlank(id)) {
                builderDataTable=this.getById(id);
            }
            response = APIResponse.success(builderDataTable);
            log.info("BuilderDataTableServiceImpl.getBuilderDataTableDetailById,builder_data_table的详情的请求参数id为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("BuilderDataTableServiceImpl.getBuilderDataTableDetailById,builder_data_table的详情的请求异常,异常信息为:{}", e);
            response = APIResponse.failure(1, e.getMessage());
        }
        return response;
    }


    @Override
    public APIResponse saveOrUpdateBuilderDataTable(BuilderDataTable builderDataTable){
        APIResponse response=new APIResponse();
        try{
            log.info("BuilderDataTableServiceImpl.saveOrUpdateBuilderDataTable,builder_data_table新增或者修改的请求参数为:{}",JSONObject.toJSONString(builderDataTable));
            if(StrUtil.isNotBlank(builderDataTable.getId())){
                boolean flag = this.saveOrUpdate(builderDataTable);
                if(flag){
                    response= APIResponse.success(0,"更新成功!");
                }else {
                    response=APIResponse.failure(1,"更新失败!");
                }
            }else {
                boolean flag = this.saveOrUpdate(builderDataTable);
                if(flag){
                    response=APIResponse.success(0,"新增成功!");
                }else {
                    response=APIResponse.failure(1,"新增失败!");
                }
            }
            log.info("BuilderDataTableServiceImpl.saveOrUpdateBuilderDataTable,builder_data_table新增或者修改的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("BuilderDataTableServiceImpl.saveOrUpdateBuilderDataTable,builder_data_table新增或者修改的异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse deleteBuilderDataTable(String ids) {
        APIResponse response=new APIResponse();
        try{
            log.info("BuilderDataTableServiceImpl.deleteBuilderDataTable,builder_data_table删除的请求参数为:{}",ids);
            if(StrUtil.isNotBlank(ids)){
                List<String> idList = StrUtil.split(ids, ",");
                boolean flag = this.removeByIds(idList);
                if(flag){
                    response=APIResponse.success(0,"删除成功!");
                }else {
                    response=APIResponse.failure(1,"删除失败!");

                }
            }
            log.info("BuilderDataTableServiceImpl.deleteBuilderDataTable,builder_data_table删除的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("BuilderDataTableServiceImpl.deleteBuilderDataTable,builder_data_table删除异常:",e);
        }
        return response;
    }


    @Override
    protected APIResponse<Object> mainUpgrade(BaseModelDefinition definition) {
        return mainRelease(definition);
    }

    @Override
    protected APIResponse<Object> mainDeleteByCode(String code) {
        BaseModelDefinition baseModelDefinition = dataTableManager.getByCode(code);
        if (baseModelDefinition != null) {
            return mainDelete(baseModelDefinition.getId());
        } else {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "参数[code]错误：对应的数据表模型[dataTable]不存在！");
        }
    }

    @Override
    protected APIResponse<Object> mainDelete(String id) {
        BuilderDataTable builderDataSchema = this.getById(id);
        if (builderDataSchema == null) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "参数错误：对应的数据模型不存在！");
        }
        DataTableDefinition aspectDefinition = DataTableDefinition.from(builderDataSchema.getData());
        this.removeById(id);
        dataTableManager.remove(id);
        return APIResponse.success();
    }

    @Override
    protected boolean checkIfUpgrade(String definitionId) {
        return dataTableManager.get(definitionId) != null;
    }

    @Override
    protected APIResponse<Object> unreleaseReal(String id) {
        return null;
    }

    @Override
    protected Class<?> getDefinitionClass() {
        return DataTableDefinition.class;
    }

    @Override
    protected BaseModelDefinition toDefinitionObject(String text) {
        return DataTableDefinition.from(text);
    }

    @Override
    protected APIResponse<BaseModelDefinition> checkParentModel(BaseModelDefinition currDefinition) {
        return null;
    }

    @Override
    protected Object saveDefinitionObject(BaseModelDefinition currDefinition) {
        BuilderDataTable entity = this.getById(currDefinition.getId());
        if (entity == null) {
            entity = new BuilderDataTable();
            entity.setCreateTime(LocalDateTime.now());
        }
        entity.setId(currDefinition.getId());
        entity.setCode(currDefinition.getCode());
        entity.setName(currDefinition.getName());
        entity.setData(JSONObject.toJSONString(currDefinition));
        entity.setUpdateTime(LocalDateTime.now());
        return this.saveOrUpdate(entity);
    }

    @Override
    protected BaseModelDefinition buildFull(BaseModelDefinition currDefinition) {
        return currDefinition;
    }

    @Override
    protected void doManager(BaseModelDefinition definition) {
        dataTableManager.add(definition);
    }

    @Override
    protected void doRelationManager(BaseModelDefinition definition) {

    }

    @Override
    public BaseModelDefinition toDefinition(BuilderDataTable builderDataTable) {
        return DataSchemaDefinition.from(builderDataTable.getData());
    }

    @Override
    public List<BaseModelDefinition> listModelsAll() {
        return this.listModels();
    }

    @Override
    public List<BaseModelDefinition> listBuiltinModels() {
        return super.listBuiltinModels();
    }

    @Override
    public BaseModelDefinition getBuiltinModelById(String id) {
        return super.getBuiltinModelById(id);
    }

    @Override
    public List<BaseModelDefinition> listModels() {
        return new ArrayList<>(dataTableManager.values());
    }

    @Override
    public BaseModelDefinition getModelById(String id) {
        return dataTableManager.get(id);
    }

    @Override
    public BaseModelDefinition getModelByCode(String code) {
        return dataTableManager.getByCode(code);
    }

    @Override
    public BaseModelDefinition getAndBuildModelById(String id) {
        return super.getAndBuildModelById(id);
    }

    @Override
    public BaseModelDefinition getAndBuildModelByCode(String code) {
        return dataTableManager.getBuiltModelInAllScopesByCode(code);
    }

    @Override
    public List<BaseModelDefinition> listModelsByIds(List<String> ids) {
        List<BaseModelDefinition> list = new ArrayList<>();
        for (String id : ids) {
            BaseModelDefinition definition = dataTableManager.getBuiltModelInAllScopesById(id);
            if (definition != null) {
                list.add(definition);
            }
        }
        return list;
    }

    @Override
    public List<BaseModelDefinition> listModelsByCodes(List<String> codes) {
        return super.listModelsByCodes(codes);
    }
}