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
            @ToolParam(description = "HTML content of the web page") String url) {

        List<String> imageUrls = new ArrayList<>();

        try {
            // ✅ 1. 获取 HTML
            String html = HttpUtil.createGet(url)
                    .header("User-Agent", "Mozilla/5.0")
                    .timeout(5000)
                    .execute()
                    .body();

            // ✅ 2. 解析 HTML（关键：带 baseUrl）
            Document doc = Jsoup.parse(html, url);

            for (Element img : doc.select("img")) {

                String imageUrl = "";

                // ✅ 兼容懒加载
                if (img.hasAttr("data-src")) {
                    imageUrl = img.absUrl("data-src");
                } else if (img.hasAttr("data-original")) {
                    imageUrl = img.absUrl("data-original");
                } else if (img.hasAttr("src")) {
                    imageUrl = img.absUrl("src");
                }

                // ❌ 过滤无效图片
                if (imageUrl == null || imageUrl.isEmpty()) continue;
                if (imageUrl.startsWith("data:")) continue;
                if (imageUrl.contains("logo") || imageUrl.contains("icon")) continue;

                // ❌ 过滤非图片格式
                if (!(imageUrl.endsWith(".jpg") ||
                        imageUrl.endsWith(".png") ||
                        imageUrl.endsWith(".jpeg") ||
                        imageUrl.endsWith(".webp"))) {
                    continue;
                }

                imageUrls.add(imageUrl);

                // ✅ 控制数量（非常关键）
                if (imageUrls.size() >= 5) break;
            }

        } catch (Exception e) {
            return List.of("Error extracting images: " + e.getMessage());
        }

        return imageUrls;
    }
}
