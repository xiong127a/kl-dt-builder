package com.zb.kl.busi.builder.manager;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.zb.kl.kldtcommons.metadata.AspectDefinition;
import com.zb.kl.kldtcommons.metadata.BaseModelDefinition;
import com.zb.kl.parser.AspectParser;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 数字模型管理器 *
 * @author qianyue
 * @since 2024-01-31
 */
@Component
public class AspectManager extends BuilderManager {

    @Resource
    private AspectParser aspectParser;

    public AspectParser getParser() {
        return aspectParser;
    }

    @Override
    public String getName(BaseModelDefinition definition) {
        return definition.getName();
    }

    @Override
    public BaseModelDefinition build(BaseModelDefinition currDefinition) {
        AspectDefinition definition = (AspectDefinition) currDefinition;
        AspectDefinition baseDocument = aspectParser.getCacheMap().get("AspectModel");
        // 获取内置数字模型
        return definition.build(baseDocument);
    }

    /**
     * 根据id数组获取多个数字模型（数组）
     * @param aspectIds id数组
     * @return 多个数字模型（数组）
     */
    public JSONArray getAspectArray(String... aspectIds) {
        assert aspectIds != null;
        JSONArray aspectArr = new JSONArray();
        for (String aspectId : aspectIds) {
            AspectDefinition aspectDefinition = (AspectDefinition) this.getAndBuildById(aspectId);
            String s = JSONObject.toJSONString(aspectDefinition);
            aspectDefinition = JSONObject.parseObject(s, AspectDefinition.class);
            aspectArr.add(aspectDefinition);
        }
        return aspectArr;
    }
}
