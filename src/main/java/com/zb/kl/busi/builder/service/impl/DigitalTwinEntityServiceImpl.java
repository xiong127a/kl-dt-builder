package com.zb.kl.busi.builder.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zb.kl.busi.builder.mapper.DigitalTwinEntityMapper;
import com.zb.kl.busi.builder.service.DigitalTwinEntityService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DigitalTwinEntityServiceImpl extends ServiceImpl<DigitalTwinEntityMapper, DigitalTwinEntity> implements DigitalTwinEntityService {


    /**
     * 根据实体code查询实体名称
     *
     * @param entityCodeList
     * @return
     */
    @Override
    public APIResponse<List<DigitalTwinEntity>> getEntityNameByCode(List<String> entityCodeList) {
        if(CollUtil.isEmpty(entityCodeList)){
            return APIResponse.failure(-1, "实体code不能为空");
        }
        LambdaQueryWrapper<DigitalTwinEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(DigitalTwinEntity::getEntityCode, entityCodeList);
        List<DigitalTwinEntity> entityList = this.list(wrapper);
        return APIResponse.success(entityList);
    }
}
