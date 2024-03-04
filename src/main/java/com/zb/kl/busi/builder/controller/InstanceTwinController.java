package com.zb.kl.busi.builder.controller;

import com.alibaba.fastjson.JSONObject;
import com.zb.kl.busi.builder.entity.InstanceTwin;
import com.zb.kl.busi.builder.service.IInstanceTwinService;
import com.zb.kl.busi.builder.vo.InstanceTwinCountVo;
import com.zb.kl.busi.builder.vo.SaveProjectVo;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * <p>
 * 孪生体实体-控制器
 * </p>
 *
 * @author guoxinchao
 * @since 2024-01-26 16:57:49
 */
@Slf4j
@Api(value = "孪生体实体",tags = "孪生体实体")
@RestController
@RequestMapping("/instanceTwin")
public class InstanceTwinController {

    @Autowired
    private IInstanceTwinService instanceTwinService;

    @ApiOperation(value = "查询列表",notes = "查询列表")
    @GetMapping(value = "/findPage")
    public APIResponse<PageInfo<InstanceTwin>> findPage(@RequestParam(defaultValue = "1") Integer pageNo,
                                                        @RequestParam(defaultValue = "10") Integer pageSize,
                                                        @RequestParam(required = false) String name,
                                                        @RequestParam() String twinId){
        log.info("InstanceTwinController.findPage:查询孪生体实体列表请求参数:pageNo:{}, pageSize:{}, twinId:{}, name:{}",  pageNo, pageSize, twinId, name);
        APIResponse<PageInfo<InstanceTwin>> response = APIResponse.success(instanceTwinService.findPage(pageNo, pageSize, twinId, name));
        log.info("InstanceTwinController.findPage:查询孪生体实体列表响应参数:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "保存孪生体实体",notes = "查询列表")
    @PostMapping(value = "/saveInstanceTwin")
    public APIResponse<String> saveInstanceTwin(@RequestBody InstanceTwin instanceTwin){
        log.info("InstanceTwinController.saveInstanceTwin:查询孪生体实体列表请求参数:{}",  JSONObject.toJSONString(instanceTwin));
        instanceTwinService.saveInstanceTwin(instanceTwin);
        return APIResponse.success("保存孪生体成功");
    }

    @ApiOperation(value = "查询孪生体实体数量",notes = "查询列表")
    @PostMapping(value = "/instanceTwinCount")
    public APIResponse<Long> instanceTwinCount(@RequestBody InstanceTwinCountVo instanceTwinCountVo){
        log.info("InstanceTwinController.instanceTwinCount:查询孪生体实体数量请求参数:{}",  JSONObject.toJSONString(instanceTwinCountVo));
        APIResponse<Long> response = APIResponse.success(instanceTwinService.instanceTwinCount(instanceTwinCountVo));
        log.info("InstanceTwinController.instanceTwinCount:查询孪生体实体数量响应参数:{}", JSONObject.toJSONString(response));
        return response;
    }

}
