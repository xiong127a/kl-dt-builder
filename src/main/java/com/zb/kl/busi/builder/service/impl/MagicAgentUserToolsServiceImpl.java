package com.zb.kl.busi.builder.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zb.kl.busi.builder.entity.MagicAgentUserTools;
import com.zb.kl.busi.builder.mapper.MagicAgentUserToolsMapper;
import com.zb.kl.busi.builder.service.IMagicAgentUserToolsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class MagicAgentUserToolsServiceImpl extends ServiceImpl<MagicAgentUserToolsMapper, MagicAgentUserTools> implements IMagicAgentUserToolsService {

    private final MagicAgentUserToolsMapper magicAgentUserToolsMapper;

    @Override
    public void saveMagicAgentUserTools(MagicAgentUserTools magicAgentUserTools) {
        save(magicAgentUserTools);
    }

    @Override
    public List<MagicAgentUserTools> getMagicAgentUserToolsByIds(List<String> ids) {
        return listByIds(ids);
    }

    @Override
    public void deleteMagicAgentUserToolsById(String id) {
        removeById(id);
    }

    @Override
    public void updateToolState(String id, String toolState) {
        MagicAgentUserTools magicAgentUserTools = getById(id);
        if (magicAgentUserTools != null) {
            magicAgentUserTools.setToolState(toolState);
            updateById(magicAgentUserTools);
        }
    }

    @Override
    public List<MagicAgentUserTools> getMagicAgentUserToolsByToolCodesAndUserId(List<String> toolCodes, String userId) {
        return magicAgentUserToolsMapper.selectByToolCodesAndUserId(String.join(",", toolCodes), userId);
    }

}