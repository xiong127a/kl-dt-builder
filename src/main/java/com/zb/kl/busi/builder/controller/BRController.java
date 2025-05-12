package com.zb.kl.busi.builder.controller;

import com.alibaba.fastjson.JSONObject;
import com.zb.kl.busi.builder.service.IBRService;
import com.zb.kl.common.APIResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.Resource;

/**
 * 备份与恢复
 *
 * @author qianyue
 * @since 2024-12-10
 */
@Slf4j
@Tag(name = "备份恢复",description = "备份恢复")
@RestController
@RequestMapping("/br")
public class BRController {

    @Resource
    private IBRService brService;

    @Operation(
            summary = "备份（Engine）",
            description = "备份（Engine）",
            parameters = {
                    @Parameter(name = "name", description = "快照名", required = false, example = "aaaaaaa", in = ParameterIn.QUERY)
            }
    )
    @PostMapping("/backup")
    public APIResponse<Object> backup(String name) {
        log.info("enter BRController.backup::name:{}", name);
//        IgniteCacheUtil.createSnapshot(name);
        APIResponse<Object> backupResp = brService.backup(name);
        log.info("result BRController.backup::backupResp:{}", JSONObject.toJSONString(backupResp));
        return backupResp;
    }

    @Operation(summary = "恢复（Engine）")
//    @ApiImplicitParams(value = {
//            @ApiImplicitParam(name = "name", value = "快照名", paramType = "query", dataType = "String", example = "aaaaaaa")
//    })
    @PostMapping("/restore2")
    public APIResponse<Object> restore2(@RequestParam(value = "file") @RequestPart MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return APIResponse.failure(1, "upload 参数为null");
        }
        log.info("enter BRController.restore::file.size:{}", file.getSize());
        return brService.restore(file);
    }

//    @ApiOperation(value = "恢复（指定缓存组）")
//    @ApiImplicitParams(value = {
//            @ApiImplicitParam(name = "name", value = "快照名", paramType = "query", dataType = "String", example = "aaaaaaa"),
//            @ApiImplicitParam(name = "caches", value = "缓存组名集合", paramType = "query", dataType = "List", required = false, example = "engineCache,redisCache")
//    })
//    @PostMapping("/restoreCache")
//    public APIResponse<Object> restoreCache(@RequestParam String name, @Nullable @RequestParam List<String> caches) {
//        log.info("enter BRController.restoreCache::name:{}, cacheList:{}", name, caches);
//        IgniteCacheUtil.restoreSnapshot(name, caches);
//        return APIResponse.success();
//    }

    @Operation(
            summary = "恢复（Engine）",
            description = "恢复 Engine 快照",
            parameters = {
                    @Parameter(name = "bucketName", description = "快照存储桶名称", required = true, example = "digital-twin-backup", in = ParameterIn.QUERY),
                    @Parameter(name = "objectName", description = "快照对象名称", required = true, example = "aaaaaaa", in = ParameterIn.QUERY)
            }
    )
    @PostMapping("/restore")
    public APIResponse<Object> restore(String bucketName, String objectName) {
        return brService.restore(bucketName, objectName);
    }
}
