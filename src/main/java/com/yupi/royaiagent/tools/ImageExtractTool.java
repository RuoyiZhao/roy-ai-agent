package com.yupi.royaiagent.tools;
import cn.hutool.http.HttpUtil;
import com.yupi.royaiagent.tools.model.ImageInfo;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 图片抓取工具
 */
public class ImageExtractTool {

    @Tool(description = "Extract high-quality image information from article HTML content")
    public List<ImageInfo> extractImages(
            @ToolParam(description = "Article HTML") String articleHtml) {

        List<ImageInfo> result = new ArrayList<>();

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
