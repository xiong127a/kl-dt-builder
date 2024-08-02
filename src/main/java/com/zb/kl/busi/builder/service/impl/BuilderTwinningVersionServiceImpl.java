package com.zb.kl.busi.builder.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zb.kl.busi.builder.entity.BuilderTwinningVersion;
import com.zb.kl.busi.builder.mapper.BuilderTwinningVersionMapper;
import com.zb.kl.busi.builder.service.IBuilderTwinningVersionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * builder_twinning_version 服务实现类
 * </p>
 *
 * @author qianyue
 * @since 2024-02-22 14:51:34
 */
@Slf4j
@Service
//@DS("igniteBuilder")
public class BuilderTwinningVersionServiceImpl extends ServiceImpl<BuilderTwinningVersionMapper, BuilderTwinningVersion> implements IBuilderTwinningVersionService {

    public List<BuilderTwinningVersion> listByTid(String tid) {
        LambdaQueryWrapper<BuilderTwinningVersion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BuilderTwinningVersion::getTid, tid);
        wrapper.orderByDesc(BuilderTwinningVersion::getCreateTime);
        return this.list(wrapper);
    }
}