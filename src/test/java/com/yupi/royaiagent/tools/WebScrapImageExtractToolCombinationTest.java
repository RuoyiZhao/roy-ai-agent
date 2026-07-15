package com.yupi.royaiagent.tools;

import com.yupi.royaiagent.tools.model.WebPageContent;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;

public class WebScrapImageExtractToolCombinationTest {

    @Test
    void testWebScrapImageExtractToolCombination(){
        WebScrapingTool webScrapingTool = new WebScrapingTool();
        String url = "https://zhidao.baidu.com/question/1937868908632793107.html";
        WebPageContent webPageContent = webScrapingTool.scrapeWebPage(url);

        ImageExtractTool imageExtractTool = new ImageExtractTool();
        List<String> imageUrlList = imageExtractTool.extractImages(webPageContent.getArticleHtml());
        assertNotNull(imageUrlList);
    }
}
