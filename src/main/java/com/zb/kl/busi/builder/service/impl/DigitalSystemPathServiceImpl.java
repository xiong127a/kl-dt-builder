package com.zb.kl.busi.builder.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zb.kl.busi.builder.entity.DigitalSystemPathEntity;
import com.zb.kl.busi.builder.mapper.DigitalSystemPathMapper;
import com.zb.kl.busi.builder.service.IDigitalSystemPathService;
import com.zb.kl.kldtcommons.digital_system.definition.DigitalSystemData;
import com.zb.kl.kldtcommons.digital_system.resolver.DigitalSystemResolver;
import com.zb.kl.kldtcommons.digital_system.resolver.Resolver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author: guo hao
 * @date: 2024/2/2 16:33
 * @description: digital system path service impl
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Deprecated
public class DigitalSystemPathServiceImpl extends ServiceImpl<DigitalSystemPathMapper, DigitalSystemPathEntity>
        implements IDigitalSystemPathService {

    private final DigitalSystemPathMapper digitalSystemPathMapper;

    @Override
    @Transactional
    public void resolver(String basePackage) {
        log.info("enter DigitalSystemPathServiceImpl.resolver() basePackage = {}", basePackage);

        Resolver resolver = DigitalSystemResolver.getInstance();

        Map<String, DigitalSystemData> map = resolver.resolver(basePackage);
        if (CollectionUtils.isEmpty(map)) {
            return;
        }

        String key;
        DigitalSystemData data;
        DigitalSystemPathEntity entity;
        Set<String> codes = new HashSet<>();
        List<DigitalSystemPathEntity> list = new ArrayList<>();
        for (Map.Entry<String, DigitalSystemData> entry : map.entrySet()) {
            if (!StringUtils.hasText(key = entry.getKey()) || ObjectUtils.isEmpty(data = entry.getValue())) {
                continue;
            }

            entity = DigitalSystemPathEntity.builder()
                    .digitalSystemCode(data.getDigitalSystemCode())
                    .digitalSystemPath(data.getDigitalSystemPath())
                    .digitalSystemConnectionPath(data.getDigitalSystemConnectionPath())
                    .build();

            list.add(entity);

            codes.add(key);
        }

        this.digitalSystemPathMapper.delete(new LambdaQueryWrapper<DigitalSystemPathEntity>()
                .in(DigitalSystemPathEntity::getDigitalSystemCode, codes));

        saveBatch(list);
    }

    @Override
    public Map<String, DigitalSystemPathEntity> getDigitalSystemByModels(Set<String> models) {
        log.info("enter DigitalSystemPathServiceImpl.getDigitalSystemByModels() models = {}", models);

        if (CollectionUtils.isEmpty(models)) {
            return Collections.emptyMap();
        }

        List<DigitalSystemPathEntity> list = this.digitalSystemPathMapper.selectList(new LambdaQueryWrapper<DigitalSystemPathEntity>()
                .in(DigitalSystemPathEntity::getDigitalSystemCode, models));

        return list.stream()
                .collect(Collectors.toMap(DigitalSystemPathEntity::getDigitalSystemCode, Function.identity(), (oldValue, newValue) -> oldValue));
    }
}
