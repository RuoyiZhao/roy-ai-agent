package com.yupi.royaiagent.tools;


import com.yupi.royaiagent.service.WebResourceCache;
import com.yupi.royaiagent.tools.model.ResourceContext;
import com.yupi.royaiagent.tools.scraper.PlaywrightFetcher;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 集中的工具注册类
 */
@Configuration
public class ToolRegistration {

    @Value("${search-api.api-key}")
    private String searchApiKey;

    @Bean
    public ToolCallback[] allTools(WebResourceCache webResourceCache, ResourceContext resourceContext, PlaywrightFetcher playwrightFetcher) {

        FIleOperationTool fileOperationTool = new FIleOperationTool();
        WebSearchTool webSearchTool = new WebSearchTool(searchApiKey);
        WebScrapingTool webScrapingTool = new WebScrapingTool(webResourceCache, playwrightFetcher);
        ImageExtractTool imageExtractTool = new ImageExtractTool(webResourceCache);
        ResourceDownloadTool resourceDownloadTool = new ResourceDownloadTool(resourceContext);
        TerminalOperationTool terminalOperationTool = new TerminalOperationTool();
        PDFGenerationTool pdfGenerationTool = new PDFGenerationTool(resourceContext);
        TerminateTool terminateTool = new TerminateTool();

        return ToolCallbacks.from(
                fileOperationTool,
                webSearchTool,
                webScrapingTool,
                imageExtractTool,
                resourceDownloadTool,
                terminalOperationTool,
                pdfGenerationTool,
                terminateTool
        );
    }
}
