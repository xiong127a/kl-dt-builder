package com.zb.kl.busi.builder.manager;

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
}
