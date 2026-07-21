package com.yupi.royaiagent.tools;

import com.yupi.royaiagent.service.WebResourceCache;
import com.yupi.royaiagent.tools.model.WebPageContent;
import com.yupi.royaiagent.tools.scraper.PlaywrightFetcher;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class WebScrapingToolTest {


    @Resource
    private WebResourceCache webResourceCache;
    @Resource
    private PlaywrightFetcher playwrightFetcher;

    @Test
    void scrapeWebPage() {

        WebScrapingTool webScrapingTool = new WebScrapingTool(webResourceCache, playwrightFetcher);
        String url = "https://pub-zhtb.hizh.cn/a/202307/14/AP64b104c0e4b0446cf6ac3e7d.html";
        WebPageContent webPageContent = webScrapingTool.scrapeWebPage(url);
        Assertions.assertNotNull(webPageContent);
    }
}