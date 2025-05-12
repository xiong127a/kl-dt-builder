package com.zb.kl.busi.builder.controller;

import com.zb.kl.busi.builder.service.DigitalTwinEntityService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntity;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * 孪生体实体
 */
@Slf4j
@Tag(name = "孪生体实体",description = "孪生体实体")
@RestController
@RequestMapping("/digitalTwinEntity")
public class DigitalTwinEntityController {

    @Resource
    private DigitalTwinEntityService digitalTwinEntityService;

    @Operation(summary = "根据实体code查询实体名称",description = "根据实体code查询实体名称")
    @PostMapping(value = "/getEntityNameByCode")
    public APIResponse<List<DigitalTwinEntity>> getEntityNameByCode(@RequestBody List<String> entityCodeList){
        return digitalTwinEntityService.getEntityNameByCode(entityCodeList);
    }

}
