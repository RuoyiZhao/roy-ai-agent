package com.yupi.royaiagent.tools.scraper;


import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.WaitUntilState;
import com.yupi.royaiagent.config.BrowserManager;
import org.springframework.stereotype.Component;

@Component
public class PlaywrightFetcher {

    private final BrowserManager browserManager;

    public PlaywrightFetcher(BrowserManager browserManager) {
        this.browserManager = browserManager;
    }

    public String fetch(String url) {

        Browser browser = browserManager.getBrowser();

        BrowserContext context = browser.newContext();

        Page page = context.newPage();

        try {
            page.navigate(url, new Page.NavigateOptions().setWaitUntil(WaitUntilState.NETWORKIDLE));

            // 给JS一点执行时间
            page.waitForTimeout(1000);

            return page.content();

        }finally {

            page.close();
            context.close();
        }

    }
}
