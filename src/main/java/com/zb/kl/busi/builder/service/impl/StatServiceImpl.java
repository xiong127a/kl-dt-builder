package com.zb.kl.busi.builder.service.impl;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.zb.kl.busi.builder.manager.TwinningManager;
import com.zb.kl.busi.builder.service.IStatService;
import com.zb.kl.kldtmetadata.metadata.BaseModelDefinition;
import com.zb.kl.kldtmetadata.metadata.TwinningDefinition;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * 统计服务实现
 *
 * @author qianyue
 * @since 2024-03-04
 */
@Component
public class StatServiceImpl implements IStatService {

    @Resource
    private TwinningManager twinningManager;

    @Override
    public JSONObject stat(String name, List<String> ids) {
        JSONObject retObj = new JSONObject();
        int countTwinning = 0;
        int countTwinningService = 0;
        if (ids != null && ids.size() > 0 && StrUtil.isNotEmpty(name)) {
            List<TwinningDefinition> defList = new ArrayList<>();
            for (String id : ids) {
                TwinningDefinition twinningDefinition = (TwinningDefinition) twinningManager.getDefinitionCache().get(id);
                if (twinningDefinition != null) {
                    defList.add(twinningDefinition);
                }
            }
            for (TwinningDefinition def : defList) {
                if (def.getName().contains(name)) {
                    countTwinning++;
                    countTwinningService += def.getServices().size();
                }
            }
        } else if (ids != null && ids.size() > 0) {
            List<TwinningDefinition> defList = new ArrayList<>();
            for (String id : ids) {
                TwinningDefinition twinningDefinition = (TwinningDefinition) twinningManager.getDefinitionCache().get(id);
                if (twinningDefinition != null) {
                    defList.add(twinningDefinition);
                }
            }
            for (TwinningDefinition def : defList) {
                    countTwinning++;
                    countTwinningService += def.getServices().size();
            }
        } else if (StrUtil.isNotEmpty(name)) {
            for (BaseModelDefinition def : twinningManager.values()) {
                if (def.getName().contains(name)) {
                    countTwinning++;
                    countTwinningService += def.getServices().size();
                }
            }
        } else {
            for (BaseModelDefinition def : twinningManager.values()) {
                countTwinning++;
                countTwinningService += def.getServices().size();
            }
        }
        retObj.put("onlineRunCount", countTwinning);
        retObj.put("onlineServiceCount", countTwinningService);
        return retObj;
    }
}
