package com.zb.kl.busi.builder.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntity;

import java.util.List;

public interface DigitalTwinEntityService extends IService<DigitalTwinEntity> {

    /**
     * 根据实体code查询实体名称
     * @param entityCode
     * @return
     */
    APIResponse<List<DigitalTwinEntity>> getEntityNameByCode(List<String> entityCode);
}
