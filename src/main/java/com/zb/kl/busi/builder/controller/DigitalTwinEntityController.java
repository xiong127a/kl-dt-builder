package com.zb.kl.busi.builder.controller;

import com.zb.kl.busi.builder.service.DigitalTwinEntityService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntity;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 孪生体实体
 */
@Slf4j
@Api(value = "孪生体实体",tags = "孪生体实体")
@RestController
@RequestMapping("/digitalTwinEntity")
public class DigitalTwinEntityController {

    @Autowired
    private DigitalTwinEntityService digitalTwinEntityService;

    @ApiOperation(value = "根据实体code查询实体名称",notes = "根据实体code查询实体名称")
    @PostMapping(value = "/getEntityNameByCode")
    public APIResponse<List<DigitalTwinEntity>> getEntityNameByCode(@RequestBody List<String> entityCodeList){
        return digitalTwinEntityService.getEntityNameByCode(entityCodeList);
    }

}
