package com.zb.kl.busi.builder.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.zb.kl.kldtcommons.enums.ExecutionStateEnum;
import com.zb.kl.kldtmetadata.types.relation.RNode;
import com.zb.kl.busi.builder.manager.RelationManager;
import com.zb.kl.kldtcommons.utils.response.R;
import com.zb.kl.kldtmetadata.types.ModelType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;

/**
 * 数据展示
 *
 * @author qianyue
 * @since 2024-04-11
 */
@Slf4j
@Tag(name = "关系（依赖）",description = "关系（依赖）")
@RestController
@RequestMapping("/relation")
public class RelationController {

    @Resource
    private RelationManager relationManager;

    @Operation(summary = "列表（引用区）", description = "关系管理中的引用区关系数据，可以看到当前模型的所有引用模型。")
    @GetMapping(value = "/refers")
    public JSONObject relationRefers() {
        return JSON.parseObject(JSON.toJSONString(relationManager.getRefers(), SerializerFeature.DisableCircularReferenceDetect));
    }

    @Operation(summary = "列表（被引用区）", description = "关系管理中的引用区关系数据，可以看到当前模型的所有被引用模型。")
    @GetMapping(value = "/beRefers")
    public JSONObject relationBeRefers() {
        return JSON.parseObject(JSON.toJSONString(relationManager.getBeRefers(), SerializerFeature.DisableCircularReferenceDetect));
    }

    @Operation(
            summary = "详情（ByCode、引用区）",
            description = "元素的引用区的关系详情。",
            parameters = {
                    @Parameter(name = "modelType", description = "模型类型", required = true, schema = @Schema(implementation = ModelType.class), in = ParameterIn.QUERY),
                    @Parameter(name = "code", description = "模型编码", required = true, in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/refers/{code}")
    public R<Object> detailRefers(@RequestParam ModelType modelType, @PathVariable("code") String code) {
        String realAlias = getRealAliasByCode(modelType, code);
        if (realAlias != null) {
            return R.success(relationManager.getRefers().get(realAlias));
        }
        return R.success();
    }

    @Operation(
            summary = "详情2（ByCode、引用区）",
            description = "元素的引用区的关系详情。",
            parameters = {
                    @Parameter(name = "modelType", description = "模型类型", required = true, schema = @Schema(implementation = ModelType.class), in = ParameterIn.QUERY),
                    @Parameter(name = "code", description = "模型编码", required = true, in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/refers/{modelType}/{code}")
    public R<Object> detailRefers2(@PathVariable("modelType") ModelType modelType, @PathVariable("code") String code) {
        String realAlias = getRealAliasByCode(modelType, code);
        if (realAlias != null) {
            return R.success(relationManager.getRefers().get(realAlias));
        }
        return R.success();
    }

    @Operation(
            summary = "详情（ByCode、被引用区）",
            description = "元素的被引用区的关系详情。",
            parameters = {
                    @Parameter(name = "modelType", description = "模型类型", required = true, schema = @Schema(implementation = ModelType.class), in = ParameterIn.QUERY),
                    @Parameter(name = "code", description = "模型编码", required = true, in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/beRefers/{code}")
    public R<Object> detailBeRefers(@RequestParam ModelType modelType, @PathVariable("code") String code) {
        String realAlias = getRealAliasByCode(modelType, code);
        if (realAlias != null) {
            return R.success(relationManager.getBeRefers().get(realAlias));
        }
        return R.success();
    }

    @Operation(
            summary = "详情2（ByCode、被引用区）",
            description = "元素的被引用区的关系详情。",
            parameters = {
                    @Parameter(name = "modelType", description = "模型类型", required = true, schema = @Schema(implementation = ModelType.class), in = ParameterIn.QUERY),
                    @Parameter(name = "code", description = "模型编码", required = true, in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/beRefers/{modelType}/{code}")
    public R<Object> detailBeRefers2(@PathVariable("modelType") ModelType modelType, @PathVariable("code") String code) {
        String realAlias = getRealAliasByCode(modelType, code);
        if (realAlias != null) {
            return R.success(relationManager.getBeRefers().get(realAlias));
        }
        return R.success();
    }

    @Operation(
            summary = "删除（id）",
            description = "强制清除关系。",
            parameters = {
                    @Parameter(name = "modelType", description = "模型类型", required = true, schema = @Schema(implementation = ModelType.class), in = ParameterIn.QUERY),
                    @Parameter(name = "id", description = "模型id", required = true, in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/delete")
    public R<Object> delete(@RequestParam ModelType modelType, String id) {
        String realAlias = getRealAlias(modelType, id);
        if (realAlias != null) {
            relationManager.remove(realAlias);
        }
        return R.success();
    }

    @Operation(
            summary = "删除（ByCode）",
            description = "强制清除关系。",
            parameters = {
                    @Parameter(name = "modelType", description = "模型类型", required = true, schema = @Schema(implementation = ModelType.class), in = ParameterIn.QUERY),
                    @Parameter(name = "code", description = "模型编码", required = true, in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/deleteByCode")
    public R<Object> deleteByCode(ModelType modelType, String code) {
        String realAlias = getRealAliasByCode(modelType, code);
        if (realAlias != null) {
            relationManager.remove(realAlias);
        }
        return R.success();
    }

    private String getRealAliasByCode(ModelType modelType, String code) {
        String alias = RNode.alias("", code, modelType);
        log.info("RelationController::getRealAliasByCode, alias(模糊): {}", alias);
        String realAlias = null;
        for (String key : relationManager.keySet()) {
            if (key.contains(alias)) {
                realAlias = key;
                break;
            }
        }
        log.info("RelationController::getRealAliasByCode, alias(真实): {}", realAlias);
        return realAlias;
    }

    private String getRealAlias(ModelType modelType, String id) {
        String alias = RNode.alias(id, ".*", modelType);
        log.info("RelationController::getRealAlias, alias(模糊): {}", alias);
        String realAlias = null;
        for (String key : relationManager.keySet()) {
            if (key.matches(alias)) {
                realAlias = key;
                break;
            }
        }
        log.info("RelationController::getRealAlias, alias(真实): {}", realAlias);
        return realAlias;
    }

    public static void main(String[] args) {
        String s = "4793117925994cbc97ea7df072d5425a::DT_wuqizhuangbei::DigitalTwin";
        String s2 = "4793117925994cbc97ea7df072d5425a::DT_wuqiz::DigitalTwin";
        String s3 = "4793117925994cbc97ea7df072d5425a::DT_wuqiz:DigitalTwin";
        String a = "4793117925994cbc97ea7df072d5425a::.*::DigitalTwin";

        System.out.println(s.matches(a));
        System.out.println(s2.matches(a));
        System.out.println(s3.matches(a));
    }
}
