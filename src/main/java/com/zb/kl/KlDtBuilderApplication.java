package com.zb.kl;

import com.zb.kl.kldtskeleton.parser.annotations.EnableInternalModel;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@MapperScan(basePackages = {"com.zb.kl.busi.*.mapper","com.zb.kl.kldtskeleton.mapper"})
@SpringBootApplication
@EnableInternalModel
public class KlDtBuilderApplication {

    public static void main(String[] args) {
        SpringApplication.run(KlDtBuilderApplication.class, args);
    }

}
