package com.zb.kl.busi.builder.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.builder.entity.MagicAgentUserTools;

import java.util.List;

/**
 * <p>
 * magic agent智能体工具集 服务类
 * </p>
 */
public interface IMagicAgentUserToolsService extends IService<MagicAgentUserTools> {

    void saveMagicAgentUserTools(MagicAgentUserTools magicAgentUserTools);

    List<MagicAgentUserTools> getMagicAgentUserToolsByIds(List<String> ids);

    void deleteMagicAgentUserToolsById(String id);

    void updateToolState(String id, String toolState);

    List<MagicAgentUserTools> getMagicAgentUserToolsByToolCodesAndUserId(List<String> toolCodes, String userId);

}