package com.zb;

import cn.hutool.core.io.FileUtil;
import com.alibaba.fastjson.JSON;
import com.zb.kl.KlDtBuilderApplication;
import com.zb.kl.busi.builder.entity.BuilderAspect;
import com.zb.kl.busi.builder.entity.BuilderRelation;
import com.zb.kl.busi.builder.entity.BuilderTwinning;
import com.zb.kl.busi.builder.entity.BuilderTwinningVersion;
import com.zb.kl.busi.builder.service.IBuilderAspectService;
import com.zb.kl.busi.builder.service.IBuilderRelationService;
import com.zb.kl.busi.builder.service.IBuilderTwinningService;
import com.zb.kl.busi.builder.service.IBuilderTwinningVersionService;
import com.zb.kl.kldtmetadata.metadata.AspectDefinition;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;
import java.awt.*;
import java.util.List;

/**
 * 数据迁移到Ignite
 *
 * @author qianyue
 * @since 2024-07-31
 */
@RunWith(SpringRunner.class)//要导入的测试类
@SpringBootTest(classes = KlDtBuilderApplication.class)
public class DataMigrationToIgniteTest {

    String twinningPath = "C:\\Users\\lenovo\\Desktop\\twinning.text";
    String aspectPath = "C:\\Users\\lenovo\\Desktop\\aspect.text";
    String twinningVersionPath = "C:\\Users\\lenovo\\Desktop\\twinning_version.text";

    @Resource
    private IBuilderTwinningService twinningService;
    @Resource
    private IBuilderAspectService aspectService;
    @Resource
    private IBuilderTwinningVersionService twinningVersionService;

    @Test
    public void testMigrationTwinningReadMysql() {
        List<BuilderTwinning> list = twinningService.list();
        for (BuilderTwinning builderTwinning : list) {
            FileUtil.appendUtf8String(JSON.toJSONString(builderTwinning) + "\n", twinningPath);
        }
    }

    @Test
    public void testMigrationTwinningWriteIgnite() {
        List<String> list = FileUtil.readUtf8Lines(twinningPath);
        for (String data : list) {
            BuilderTwinning builderTwinning = JSON.parseObject(data, BuilderTwinning.class);
            System.out.println("code: " + builderTwinning.getCode());
            twinningService.saveOrUpdate(builderTwinning);
//            break;
        }
    }

    @Test
    public void testMigrationAspectReadMysql() {
        List<BuilderAspect> list = aspectService.list();
        for (BuilderAspect builderAspect : list) {
            FileUtil.appendUtf8String(JSON.toJSONString(builderAspect) + "\n", aspectPath);
        }
    }

    @Test
    public void testMigrationAspectWriteIgnite() {
        List<String> list = FileUtil.readUtf8Lines(aspectPath);
        for (String data : list) {
            BuilderAspect builderAspect = JSON.parseObject(data, BuilderAspect.class);
            System.out.println("code: " + builderAspect.getCode());
            aspectService.saveOrUpdate(builderAspect);
//            break;
        }
    }

    @Test
    public void testMigrationTwinningVersionReadMysql() {
        List<BuilderTwinningVersion> list = twinningVersionService.list();
        for (BuilderTwinningVersion builderTwinningVersion : list) {
            FileUtil.appendUtf8String(JSON.toJSONString(builderTwinningVersion) + "\n", twinningVersionPath);
        }
    }

    @Test
    public void testMigrationTwinningVersionWriteIgnite() {
        List<String> list = FileUtil.readUtf8Lines(twinningVersionPath);
        for (String data : list) {
            BuilderTwinningVersion builderTwinningVersion = JSON.parseObject(data, BuilderTwinningVersion.class);
            System.out.println("code: " + builderTwinningVersion.getVersion());
            twinningVersionService.saveOrUpdate(builderTwinningVersion);
//            break;
        }
    }

    public static void main(String[] args) {
        String text = "{\"id\": \"05729ae3539a4e1eaa29b8af4a0a0408\", \"code\": \"testmodel01\", \"name\": \"testmodel01\", \"version\": \"V1\", \"category\": \"自定义模型\", \"services\": [], \"modelType\": \"AspectModel\", \"originType\": \"UserDef\", \"properties\": [{\"code\": \"modelParam1\", \"name\": \"modelParam1\", \"order\": 1, \"dataType\": \"int\", \"isLogged\": true, \"isPrivate\": true, \"extraInfos\": {\"maxLength\": 10}, \"isReadOnly\": true, \"sourceName\": \"testmodel01\", \"sourceType\": \"AspectModel\", \"description\": \"param1\", \"isLocalOnly\": true, \"isPersistent\": true, \"extraInfoCollection\": {}}, {\"code\": \"modelParam2\", \"name\": \"modelParam2\", \"order\": 2, \"dataType\": \"long\", \"isLogged\": true, \"isPrivate\": true, \"extraInfos\": {\"maxLength\": 10}, \"isReadOnly\": true, \"sourceName\": \"testmodel01\", \"sourceType\": \"AspectModel\", \"description\": \"modelParam2\", \"isLocalOnly\": true, \"isPersistent\": true, \"extraInfoCollection\": {}}], \"description\": \"testmodel01222233232323\", \"lastModifiedTimestamp\": 1710209609494, \"serviceImplementations\": []}";
        AspectDefinition aspectDefinition = JSON.parseObject(text, AspectDefinition.class);
        System.out.println(aspectDefinition.getName());
    }
}
