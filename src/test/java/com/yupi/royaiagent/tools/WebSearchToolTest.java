package com.yupi.royaiagent.tools;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;


@SpringBootTest
class WebSearchToolTest {

    @Value("${search-api.api-key}")
    private String searchApiKey;

    @Test
    void searchWeb() {
        WebSearchTool webSearchTool = new WebSearchTool(searchApiKey);
        //String query = "romantic date spots near Jianghan Road Pedestrian Street Wuhan";
        String query = "武汉 热门景点 图片 资源 旅游网站 推荐 景点 高清";

        String result = webSearchTool.searchWeb(query);
        Assertions.assertNotNull(result);
    }
}