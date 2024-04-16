package com.zb.kl.busi.builder.service;

import com.zb.kl.common.APIResponse;
import com.zb.kl.kldtcommons.metadata.TwinningDefinition;

import java.util.List;
import java.util.Map;

/**
 * .
 *
 * @author qianyue
 * @since 2024-04-02
 */
public interface ICallService {

    Map<String, Map<String, List<TwinningDefinition>>> group(List<TwinningDefinition> definitionList);

    /**
     * 已上线分组的孪生体模型进行数据组装并上传MinIO
     * 寻址、上传数据、发送预更新指令
     * @param upgradeMap 需要处理的按数字线程code分组的孪生体数据
     * @return 响应
     */
    APIResponse<Object> tryOperation(Map<String, List<TwinningDefinition>> upgradeMap);

    /**
     * 确认操作
     * @param upgradeMap 需要处理的按数字线程code分组的孪生体数据
     */
    void confirmOperation(Map<String, List<TwinningDefinition>> upgradeMap);

    /**
     * 回滚（补偿）操作
     * @param upgradeMap 需要处理的按数字线程code分组的孪生体数据
     */
    void cancelOperation(Map<String, List<TwinningDefinition>> upgradeMap);
}
