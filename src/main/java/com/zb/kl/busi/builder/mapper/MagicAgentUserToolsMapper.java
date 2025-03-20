package com.zb.kl.busi.builder.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zb.kl.busi.builder.entity.MagicAgentUserTools;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * magic agent智能体工具集
 **/
public interface MagicAgentUserToolsMapper extends BaseMapper<MagicAgentUserTools> {

    @Select("SELECT * FROM BUILDER.MAGIC_AGENT_USER_TOOLS WHERE TOOL_CODE IN (${toolCodes}) AND USER_ID = #{userId}")
    List<MagicAgentUserTools> selectByToolCodesAndUserId(@Param("toolCodes") String toolCodes, @Param("userId") String userId);

}
