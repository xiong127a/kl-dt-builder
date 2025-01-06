package com.zb;

import com.alibaba.fastjson.JSON;
import org.junit.jupiter.api.Test;

import java.util.*;

public class ZkServiceDiscoveryImplTest {

    @Test
    public void testDoFailureOver() {
        Map<String, Set<String>> digitalTwinInstanceMapOld = new HashMap<>();
        digitalTwinInstanceMapOld.put("192.168.6.104", new HashSet<>(Arrays.asList("twin1", "twin2", "twin11")));
        digitalTwinInstanceMapOld.put("192.168.6.87", new HashSet<>(Arrays.asList("twin3", "twin4", "twin33")));
        digitalTwinInstanceMapOld.put("192.168.6.86", new HashSet<>(Arrays.asList("twin5", "twin6", "twin7", "twin51")));

        Set<String> newNodes = new HashSet<>();
        newNodes.add("192.168.6.85");
        newNodes.add("192.168.6.84");
        newNodes.add("192.168.6.83");

        addNodesAndDistribute(digitalTwinInstanceMapOld, newNodes);

    }

    public void addNodesAndDistribute(Map<String, Set<String>> digitalTwinInstanceMap, Set<String> newNodes) {
        System.out.println("旧的拓扑：" + JSON.toJSON(digitalTwinInstanceMap));
        Set<String> allNodesSet = new HashSet<>();
        allNodesSet.addAll(digitalTwinInstanceMap.keySet());
        allNodesSet.addAll(newNodes);

        // 获取所有现有的孪生体
        List<String> allValues = new ArrayList<>();
        for (Set<String> values : digitalTwinInstanceMap.values()) {
            allValues.addAll(values);
        }

        // 清空原有map
        Map<String, Set<String>> digitalTwinInstanceMapNew = new HashMap<>();

        // 计算每个节点应该分配的value数量
        int numberOfNodes = digitalTwinInstanceMap.size() + newNodes.size();
        int valuesPerNode = allValues.size() / numberOfNodes;
        //不够均分时剩余的孪生体
        int remainder = allValues.size() % numberOfNodes;


        // 分配value到每个现有节点
        Iterator<String> valueIterator = allValues.iterator();
        for (String node : allNodesSet) {
            Set<String> nodeValues = new HashSet<>();
            for (int i = 0; i < valuesPerNode; i++) {
                if (valueIterator.hasNext()) {
                    nodeValues.add(valueIterator.next());
                    //去除已添加的孪生体
                    valueIterator.remove();
                }
            }
            digitalTwinInstanceMapNew.put(node, nodeValues);
        }

        // 分配value到每个新节点
        List<String> newNodeList = new ArrayList<>(newNodes);
        int newNodeIndex = 0;
        while (remainder > 0) {
            String newNode = newNodeList.get(newNodeIndex);
            Set<String> newNodeValues = digitalTwinInstanceMapNew.getOrDefault(newNode, new HashSet<>());
            if (valueIterator.hasNext()) {
                newNodeValues.add(valueIterator.next());
                digitalTwinInstanceMapNew.put(newNode, newNodeValues);
                remainder--;
            }
            //不够均分时，多余的孪生体遍历新节点放
            newNodeIndex = (newNodeIndex + 1) % newNodeList.size();
        }

        System.out.println("新的拓扑：" + JSON.toJSON(digitalTwinInstanceMapNew));
    }

}
