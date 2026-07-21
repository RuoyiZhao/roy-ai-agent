package com.yupi.royaiagent.tools.scraper;

import com.yupi.royaiagent.config.BrowserManager;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = {BrowserManager.class,
                            PlaywrightFetcher.class
                            }
                )
class PlaywrightFetcherTest {

    @Resource
    private PlaywrightFetcher playwrightFetcher;

    @Test
    void testForcePlaywright() {

        String html = playwrightFetcher.fetch("https://mbd.baidu.com/newspage/data/dtlandingsuper?nid=dt_3682855511424761683&sourceFrom=search_a");

        System.out.println(html.substring(0, 500));

        assertTrue(html.contains("https://zhuanlan.zhihu.com/p/622034577"));


    }
}