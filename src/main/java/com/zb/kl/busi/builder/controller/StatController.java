package com.zb.kl.busi.builder.controller;

import cn.hutool.core.util.StrUtil;
import com.zb.kl.busi.builder.service.IStatService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.kldtcommons.ability_center.AbilityCenterStatisticsRequestParam;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Arrays;

/**
 * 统计控制器
 *
 * @author qianyue
 * @since 2024-03-04
 */
@Slf4j
@Api(value = "统计",tags = "统计")
@RestController
@RequestMapping("/statistics")
public class StatController {

    @Resource
    private IStatService statService;

    @ApiOperation(value = "统计", notes = "统计孪生体在线运行数量、在线服务运行数量")
    @PostMapping(value = "/stat")
    public APIResponse<Object> stat(@RequestBody AbilityCenterStatisticsRequestParam param) {
        return APIResponse.success(statService.stat(param.getName(), StrUtil.isEmpty(param.getTwinIds()) ? null : Arrays.asList(param.getTwinIds().split(","))));
    }
}
