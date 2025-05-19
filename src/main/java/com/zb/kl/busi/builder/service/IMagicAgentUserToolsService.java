package com.zb.kl.busi.builder.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.common.PageInfo;
import com.zb.kl.kldtcommons.entity.MagicAgentUserTools;
import com.zb.kl.kldtmetadata.metadata.AiToolsServiceDefinition;
import com.zb.kl.kldtmetadata.metadata.ServiceDefinition;

import java.util.List;

/**
 * <p>
 * magic agent智能体工具集 服务类
 * </p>
 */
public interface IMagicAgentUserToolsService extends IService<MagicAgentUserTools> {

    PageInfo<MagicAgentUserTools> findToolsPageByToolCodesAndUserId(List<String> toolCodes, String userId, Long pageNo, Long pageSize);

    IPage<MagicAgentUserTools> pageTools(List<String> toolCodes, String userId, Long pageNo, Long pageSize);

    List<MagicAgentUserTools> listTools(List<String> toolCodes, String userId);

    List<AiToolsServiceDefinition> fullListTools(List<String> toolCodes, String userId);

    IPage<AiToolsServiceDefinition> fullPageTools(List<String> toolCodes, String userId, Long current, Long size);
}