package com.zb.kl.busi.builder.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zb.kl.busi.builder.entity.InstanceTwin;
import com.zb.kl.busi.builder.mapper.InstanceTwinMapper;
import com.zb.kl.busi.builder.service.IInstanceTwinService;
import com.zb.kl.busi.builder.vo.InstanceTwinCountVo;
import com.zb.kl.common.PageInfo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class InstanceTwinServiceImpl  extends ServiceImpl<InstanceTwinMapper, InstanceTwin> implements IInstanceTwinService {

    @Override
    public PageInfo<InstanceTwin> findPage(Integer pageNo, Integer pageSize, String twinId, String name){
        LambdaQueryWrapper<InstanceTwin> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InstanceTwin::getArrangeTwinId, twinId);
        if(StringUtils.isNotEmpty(name)){
            wrapper.like(InstanceTwin::getName, name);
        }

        return PageInfo.page(this.page(new Page<>(pageNo, pageSize), wrapper));

    }

    @Override
    public void saveInstanceTwin(InstanceTwin instanceTwin){
        if(Objects.isNull(instanceTwin) || StringUtils.isEmpty(instanceTwin.getId())){
            return;
        }
        InstanceTwin twin = this.getById(instanceTwin.getId());
        if(Objects.isNull(twin)){
            twin = new InstanceTwin();
            twin.setId(instanceTwin.getId());
            twin.setCreateTime(LocalDateTime.now());
            twin.setAbilityId(instanceTwin.getAbilityId());
            twin.setArrangeTwinId(instanceTwin.getArrangeTwinId());
            twin.setName(instanceTwin.getName());
            twin.setUpdateTime(LocalDateTime.now());
            twin.setVersion(instanceTwin.getVersion());
            this.save(twin);
        }else {
            twin.setName(instanceTwin.getName());
            twin.setUpdateTime(LocalDateTime.now());
            twin.setVersion(instanceTwin.getVersion());
            this.updateById(twin);
        }
    }

    @Override
    public Long instanceTwinCount(InstanceTwinCountVo instanceTwinCountVo){
        LambdaQueryWrapper<InstanceTwin> wrapper = new LambdaQueryWrapper<>();
        if(Objects.nonNull(instanceTwinCountVo) && StringUtils.isNotEmpty(instanceTwinCountVo.getTwinIds())){
            String twinIds = instanceTwinCountVo.getTwinIds();
            List<String> twinIdList = Arrays.stream(twinIds.split(",")).collect(Collectors.toList());
            wrapper.in(InstanceTwin::getArrangeTwinId, twinIdList);
        }
        return this.count(wrapper);
    }
}
