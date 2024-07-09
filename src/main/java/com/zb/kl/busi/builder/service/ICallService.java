package com.zb.kl.busi.builder.service;

import com.zb.kl.common.APIResponse;
import com.zb.kl.kldtmetadata.metadata.AspectDefinition;
import com.zb.kl.kldtmetadata.metadata.TwinningDefinition;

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
     * @param aspectDefinition 孪生体更新时此处为null，数字模型更新时此处是当前需更新的最新数字模型
     * @return 响应
     */
    APIResponse<Object> tryOperation(Map<String, List<TwinningDefinition>> upgradeMap, AspectDefinition aspectDefinition);

    /**
     * 确认操作
     * @param upgradeMap 需要处理的按数字线程code分组的孪生体数据
     * @param aspectDefinition 孪生体更新时此处为null，数字模型更新时此处是当前需更新的最新数字模型
     */
    void confirmOperation(Map<String, List<TwinningDefinition>> upgradeMap, AspectDefinition aspectDefinition);

    /**
     * 回滚（补偿）操作
     * @param upgradeMap 需要处理的按数字线程code分组的孪生体数据
     */
    void cancelOperation(Map<String, List<TwinningDefinition>> upgradeMap);
}
