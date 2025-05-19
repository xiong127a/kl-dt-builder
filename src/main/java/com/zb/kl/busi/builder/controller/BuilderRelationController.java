package com.zb.kl.busi.builder.controller;


import com.zb.kl.busi.builder.service.IBuilderRelationService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;

/**
 * <p>
 * 构建关系管理表控制器
 * </p>
 *
 * @author qianyue
 * @since 2024-04-01 17:49:36
 */
@Slf4j
@Tag(name = "构建关系管理表控制器",description = "构建关系管理表控制器")
@RestController
@RequestMapping("/builderRelation")
public class BuilderRelationController {

    @Resource
    private IBuilderRelationService builderRelationService;


}
