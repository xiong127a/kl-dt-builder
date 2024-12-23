package com.zb.kl.busi.builder.service;

import com.zb.kl.common.APIResponse;
import org.springframework.web.multipart.MultipartFile;

/**
 * 备份与恢复
 *
 * @author qianyue
 * @since 2024-12-11
 */
public interface IBRService {

    APIResponse<Object> backup(String name);

    APIResponse<Object> restore(MultipartFile file);
    APIResponse<Object> restore(String bucketName, String objectName);
}
