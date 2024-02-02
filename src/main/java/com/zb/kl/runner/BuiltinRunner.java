package com.zb.kl.runner;

import com.zb.kl.parser.AspectParser;
import com.zb.kl.parser.TwinningParser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 载入内置孪生体模型、数字模型
 *
 * @author qianyue
 * @since 2024-01-29
 */
@Component
public class BuiltinRunner implements ApplicationRunner {

    @Resource
    private TwinningParser twinningParser;
    @Resource
    private AspectParser aspectParser;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        twinningParser.init();
        aspectParser.init();
        System.out.println("aaa");
    }
}
