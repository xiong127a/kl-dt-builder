package com.zb.kl;

import com.zb.kl.kldtskeleton.parser.annotations.EnableInternalModel;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

@MapperScan(basePackages = {"com.zb.kl.busi.*.mapper"})
@SpringBootApplication
@EnableSwagger2
@EnableInternalModel
public class KlDtBuilderApplication {

    public static void main(String[] args) {
        SpringApplication.run(KlDtBuilderApplication.class, args);
    }

}
