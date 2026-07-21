package com.yupi.royaiagent.config;


import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Playwright;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.Data;
import org.springframework.stereotype.Component;

@Component
@Data
public class BrowserManager {

    private Playwright playwright;

    private Browser browser;

    @PostConstruct
    public void init() {

        playwright = Playwright.create();

        browser = playwright.chromium()
                .launch(new BrowserType.LaunchOptions().setHeadless(true));

    }

    @PreDestroy
    public void destroy(){

        if(browser != null){
            browser.close();
        }

        if(playwright != null){
            playwright.close();
        }
    }
}
