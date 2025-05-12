package com.zb;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zb.kl.KlDtBuilderApplication;
import com.zb.kl.busi.builder.entity.BuilderAspect;
import com.zb.kl.busi.builder.entity.BuilderTwinning;
import com.zb.kl.busi.builder.service.IBuilderAspectService;
import com.zb.kl.busi.builder.service.IBuilderTwinningService;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * 数据库中数据修复（关键字id\code\name统一）
 *
 * @author qianyue
 * @since 2024-06-24
 */
@RunWith(SpringRunner.class)//要导入的测试类
@SpringBootTest(classes = KlDtBuilderApplication.class)//启动时需要加载的主类
public class DataRepairTest {

    @Resource
    private IBuilderAspectService aspectService;
    @Resource
    private IBuilderTwinningService twinningService;

    /**
     * 数字模型表数据修复
     */
    @Test
    public void testAspectRepair() {
        LambdaQueryWrapper<BuilderAspect> wrapper = new LambdaQueryWrapper<>();
//        wrapper.eq(BuilderAspect::getId, "e590c3a719b34997a2c7f422af5e6afc");
        wrapper.orderByDesc(BuilderAspect::getCreateTime);
//        wrapper.last("limit 1");
        List<BuilderAspect> list = aspectService.list(wrapper);
        List<BuilderAspect> newAspectList = new ArrayList<>();
        for (BuilderAspect builderAspect : list) {
            System.out.println("id -------------> " + builderAspect.getId());
            String data = builderAspect.getData();
            JSONObject definitionObj = JSONObject.parseObject(data);
            // 基础
            String baseCode = definitionObj.getString("code");
            if (baseCode == null) {
                String baseName = definitionObj.getString("name");
                definitionObj.put("code", baseName);
                String baseShowName = definitionObj.getString("showName");
                if (baseShowName != null) {
                    definitionObj.put("name", baseShowName);
                    definitionObj.remove("showName");
                }
            }
            // 属性
            JSONArray propertiesArr = definitionObj.getJSONArray("properties");
            if (propertiesArr != null) {
                for (int i = 0; i < propertiesArr.size(); i++) {
                    JSONObject propObj = propertiesArr.getJSONObject(i);
                    String code = propObj.getString("code");
                    if (code == null) {
                        String propName = propObj.getString("name");
                        propObj.put("code", propName);
                    }
                }
            }
            // 订阅
            JSONArray subscriptionsArr = definitionObj.getJSONArray("subscriptions");
            if (subscriptionsArr != null) {
                for (int i = 0; i < subscriptionsArr.size(); i++) {
                    JSONObject eleObj = subscriptionsArr.getJSONObject(i);
                    String code = eleObj.getString("code");
                    if (code == null) {
                        String name = eleObj.getString("name");
                        eleObj.put("code", name);
                    }
                    JSONObject extraInfosObj = eleObj.getJSONObject("extraInfos");
                    if (extraInfosObj != null) {
                        String source = extraInfosObj.getString("code");
                        if (source != null) {
                            extraInfosObj.put("source", source);
                            extraInfosObj.remove("code");
                        }
                    }
                }
            }
            // 服务
            JSONArray servicesArr = definitionObj.getJSONArray("services");
            if (servicesArr != null) {
                for (int i = 0; i < servicesArr.size(); i++) {
                    JSONObject eleObj = servicesArr.getJSONObject(i);
                    String code = eleObj.getString("code");
                    if (code == null) {
                        String name = eleObj.getString("name");
                        eleObj.put("code", name);
                        String showName = eleObj.getString("showName");
                        if (showName != null) {
                            eleObj.put("name", showName);
                            eleObj.remove("showName");
                        }
                    }
                }
            }
            // 服务实现
            JSONArray serviceImplementationsArr = definitionObj.getJSONArray("serviceImplementations");
            if (serviceImplementationsArr != null) {
                for (int i = 0; i < serviceImplementationsArr.size(); i++) {
                    JSONObject eleObj = serviceImplementationsArr.getJSONObject(i);
                    String code = eleObj.getString("code");
                    if (code == null) {
                        String name = eleObj.getString("name");
                        eleObj.put("code", name);
                        String showName = eleObj.getString("showName");
                        if (showName != null) {
                            eleObj.put("name", showName);
                            eleObj.remove("showName");
                        }
                    }
                    JSONObject extraInfosObj = eleObj.getJSONObject("extraInfos");
                    if (extraInfosObj != null) {
                        String source = extraInfosObj.getString("source");
                        if (source == null) {
                            String code2 = extraInfosObj.getString("code");
                            if (code2 != null) {
                                extraInfosObj.put("source", code2);
                                extraInfosObj.remove("code");
                            }
                        }
                    }
                }
            }
            String newData = definitionObj.toJSONString();
            System.out.println("---->   " + newData);
            builderAspect.setData(newData);
            builderAspect.setCode(definitionObj.getString("code"));
            newAspectList.add(builderAspect);
        }
        System.out.println("----------------------------------------------------");
        System.out.println(JSONObject.toJSONString(newAspectList));
        boolean result = aspectService.saveOrUpdateBatch(newAspectList);
        Assert.assertTrue(result);
    }

