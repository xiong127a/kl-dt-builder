package com.zb.kl.busi.builder.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zb.kl.busi.builder.mapper.MagicAgentUserToolsMapper;
import com.zb.kl.busi.builder.service.IMagicAgentUserToolsService;
import com.zb.kl.common.PageInfo;
import com.zb.kl.kldtcommons.entity.MagicAgentUserTools;
import com.zb.kl.kldtmetadata.metadata.AiToolsDefinition;
import com.zb.kl.kldtmetadata.metadata.AiToolsServiceDefinition;
import com.zb.kl.kldtmetadata.types.OriginType;
import com.zb.kl.kldtskeleton.parser.managers.InternalAiToolsManager;
import com.zb.kl.util.PageUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service("magicAgentUserToolsService")
@RequiredArgsConstructor
public class MagicAgentUserToolsServiceImpl extends ServiceImpl<MagicAgentUserToolsMapper, MagicAgentUserTools> implements IMagicAgentUserToolsService {

    @Resource
    private InternalAiToolsManager manager;

    @Override
    public PageInfo<MagicAgentUserTools> findToolsPageByToolCodesAndUserId(List<String> toolCodes, String userId, Long pageNo, Long pageSize) {
        LambdaQueryWrapper<MagicAgentUserTools> wrapper = new LambdaQueryWrapper<>();
        //通过toolCodes、userId查询
        wrapper.in(MagicAgentUserTools::getToolCode, toolCodes)
                .eq(MagicAgentUserTools::getUserId, userId);
        return PageInfo.page(this.page(new Page<>(pageNo, pageSize), wrapper));
    }

    @Override
    public IPage<MagicAgentUserTools> pageTools(List<String> toolCodes, String userId, Long pageNo, Long pageSize) {
        return PageUtils.pageList(listTools(toolCodes, userId), pageNo, pageSize);
    }

    @Override
    public List<MagicAgentUserTools> listTools(List<String> toolCodes, String userId) {
        LambdaQueryWrapper<MagicAgentUserTools> wrapper = new LambdaQueryWrapper<>();
        //通过toolCodes、userId查询
        /*if (toolCodes != null && !toolCodes.isEmpty()) {
            wrapper.in(MagicAgentUserTools::getToolCode, toolCodes);
        }*/
        wrapper.in(MagicAgentUserTools::getToolCode, toolCodes);
        /*if (StrUtil.isNotEmpty(userId)) {
            wrapper.eq(MagicAgentUserTools::getUserId, userId);
        }*/
        return this.list(wrapper);
    }

    public List<AiToolsServiceDefinition> fullListTools(List<String> toolCodes, String userId) {
        List<AiToolsDefinition> builtinTools = new ArrayList<>(manager.values());
        List<AiToolsServiceDefinition> services = new ArrayList<>(builtinTools.stream()
                .flatMap(aiToolsDefinition -> aiToolsDefinition.getAiToolsServices().stream())
                .toList());
        List<AiToolsServiceDefinition> list = new ArrayList<>(services.stream().filter(e -> (e.getVisibleFlag() == null) || e.getVisibleFlag()).toList());
        //toolCodes为空时不查自定义的
        if (CollUtil.isNotEmpty(toolCodes)){
            List<MagicAgentUserTools> customTools = this.listTools(toolCodes, userId);
            List<AiToolsServiceDefinition> transfer = transfer(customTools);
            list.addAll(transfer);
        }
        return list;
    }

    public IPage<AiToolsServiceDefinition> fullPageTools(List<String> toolCodes, String userId, Long current, Long size) {
        return PageUtils.pageList(fullListTools(toolCodes, userId), current, size);
    }

    private List<AiToolsServiceDefinition> transfer(List<MagicAgentUserTools> dataList) {
        List<AiToolsServiceDefinition> retList = new ArrayList<>();
        for (MagicAgentUserTools tool : dataList) {
            AiToolsServiceDefinition definition = new AiToolsServiceDefinition();
            definition.setCode(tool.getToolCode());
            definition.setName(tool.getToolName());
            definition.setDescription(tool.getToolDesc());
            definition.setSourceType(OriginType.UserDef.name());
            retList.add(definition);
        }
        return retList;
    }
}