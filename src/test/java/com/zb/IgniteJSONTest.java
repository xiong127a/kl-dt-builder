package com.zb;

import cn.hutool.core.io.FileUtil;
import com.alibaba.fastjson.JSON;
import com.zb.kl.KlDtBuilderApplication;
import com.zb.kl.busi.builder.entity.BuilderAspect;
import com.zb.kl.busi.builder.service.IBuilderAspectService;
import com.zb.kl.kldtmetadata.metadata.AspectDefinition;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * .
 *
 * @author qianyue
 * @since 2024-08-01
 */
@RunWith(SpringRunner.class)//要导入的测试类
@SpringBootTest(classes = KlDtBuilderApplication.class)
public class IgniteJSONTest {

    @Resource
    private IBuilderAspectService aspectService;

    @Test
    public void testAspectReadIgnite() {
        List<BuilderAspect> list = aspectService.list();
        for (BuilderAspect builderAspect : list) {
            AspectDefinition definition = JSON.parseObject(builderAspect.getData(), AspectDefinition.class);
            System.out.println(definition.getCode());
            break;
        }
    }
}
