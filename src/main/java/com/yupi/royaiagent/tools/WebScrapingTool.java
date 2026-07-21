package com.yupi.royaiagent.tools;


import com.yupi.royaiagent.service.WebResourceCache;
import com.yupi.royaiagent.tools.model.WebPageContent;
import com.yupi.royaiagent.tools.scraper.PlaywrightFetcher;
import jakarta.annotation.Resource;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * 网页抓取工具 （只抓取正文内容）
 */
@Component
public class WebScrapingTool {


    private final WebResourceCache webResourceCache;

    private final PlaywrightFetcher playwrightFetcher;

    public WebScrapingTool(WebResourceCache webResourceCache, PlaywrightFetcher playwrightFetcher) {
        this.webResourceCache = webResourceCache;
        this.playwrightFetcher = playwrightFetcher;
    }

    @Tool(description = "Scrape the main content of the web page")
    public WebPageContent scrapeWebPage(@ToolParam(description = "URL of the web page") String url) {

        Document document = null;
        String mainText = "";

        try {
            try {

                System.out.println("Webscrapping tool try jsoup ");

                document = fetchByJsoup(url);

                mainText = extractMainText(document);

            } catch (Exception e) {

                System.out.println("[WebScrapingTool] Jsoup failed: " + e.getMessage());

            }

            if (mainText.length() < 80 || document == null) {

                System.out.println("[WebScrapingTool] Jsoup content too short, fallback to Playwright: " + url);

                document = fetchByPlaywright(url);

                mainText = extractMainText(document);
            }

            String resourceId = webResourceCache.save(findMainElement(document).html());

            return new WebPageContent(
                    document.title(),
                    mainText,
                    //article.html()
                    resourceId
            );

        } catch (Exception e) {

            return new WebPageContent(
                    "",
                    "Error : " + e.getMessage(),
                    ""
            );
        }
    }


    private Document fetchByJsoup(String url) throws Exception {

        return Jsoup.connect(url)
                .userAgent("Mozilla/5.0")
                .timeout(8000)
                .get();
    }

    private Document fetchByPlaywright(String url) {

        String html = playwrightFetcher.fetch(url);

        return Jsoup.parse(html);
    }


    private String extractMainText(Document document) {

        Element article = findMainElement(document);

        String text = article.text()
                .replaceAll("\\s+", " ")
                .trim();

        // 截断，避免 token 太长
        if (text.length() > 400) {
            text = text.substring(0, 400);
        }

        return text;
    }

    private Element findMainElement(Document document) {

        document.select("script,style,noscript,iframe,svg").remove();
        document.select("header,footer,nav,aside").remove();

        String[] selectors = {
                "article",
                "main",
                ".content",
                ".article",
                ".post",
                ".entry-content",
                "#content",
                "#main"
        };

        for (String selector : selectors) {

            Element article = document.selectFirst(selector);

            if (article != null) {
                return article;
            }
        }

        return document.body();

    }
}
