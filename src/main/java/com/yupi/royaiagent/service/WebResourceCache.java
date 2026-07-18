package com.yupi.royaiagent.service;


import cn.hutool.core.lang.UUID;
import opennlp.tools.util.Cache;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class WebResourceCache {

    private final Map<String, String> cache =
            new HashMap<>();


    /**
     * 保存网页资源
     * @param html
     * @return
     */
    public String save(String html) {

        String resourceId = UUID.randomUUID().toString();

        cache.put(resourceId, html);

        return resourceId;
    }

    /**
     * 获取网页资源
     * @param resourceId
     * @return
     */
    public String get(String resourceId) {
        return cache.get(resourceId);
    }

    /**
     * 删除网页资源
     * @param resourceId
     */
    public void remove(String resourceId) {
        cache.remove(resourceId);
    }

}
