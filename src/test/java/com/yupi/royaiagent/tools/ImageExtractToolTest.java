package com.yupi.royaiagent.tools;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ImageExtractToolTest {

    @Test
    void extractImages() {

        ImageExtractTool imageExtractTool = new ImageExtractTool();
        String url = "https://www.codefather.cn";
        List<String> imageUrlList = imageExtractTool.extractImages(url);
        assertNotNull(imageUrlList);
    }
}