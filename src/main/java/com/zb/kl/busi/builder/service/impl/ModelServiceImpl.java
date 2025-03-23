package com.zb.kl.busi.builder.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zb.kl.busi.builder.entity.BuilderAspect;
import com.zb.kl.busi.builder.entity.BuilderTwinning;
import com.zb.kl.busi.builder.service.IModelService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.kldtmetadata.metadata.AspectDefinition;
import com.zb.kl.kldtmetadata.metadata.BaseModelDefinition;
import com.zb.kl.kldtmetadata.metadata.TwinningDefinition;
import com.zb.kl.kldtmetadata.types.OriginType;
import com.zb.kl.kldtmetadata.utils.ValidUtil;
import com.zb.kl.kldtcommons.utils.response.R;
import com.zb.kl.kldtcommons.utils.response.RC;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.formula.functions.T;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 模型构建抽象类
 *
 * @author qianyue
 * @since 2024-01-24
 */
@Slf4j
@Component
@Transactional
public abstract class ModelServiceImpl<M extends BaseMapper<T>, T> extends ServiceImpl<M, T> implements IModelService<T> {

    protected APIResponse<BaseModelDefinition> baseRelease(String text) {
        JSONObject jsonObject;
        try {
            // 校验JSON格式
            jsonObject = JSONObject.parseObject(text);
        } catch (Exception e) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "Illegal model definition!");
        }
        // 校验Keys\Values
        R<Object> resp = ValidUtil.valid(getDefinitionClass(), jsonObject, null);
        if (!RC.SUCCESS.getCode().equals(resp.getCode())) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), resp.getMsg());
        }
        // 模型定义转换 （<未实现>或根据模型类型转换成对应Definition）
        BaseModelDefinition definition = this.toDefinitionObject(text);
        // 判断是否存在父模型
        APIResponse<BaseModelDefinition> response = this.checkParentModel(definition);
        if (response != null) {
            return response;
        }
        return APIResponse.success(definition);
    }

    /**
     * 模型发布
     * @param text 模型定义
     * @return 响应（孪生体模型时返回版本号）
     */
    public APIResponse<Object> release(String text) {
        APIResponse<BaseModelDefinition> resp = baseRelease(text);
        if (!RC.SUCCESS.getCode().equals(resp.getCode())) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), resp.getMsg());
        }
        BaseModelDefinition definition = resp.getData();
        // 判断当前模型的操作是更新操作
        String definitionStr = JSONObject.toJSONString(definition);
        if (checkIfUpgrade(definition.getId())) {
            log.info("当前是更新操作！ -> " + definitionStr);
            return mainUpgrade(definition);
        }
        log.info("当前是发布操作！ -> " + definitionStr);
        return mainRelease(definition);
    }

    /**
     * 模型发布主要部分
     * @param definition 要发布的模型
     * @return 发布结果，成功后包含版本号
     */
    protected APIResponse<Object> mainRelease(BaseModelDefinition definition) {
        // 构建完整模型
        BaseModelDefinition fullDefinition = this.buildFull(definition);
        if (fullDefinition == null) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "模型发布失败！模型构建后结果为null！");
        }
        // 存入数据库
        Object result = this.saveDefinitionObject(definition);
        // 缓存管理
        this.doManager(fullDefinition);
        // 关系管理
        this.doRelationManager(definition);
        return APIResponse.success(result);
    }

    public APIResponse<Object> upgrade(String text) {
        APIResponse<BaseModelDefinition> resp = baseRelease(text);
        if (!RC.SUCCESS.getCode().equals(resp.getCode())) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), resp.getMsg());
        }
        BaseModelDefinition definition = resp.getData();
        // 判断当前模型的操作是更新操作
        if (!checkIfUpgrade(definition.getId())) {
            log.info("模型更新操作转到模型发布操作！");
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "Illegal model operation! The model doesn't exist!");
        }
        // 查找出所有此模型变更操作影响到的关联模型
        // 重新构建所有查找出的模型
        // 根据是否被数字线程使用进行分组
        // 发送预更新指令
        // 根据预更新结果来进行更新操作还是回滚操作
        // 更新操作
        // 回滚操作
        return mainUpgrade(definition);
    }

    /**
     * // 查找出所有此模型变更操作影响到的关联模型
     * // 重新构建所有查找出的模型
     * // 根据是否被数字线程使用进行分组
     * // 发送预更新指令
     * // 根据预更新结果来进行更新操作还是回滚操作
     * // 更新操作
     * // 回滚操作
     * @param definition 需要更新的新模型定义
     * @return 响应
     */
    protected abstract APIResponse<Object> mainUpgrade(BaseModelDefinition definition);

    /**
     * 删除发布时所有创建出的内容<p>
     * 孪生体撤回、数字模型删除等使用<p>
     * <p>
     * 删除步骤：
     * <ol>
     *     <li>删除数据库内的模型定义（孪生体模型表（含孪生体版本本）、数字模型表）</li>
     *     <li>删除模型缓存</li>
     *     <li>删除模型关系（含模型关系表）</li>
     * </ol>
     * </p>
     * @param id 模型定义id
     * @return 是否删除成功
     */
    public APIResponse<Object> delete(String id) {
        /*
           1. 删除数据库内的模型定义（孪生体模型表（含孪生体版本本）、数字模型表）
           2. 删除模型缓存
           3. 删除模型关系（含模型关系表）
         */
        return mainDelete(id);
    }

    /**
     * 根据code删除模型
     * @param code 模型code
     * @return 响应信息
     */
    public APIResponse<Object> deleteByCode(String code) {
        return mainDeleteByCode(code);
    }

    /**
     * 根据code删除模型主体抽象方法
     * @param code 模型code
     * @return 响应
     */
    protected abstract APIResponse<Object> mainDeleteByCode(String code);

    /**
     * 删除发布时所有创建出的内容
     * 孪生体撤回、数字模型删除等使用
     * @param id 模型id
     * @return 响应
     */
    protected abstract APIResponse<Object> mainDelete(String id);

    /**
     * 检查是否当前模型是否是做更新操作的
     * @param definitionId 需要检查的模型
     * @return 是否是更新操作
     */
    protected abstract boolean checkIfUpgrade(String definitionId);

    /**
     * 模型撤销发布
     * @param id 模型id
     * @return 撤销发布响应
     */
    public APIResponse<Object> unrelease(String id) {
        return unreleaseReal(id);
    }

    protected abstract APIResponse<Object> unreleaseReal(String id);

    protected abstract Class<?> getDefinitionClass();

    /**
     * JSON模型定义转换成模型定义对象
     * @param text JSON模型定义字符串
     * @return 定义对象
     */
    protected abstract BaseModelDefinition toDefinitionObject(String text);

    /**
     * 检查父模型
     * 孪生体：当前的孪生体模型是否存在父孪生体模型，若不存在则响应提示
     * 数字模型：暂无父模型概念
     * @param currDefinition 当前模型定义
     * @return 响应
     */
    protected abstract APIResponse<BaseModelDefinition> checkParentModel(BaseModelDefinition currDefinition);

    /**
     * 构建模型保存定义对象
     * @param currDefinition 当前模型定义
     * @return 是否保存成功
     */
    protected abstract Object saveDefinitionObject(BaseModelDefinition currDefinition);

    /**
     * <p>构建出完整模型定义，若找不到父模型则返回当前模型
     * <p>孪生体：继承parentId指定的父孪生体，或继承内置孪生体
     * <p>数字模型：继承内置数字模型
     * @param currDefinition 当前模型定义
     * @return 完整模型定义
     */
    protected abstract BaseModelDefinition buildFull(BaseModelDefinition currDefinition);

    /**
     * 缓存管理
     * @param definition 当前模型定义
     */
    protected abstract void doManager(BaseModelDefinition definition);

    /**
     * 关系管理
     * @param definition 当前模型定义
     */
    protected abstract void doRelationManager(BaseModelDefinition definition);

    @Override
    public void regain(int current, int size, List<T> notBuildList, boolean isSearch) {
        if (notBuildList == null) {
            notBuildList = new ArrayList<>();
        }
        IPage<T> page = null;
        if (isSearch) {
//            QueryWrapper<T> wrapper = new QueryWrapper<>();
//            wrapper.orderByAsc("create_time");
//            page = this.page(new Page<>(current, size), wrapper);
            page = this.page(new Page<>(current, size));
            if (page.getRecords().isEmpty() || page.getRecords().size() < size || page.getRecords().size() == page.getTotal()) {
                isSearch = false;
            }
        }
        if (page != null) {
            notBuildList.addAll(page.getRecords());
        }
        if (notBuildList.isEmpty()) {
            return;
        }
        List<T> tempFailList = new ArrayList<>();
        List<BaseModelDefinition> fullDefinitionList = new ArrayList<>();
        for (T t : notBuildList) {
            BaseModelDefinition definition = toDefinition(t);
//            if (t instanceof BuilderTwinning) {
//                definition = TwinningDefinition.from(((BuilderTwinning) t).getData());
//            } else if (t instanceof BuilderAspect) {
//                definition = AspectDefinition.from(((BuilderAspect) t).getData());
//            } else {
//                log.error("Unknown definition error. {}", t);
//                continue;
//            }
            BaseModelDefinition fullDefinition = this.buildFull(definition);
            if (fullDefinition == null) {
                tempFailList.add(t);
                continue;
            }
            if (OriginType.Builtin.equals(fullDefinition.getOriginType())) {
                continue;
            }
            this.doManager(fullDefinition);
            this.doRelationManager(definition);
//            fullDefinitionList.add(fullDefinition);
        }
//        for (BaseModelDefinition fullDefinition : fullDefinitionList) {
//            this.doRelationManager(fullDefinition);
//        }
//        if (tempFailList.size() == 0) {
//            return;
//        }
        if (notBuildList.size() == tempFailList.size()) {
            log.error("部分孪生体定义无法重新载入！");
            return;
        }
        this.regain(++current, size, tempFailList, isSearch);
    }

    /**
     * 转换成模型定义
     * @param t 构建后数据
     * @return 模型定义
     */
    public abstract BaseModelDefinition toDefinition(T t);


//    public boolean isParentExist(String id) {
//        return builderManager.getIdKeys().contains(id);
//    }

//    protected List<AspectDefinition> listBuiltinModels() {
//        return null;
//    }
//
//    protected AspectDefinition getBuiltinModelById(String id) {
//        return null;
//    }
//
//    protected List<AspectDefinition> listModels() {
//        return null;
//    }
//
//    protected AspectDefinition getModelById(String id) {
//        return null;
//    }


}
