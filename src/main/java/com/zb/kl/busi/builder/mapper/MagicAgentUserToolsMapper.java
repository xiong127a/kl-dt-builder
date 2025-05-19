package com.zb.kl.busi.builder.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zb.kl.kldtcommons.entity.MagicAgentUserTools;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@DS("igniteBuilder")
public interface MagicAgentUserToolsMapper extends BaseMapper<MagicAgentUserTools> {

    List<MagicAgentUserTools> selectByToolCodesAndUserId(@Param("toolCodes") List<String> toolCodes, @Param("userId") String userId);
}