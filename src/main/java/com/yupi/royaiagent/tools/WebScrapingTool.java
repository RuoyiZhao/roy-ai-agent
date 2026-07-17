package com.yupi.royaiagent.tools;


import com.yupi.royaiagent.tools.model.WebPageContent;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.io.IOException;

/**
 * 网页抓取工具 （只抓取正文内容）
 */
public class WebScrapingTool {

    @Tool(description = "Scrape the main content of the web page")
    public WebPageContent scrapeWebPage(@ToolParam(description = "URL of the web page") String url) {

        try {

            Document doc = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0")
                    .timeout(8000)
                    .get();

            // 去掉无关内容
            doc.select("script,style,noscript,iframe,svg").remove();
            doc.select("header,footer,nav,aside").remove();

            Element article = null;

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
                article = doc.selectFirst(selector);
                if (article != null) {
                    break;
                }
            }

            if (article == null) {
                article = doc.body();
            }

            String text = article.text();

            text = text.replaceAll("\\s+", " ").trim();

            if (text.length() > 4000) {
                text = text.substring(0, 4000);
            }

            return new WebPageContent(
                    doc.title(),
                    text,
                    article.html()
            );

        } catch (Exception e) {

            return new WebPageContent(
                    "",
                    "Error : " + e.getMessage(),
                    ""
            );
        }
    }
}
