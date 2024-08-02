package com.zb.kl.busi.builder.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zb.kl.busi.builder.entity.Apple;
import com.zb.kl.busi.builder.mapper.AppleMapper;
import com.zb.kl.busi.builder.service.IAppleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * .
 *
 * @author qianyue
 * @since 2024-07-30
 */
@Slf4j
@Service
@Transactional
//@DS("igniteBuilder")
public class AppleServiceImpl extends ServiceImpl<AppleMapper, Apple> implements IAppleService {

}
