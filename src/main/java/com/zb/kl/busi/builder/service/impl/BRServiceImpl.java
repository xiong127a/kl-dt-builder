package com.zb.kl.busi.builder.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.zb.kl.busi.builder.service.IBRService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.ResponseCode;
import com.zb.util.http.Httpclient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * 备份与恢复
 *
 * @author qianyue
 * @since 2024-12-11
 */
@Slf4j
@Component
public class BRServiceImpl implements IBRService {

    @Value("${app.engine.backupUrl}")
    private String backupUrl;
    @Value("${app.engine.restoreUrl}")
    private String restoreUrl;

    @Override
    public APIResponse<Object> backup(String name) {
//        JSONObject obj = new JSONObject();
//        obj.put("bucketName", "digital-twin-backup");
//        obj.put("objectName", "UPLOAD_1733799399067__kunlun_帝_20241209165518_87608719e7889d8cee0c79aca3b50534.kld");
//        return APIResponse.success(obj);

//        if (StrUtil.isEmpty(name)) {
            name = "SNAPSHOT" + DateUtil.format(new Date(), "yyyyMMddHHmmss");
//        }
//        Map<String, Object> params = new HashMap<>();
//        params.put("snapshotName", name);
        String result = new Httpclient().get(backupUrl + "?snapshotName=" + name);
        if (StrUtil.isNotEmpty(result)) {
            JSONObject resultObj = JSON.parseObject(result);
            int code = resultObj.getIntValue("code");
            if (code == 100000) {
                String data = resultObj.getString("data");
                return APIResponse.success(data);
            } else {
                String msg = resultObj.getString("msg");
                return APIResponse.failure(ResponseCode.FAILED.getCode(), msg);
            }
        }
        return APIResponse.failure();
    }

    @Override
    public APIResponse<Object> restore(MultipartFile file) {
        String tempDir = "/tmp/TEMP" + System.currentTimeMillis() + "/";
        File tempFile = new File(tempDir + file.getOriginalFilename());
        try {
            file.transferTo(tempFile);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        Map<String, Object> params = new HashMap<>();
        params.put("file", tempFile);
        String result = HttpUtil.post(restoreUrl, params);
        if (StrUtil.isNotEmpty(result)) {
            JSONObject resultObj = JSON.parseObject(result);
            int code = resultObj.getIntValue("code");
            if (code == 100000) {
                String data = resultObj.getString("data");
                return APIResponse.success(data);
            } else {
                String msg = resultObj.getString("msg");
                return APIResponse.failure(ResponseCode.FAILED.getCode(), msg);
            }
        }
        FileUtil.del(tempDir);
        return APIResponse.failure();
    }

    @Override
    public APIResponse<Object> restore(String bucketName, String objectName) {
        Map<String, Object> params = new HashMap<>();
        params.put("bucketName", bucketName);
        params.put("objectName", objectName);
        log.info("BRServiceImpl.restore::Http::url::{}::{}", restoreUrl, JSON.toJSONString(params));
        String result = HttpUtil.get(restoreUrl, params);
        log.info("BRServiceImpl.restore::Http::result::{}", result);
        if (StrUtil.isNotEmpty(result)) {
            JSONObject resultObj = null;
            try {
                resultObj = JSON.parseObject(result);
            } catch (Exception e) {
                log.error("调用引擎服务恢复构建数据时结果异常！{}", result);
                return APIResponse.failure(ResponseCode.FAILED.getCode(), "调用引擎服务恢复构建数据时结果异常！");
            }
            int code = resultObj.getIntValue("code");
            if (code == 100000) {
                String data = resultObj.getString("data");
                log.info("调用引擎恢复接口成功！" + data);
                return APIResponse.success(data);
            } else {
                String msg = resultObj.getString("message");
                log.info("调用引擎恢复接口失败！" + msg);
                return APIResponse.failure(ResponseCode.FAILED.getCode(), msg);
            }
        }
        return null;
    }
}