    /**
     * 孪生体模型表数据修复
     */
    @Test
    public void testTwinningRepair() {
        LambdaQueryWrapper<BuilderTwinning> wrapper = new LambdaQueryWrapper<>();
//        wrapper.eq(BuilderAspect::getId, "4bde01d660f4461ba56d158b820adfd9_12771259453344");
        wrapper.orderByDesc(BuilderTwinning::getCreateTime);
//        wrapper.last("limit 1");
        List<BuilderTwinning> list = twinningService.list(wrapper);
        List<BuilderTwinning> newTwinningList = new ArrayList<>();
        for (BuilderTwinning builderTwinning : list) {
            System.out.println("id -------------> " + builderTwinning.getId());
            String data = builderTwinning.getData();
            JSONObject definitionObj = JSONObject.parseObject(data);
            // 基础
            String baseSource = definitionObj.getString("source");
            if (baseSource == null) {
                String baseCode = definitionObj.getString("code");
                if (baseCode != null) {
                    definitionObj.put("source", baseCode);
                    definitionObj.remove("code");
                }
            }
            String baseCode = definitionObj.getString("code");
            if (baseCode == null) {
                String baseName = definitionObj.getString("name");
                definitionObj.put("code", baseName);
                String baseShowName = definitionObj.getString("showName");
                if (baseShowName != null) {
                    definitionObj.put("name", baseShowName);
                    definitionObj.remove("showName");
                }
            }
            // 属性
            JSONArray propertiesArr = definitionObj.getJSONArray("properties");
            if (propertiesArr != null) {
                for (int i = 0; i < propertiesArr.size(); i++) {
                    JSONObject propObj = propertiesArr.getJSONObject(i);
                    String code = propObj.getString("code");
                    if (code == null) {
                        String propName = propObj.getString("name");
                        propObj.put("code", propName);
                    }
                    String showName = propObj.getString("showName");
                    if (showName != null) {
                        propObj.put("name", showName);
                        propObj.remove("showName");
                    }
                }
            }
            // 订阅
            JSONArray subscriptionsArr = definitionObj.getJSONArray("subscriptions");
            if (subscriptionsArr != null) {
                for (int i = 0; i < subscriptionsArr.size(); i++) {
                    JSONObject eleObj = subscriptionsArr.getJSONObject(i);
                    String code = eleObj.getString("code");
                    if (code == null) {
                        String name = eleObj.getString("name");
                        eleObj.put("code", name);
                    }
                    JSONObject extraInfosObj = eleObj.getJSONObject("extraInfos");
                    if (extraInfosObj != null) {
                        String source = extraInfosObj.getString("code");
                        if (source != null) {
                            extraInfosObj.put("source", source);
                            extraInfosObj.remove("code");
                        }
                    }
                }
            }
            // 服务
            JSONArray servicesArr = definitionObj.getJSONArray("services");
            if (servicesArr != null) {
                for (int i = 0; i < servicesArr.size(); i++) {
                    JSONObject eleObj = servicesArr.getJSONObject(i);
                    String code = eleObj.getString("code");
                    if (code == null) {
                        String name = eleObj.getString("name");
                        eleObj.put("code", name);
                        String showName = eleObj.getString("showName");
                        if (showName != null) {
                            eleObj.put("name", showName);
                            eleObj.remove("showName");
                        }
                    }
                }
            }
            // 服务实现
            JSONArray serviceImplementationsArr = definitionObj.getJSONArray("serviceImplementations");
            if (serviceImplementationsArr != null) {
                for (int i = 0; i < serviceImplementationsArr.size(); i++) {
                    JSONObject eleObj = serviceImplementationsArr.getJSONObject(i);
                    String code = eleObj.getString("code");
                    if (code == null) {
                        String name = eleObj.getString("name");
                        eleObj.put("code", name);
                        String showName = eleObj.getString("showName");
                        if (showName != null) {
                            eleObj.put("name", showName);
                            eleObj.remove("showName");
                        }
                    }
                    JSONObject extraInfosObj = eleObj.getJSONObject("extraInfos");
                    if (extraInfosObj != null) {
                        String source = extraInfosObj.getString("source");
                        if (source == null) {
                            String code2 = extraInfosObj.getString("code");
                            if (code2 != null) {
                                extraInfosObj.put("source", code2);
                                extraInfosObj.remove("code");
                            }
                        }
                    }
                }
            }
            // 属性绑定
            JSONArray propertyBindingsArr = definitionObj.getJSONArray("propertyBindings");
            if (propertyBindingsArr != null) {
                for (int i = 0; i < propertyBindingsArr.size(); i++) {
                    JSONObject eleObj = propertyBindingsArr.getJSONObject(i);
                    String code = eleObj.getString("code");
                    if (code == null) {
                        String name = eleObj.getString("name");
                        eleObj.put("code", name);
                        String showName = eleObj.getString("showName");
                        if (showName != null) {
                            eleObj.put("name", showName);
                            eleObj.remove("showName");
                        }
                    }
                }
            }
            // 关系
            JSONObject entityReferencesObj = definitionObj.getJSONObject("entityReferences");
            if (entityReferencesObj != null) {
                JSONArray referencesArr = entityReferencesObj.getJSONArray("references");
                if (referencesArr != null) {
                    for (int i = 0; i < referencesArr.size(); i++) {
                        JSONObject eleObj = referencesArr.getJSONObject(i);
                        String modelCode = eleObj.getString("modelCode");
                        if (modelCode == null) {
                            String modelName = eleObj.getString("modelName");
                            if (modelName != null) {
                                eleObj.put("modelCode", modelName);
                                eleObj.remove("modelName");
                            }
                        }
                    }
                }
            }
            String newData = definitionObj.toJSONString();
            System.out.println("---->   " + newData);
            builderTwinning.setData(newData);
            if (builderTwinning.getCode() == null) {
                builderTwinning.setCode(definitionObj.getString("code"));
            }
            newTwinningList.add(builderTwinning);
        }
        System.out.println("=============================================================");
        System.out.println(JSONObject.toJSONString(newTwinningList));
        boolean result = twinningService.saveOrUpdateBatch(newTwinningList);
        Assert.assertTrue(result);
    }
}
