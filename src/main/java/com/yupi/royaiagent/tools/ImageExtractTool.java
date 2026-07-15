package com.yupi.royaiagent.tools;
import cn.hutool.http.HttpUtil;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ImageExtractTool {

    @Tool(description = "Extract high-quality image URLs from HTML content")
    public List<String> extractImages(
            @ToolParam(description = "Article HTML") String articleHtml) {

        List<String> images = new ArrayList<>();

        try {

            Document doc = Jsoup.parse(articleHtml);

            for (Element img : doc.select("img")) {

                String imageUrl = getImageUrl(img);

                if (imageUrl.isBlank()) {
                    continue;
                }

                String lower = imageUrl.toLowerCase();

                if (lower.contains("logo")
                        || lower.contains("icon")
                        || lower.contains("avatar")
                        || lower.contains("banner")
                        || lower.contains("ads")
                        || lower.contains("qrcode")) {
                    continue;
                }

                images.add(imageUrl);

                if (images.size() >= 5) {
                    break;
                }

            }

        } catch (Exception e) {

            return List.of(
                    "Error : " + e.getMessage()
            );

        }

        return images;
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
