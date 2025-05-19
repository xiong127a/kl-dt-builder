package com.zb.kl.busi.builder.controller;

import com.zb.kl.busi.builder.service.IStatService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.kldtcommons.ability_center.AbilityCenterStatisticsRequestParam;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;

/**
 * 统计控制器
 *
 * @author qianyue
 * @since 2024-03-04
 */
@Slf4j
@Tag(name = "统计",description = "统计")
@RestController
@RequestMapping("/statistics")
public class StatController {

    @Resource
    private IStatService statService;

    @Operation(summary = "统计", description = "统计孪生体在线运行数量、在线服务运行数量")
    @PostMapping(value = "/stat")
    public APIResponse<Object> stat(@RequestBody AbilityCenterStatisticsRequestParam param) {
        return APIResponse.success(statService.stat(param.getName(), param.getArrangeTwinIds()));
    }
}
