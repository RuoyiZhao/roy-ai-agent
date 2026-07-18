package com.yupi.royaiagent.tools;
import cn.hutool.http.HttpUtil;
import com.yupi.royaiagent.service.WebResourceCache;
import com.yupi.royaiagent.tools.model.ImageInfo;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 图片抓取工具
 */
@Component
public class ImageExtractTool {

    private final WebResourceCache webResourceCache;

    public ImageExtractTool(WebResourceCache webResourceCache) {
        this.webResourceCache = webResourceCache;
    }

    //@Tool(description = "Extract high-quality image information from article HTML content")
    @Tool(
            description = """
        Extract image information from a previously scraped web page.
        
        This tool reads the HTML content associated with the given resourceId,
        analyzes image elements in the page, and returns image URLs and metadata.
        
        Use this tool when you need to obtain images from a webpage that has
        already been scraped by WebScrapingTool.
        """
    )
    public List<ImageInfo> extractImages(
            @ToolParam(
                    description = """
            The unique resource ID returned by WebScrapingTool.
            It identifies the stored HTML resource that should be analyzed.
            Do not provide a URL or raw HTML content.
            """
            )
            String resourceId) {

        List<ImageInfo> result = new ArrayList<>();

        String articleHtml = webResourceCache.get(resourceId);

        if(articleHtml == null){
            throw new RuntimeException(
                    "Resource not found: " + resourceId
            );
        }

        Document doc = Jsoup.parse(articleHtml);

        for (Element img : doc.select("img")) {

            String url = getImageUrl(img);

            if (url.isBlank()) {
                continue;
            }

            ImageInfo info = new ImageInfo();

            info.setUrl(url);

            info.setAlt(img.attr("alt"));

            info.setTitle(img.attr("title"));

            // 图片父节点正文
            String nearby = img.parent().text();

            if (nearby.length() > 50) {
                nearby = nearby.substring(0, 50);
            }

            info.setNearbyText(nearby);

            result.add(info);

            if (result.size() >= 5) {
                break;
            }

        }
        return result;
    }

    private String getImageUrl(Element img) {

        String[] attrs = {
                "src",
                "data-src",
                "data-original",
                "data-lazy-src",
                "data-image",
                "data-thumb"
        };

        for (String attr : attrs) {

            String url = img.attr(attr);

            if (!url.isBlank()) {
                return url;
            }

        }

        return "";
    }
}
