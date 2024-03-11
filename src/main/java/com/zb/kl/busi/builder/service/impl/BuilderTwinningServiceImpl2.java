//package com.zb.kl.busi.builder.service.impl;
//
//import com.alibaba.fastjson.JSONObject;
//import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
//import com.zb.kl.busi.builder.entity.BuilderTwinning;
//import com.zb.kl.busi.builder.manager.BuilderManager;
//import com.zb.kl.busi.builder.mapper.BuilderTwinningMapper;
//import com.zb.kl.busi.builder.service.IBuilderTwinningService;
//import com.zb.kl.common.APIResponse;
//import com.zb.kl.kldtcommons.metadata.AspectDefinition;
//import com.zb.kl.kldtcommons.metadata.BaseModelDefinition;
//import com.zb.kl.kldtcommons.metadata.TwinningDefinition;
//import com.zb.kl.kldtcommons.types.ModelType;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import javax.annotation.Resource;
//import java.time.LocalDateTime;
//
///**
// * <p>
// * 构建-孪生体 服务实现类
// * </p>
// *
// * @author qianyue
// * @since 2024-01-24 11:20:36
// */
//@Slf4j
////@Service
////@Transactional
//public class BuilderTwinningServiceImpl2 extends ServiceImpl<BuilderTwinningMapper, BuilderTwinning> implements IBuilderTwinningService {
//
//    @Resource
//    private BuilderManager builderManager;
//    @Resource
//    private IBuilderTwinningService twinningService;
//
//    public APIResponse<Boolean> build(String text) {
//        /*
//        1.根据模型类型转换成对应Definition
//        2.构建前入库
//        3.构建
//        4.缓存
//         */
//        ModelType modelType;
//        try {
//            JSONObject jsonObject = JSONObject.parseObject(text);
//            String modelTypeStr = jsonObject.getString("modelType");
//            modelType = ModelType.valueOf(modelTypeStr);
//        } catch (IllegalArgumentException e) {
//            return APIResponse.failure(1, "Illegal model type!");
//        } catch (Exception e) {
//            return APIResponse.failure(1, "Illegal model definition!");
//        }
//
//        return this.build(text, modelType);
//    }
//
//    public APIResponse<Boolean> build(String text, ModelType modelType) {
//        if (ModelType.DigitalTwin == modelType) {
//            // --模型定义转换--
//            TwinningDefinition definition;
//            definition = TwinningDefinition.from(text);
//            // --数据库存储--
//            BuilderTwinning twinningEntity = new BuilderTwinning();
//            twinningEntity.setId(definition.getId());
//            twinningEntity.setCenter(definition.getCentre());
//            twinningEntity.setOwner("");
//            twinningEntity.setData(text);
//            twinningEntity.setCreateTime(LocalDateTime.now());
//            twinningEntity.setUpdateTime(LocalDateTime.now());
//            twinningService.save(twinningEntity);
//            // --构建--
//            String parentId = definition.getParentId();
//            // 判断父孪生体是否存在
//            if (builderManager.keySet().contains(parentId)) {
//                BaseModelDefinition parentDefinition = builderManager.get(parentId);
//                definition.build((TwinningDefinition) parentDefinition);
//            } else {
//                // 父孪生体不存在时，响应提示
//                return APIResponse.failure(1, "The parent twin does not exist!");
//            }
//            // --缓存--
//            builderManager.add(definition);
//            return APIResponse.success();
//        } else {
//            // 非孪生体模型时响应提示
//            log.error("Illegal model!");
//            return APIResponse.failure(1, "Illegal model!");
//        }
//    }
//}