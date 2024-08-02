package com.zb.kl.busi.builder.service.impl;

import cn.hutool.core.date.DatePattern;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.zb.kl.busi.builder.entity.Apple;
import com.zb.kl.busi.builder.service.IAppleTemplateService;
import lombok.extern.slf4j.Slf4j;
import org.checkerframework.checker.units.qual.A;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * .
 *
 * @author qianyue
 * @since 2024-07-30
 */
@Slf4j
@Service
@Transactional
@DS("igniteBuilder")
public class AppleTemplateServiceImpl implements IAppleTemplateService {

    @Resource
    private JdbcTemplate jdbcTemplate;

    public List<Apple> list() {
        String sql = "SELECT * FROM APPLE;";
        return jdbcTemplate.query(sql, new RowMapper<Apple>() {
            @Override
            public Apple mapRow(ResultSet rs, int rowNum) throws SQLException {
                Apple apple = new Apple();
                apple.setId(rs.getString("id"));
                apple.setName(rs.getString("name"));
                String createTime = rs.getString("create_time");
//                DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DatePattern.NORM_DATETIME_MS_PATTERN);
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DatePattern.NORM_DATETIME_PATTERN);
                apple.setCreateTime(LocalDateTime.parse(createTime, formatter));
                return apple;
            }
        });
    }
}
