package com.zb.kl.busi.builder.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.busi.builder.entity.BuilderDataSchema;
import com.zb.kl.busi.builder.manager.DataSchemaManager;
import com.zb.kl.busi.builder.mapper.BuilderDataSchemaMapper;
import com.zb.kl.busi.builder.service.IBuilderDataSchemaService;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.kldtmetadata.metadata.AspectDefinition;
import com.zb.kl.kldtmetadata.metadata.BaseModelDefinition;
import com.zb.kl.kldtmetadata.metadata.DataSchemaDefinition;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import com.zb.kl.common.APIResponse;
import org.springframework.transaction.annotation.Transactional;

/**
 * <p>
 * builder_data_schema 服务实现类
 * </p>
 *
 * @author qianyue
 * @since 2024-09-24 18:00:33
 */
@Slf4j
@Service
@Transactional
@Deprecated
public class BuilderDataSchemaServiceImpl extends ModelServiceImpl<BuilderDataSchemaMapper, BuilderDataSchema> implements IBuilderDataSchemaService {

    @Autowired
    private  ObjectMapper objectMapper;
    @Resource
    private DataSchemaManager dataSchemaManager;

    @Override
    public APIResponse<List<BuilderDataSchema>> getBuilderDataSchemaList(BuilderDataSchema builderDataSchema){
        APIResponse<List<BuilderDataSchema>> response=new APIResponse<>();
        try{
            log.info("BuilderDataSchemaServiceImpl.getBuilderDataSchemaList,builder_data_schema查询列表的请求参数为:{}",JSONObject.toJSONString(builderDataSchema));
            List<BuilderDataSchema> list=new ArrayList<>();
            if(ObjectUtil.isNotEmpty(builderDataSchema)){
                Map<String, Object> map = objectMapper.convertValue(builderDataSchema, new TypeReference<Map<String, Object>>() {
                });
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())).collect(Collectors.toMap(k -> StrUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                list = this.listByMap(columnMap);
                response=APIResponse.success(list);
            }
            log.info("BuilderDataSchemaServiceImpl.getBuilderDataSchemaList,builder_data_schema查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("BuilderDataSchemaServiceImpl.getBuilderDataSchemaList,builder_data_schema查询列表异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<BuilderDataSchema> getBuilderDataSchemaDetailById(String id) {
        APIResponse<BuilderDataSchema> response = new APIResponse<>();
        try {
            log.info("BuilderDataSchemaServiceImpl.getBuilderDataSchemaDetailById,builder_data_schema的详情的请求参数id为:{}", id);
            BuilderDataSchema builderDataSchema = new BuilderDataSchema();
            if (StrUtil.isNotBlank(id)) {
                builderDataSchema=this.getById(id);
            }
            response = APIResponse.success(builderDataSchema);
            log.info("BuilderDataSchemaServiceImpl.getBuilderDataSchemaDetailById,builder_data_schema的详情的请求参数id为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("BuilderDataSchemaServiceImpl.getBuilderDataSchemaDetailById,builder_data_schema的详情的请求异常,异常信息为:{}", e);
            response = APIResponse.failure(1, e.getMessage());
        }
        return response;
    }


    @Override
    public APIResponse saveOrUpdateBuilderDataSchema(BuilderDataSchema builderDataSchema){
        APIResponse response=new APIResponse();
        try{
            log.info("BuilderDataSchemaServiceImpl.saveOrUpdateBuilderDataSchema,builder_data_schema新增或者修改的请求参数为:{}",JSONObject.toJSONString(builderDataSchema));
            if(StrUtil.isNotBlank(builderDataSchema.getId())){
                boolean flag = this.saveOrUpdate(builderDataSchema);
                if(flag){
                    response= APIResponse.success(0,"更新成功!");
                }else {
                    response=APIResponse.failure(1,"更新失败!");
                }
            }else {
                boolean flag = this.saveOrUpdate(builderDataSchema);
                if(flag){
                    response=APIResponse.success(0,"新增成功!");
                }else {
                    response=APIResponse.failure(1,"新增失败!");
                }
            }
            log.info("BuilderDataSchemaServiceImpl.saveOrUpdateBuilderDataSchema,builder_data_schema新增或者修改的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("BuilderDataSchemaServiceImpl.saveOrUpdateBuilderDataSchema,builder_data_schema新增或者修改的异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse deleteBuilderDataSchema(String ids) {
        APIResponse response=new APIResponse();
        try{
            log.info("BuilderDataSchemaServiceImpl.deleteBuilderDataSchema,builder_data_schema删除的请求参数为:{}",ids);
            if(StrUtil.isNotBlank(ids)){
                List<String> idList = StrUtil.split(ids, ",");
                boolean flag = this.removeByIds(idList);
                if(flag){
                    response=APIResponse.success(0,"删除成功!");
                }else {
                    response=APIResponse.failure(1,"删除失败!");

                }
            }
            log.info("BuilderDataSchemaServiceImpl.deleteBuilderDataSchema,builder_data_schema删除的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("BuilderDataSchemaServiceImpl.deleteBuilderDataSchema,builder_data_schema删除异常:",e);
        }
        return response;
    }


    @Override
    protected APIResponse<Object> mainUpgrade(BaseModelDefinition definition) {
        return mainRelease(definition);
    }

    @Override
    protected APIResponse<Object> mainDeleteByCode(String code) {
        BaseModelDefinition baseModelDefinition = dataSchemaManager.getByCode(code);
        if (baseModelDefinition != null) {
            return mainDelete(baseModelDefinition.getId());
        } else {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "参数[code]错误：对应的数据模型[dataSchema]不存在！");
        }
    }

    @Override
    protected APIResponse<Object> mainDelete(String id) {
        BuilderDataSchema builderDataSchema = this.getById(id);
        if (builderDataSchema == null) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "参数错误：对应的数据模型不存在！");
        }
        DataSchemaDefinition aspectDefinition = DataSchemaDefinition.from(builderDataSchema.getData());
        this.removeById(id);
        dataSchemaManager.remove(id);
        return APIResponse.success();
    }

    @Override
    protected boolean checkIfUpgrade(String definitionId) {
        return dataSchemaManager.get(definitionId) != null;
    }

    @Override
    protected APIResponse<Object> unreleaseReal(String id) {
        return null;
    }

    @Override
    protected Class<?> getDefinitionClass() {
        return DataSchemaDefinition.class;
    }

    @Override
    protected BaseModelDefinition toDefinitionObject(String text) {
        return DataSchemaDefinition.from(text);
    }

    @Override
    protected APIResponse<BaseModelDefinition> checkParentModel(BaseModelDefinition currDefinition) {
        return null;
    }

    @Override
    protected Object saveDefinitionObject(BaseModelDefinition currDefinition) {
        BuilderDataSchema entity = this.getById(currDefinition.getId());
        if (entity == null) {
            entity = new BuilderDataSchema();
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
        dataSchemaManager.add(definition);
    }

    @Override
    protected void doRelationManager(BaseModelDefinition definition) {

    }

    @Override
    public BaseModelDefinition toDefinition(BuilderDataSchema builderDataSchema) {
        return DataSchemaDefinition.from(builderDataSchema.getData());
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
        return new ArrayList<>(dataSchemaManager.values());
    }

    @Override
    public BaseModelDefinition getModelById(String id) {
        return dataSchemaManager.get(id);
    }

    @Override
    public BaseModelDefinition getAndBuildModelById(String id) {
        return super.getAndBuildModelById(id);
    }

    @Override
    public List<BaseModelDefinition> listModelsByIds(List<String> ids) {
        List<BaseModelDefinition> list = new ArrayList<>();
        for (String id : ids) {
            BaseModelDefinition definition = dataSchemaManager.getBuiltModelInAllScopesById(id);
            if (definition != null) {
                list.add(definition);
            }
        }
        return list;
    }
}