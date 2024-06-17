package com.zb.kl.busi.builder.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.zb.kl.busi.builder.manager.RelationManager;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 数据展示
 *
 * @author qianyue
 * @since 2024-04-11
 */
@Slf4j
@Api(value = "数据展示",tags = "数据展示")
@RestController
@RequestMapping("/show")
public class ShowController {

    @Resource
    private RelationManager relationManager;

    @ApiOperation(value = "引用区关系", notes = "关系管理中的引用区关系数据，可以看到当前模型的所有引用模型。")
    @GetMapping(value = "/relation/refers")
    public JSONObject relationRefers() {
        return JSON.parseObject(JSON.toJSONString(relationManager.getRefers(), SerializerFeature.DisableCircularReferenceDetect));
    }

    @ApiOperation(value = "被引用区关系", notes = "关系管理中的引用区关系数据，可以看到当前模型的所有被引用模型。")
    @GetMapping(value = "/relation/beRefers")
    public JSONObject relationBeRefers() {
        return JSON.parseObject(JSON.toJSONString(relationManager.getBeRefers(), SerializerFeature.DisableCircularReferenceDetect));
    }
}
