package com.yupi.royaiagent.app;

import cn.hutool.core.lang.UUID;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class LoveAppTest {

    @Resource
    LoveApp loveApp;

    @Test
    void testChat() {
        String chatId = UUID.randomUUID().toString();
        // 第一轮
        String message = " 你好，我是程序员 roy";
        String answer = loveApp.doChat(message, chatId);
        // 第二轮
        message = " 我想和我的朋友谈恋爱,它的名字是coco";
        answer = loveApp.doChat(message, chatId);
        Assertions.assertNotNull(answer);
        // 第三轮
        message = " 我刚刚跟你说的我的朋友叫什么来着？帮我回忆一下";
        answer = loveApp.doChat(message, chatId);
        Assertions.assertNotNull(answer);
    }

    @Test
    void doChatWithRag() {
        String chatId = UUID.randomUUID().toString();
        String message = "今天的天气怎么样？";
        String answer = loveApp.doChatWithRag(message, chatId);
        assertNotNull(answer);
    }

    @Test
    void doChatWithReport() {
        String chatId = UUID.randomUUID().toString();
        String message = "你好，我是程序员 Roy, 我想染另一半更爱我，但我不知道怎么做";
        LoveApp.LoveReport loveReport = loveApp.doChatWithReport(message, chatId);
        assertNotNull(loveReport);
    }

    @Test
    void doChatWithTools() {

        // 测试联网搜索问题的答案
        testMessage("周末和女朋友去武汉约会，搜索武汉热门的旅游景点,并且生成一些景点图片");

        // 测试网页抓取能力
        testMessage("抓取 https://codefather.cn 的首页内容");

        // 测试资源下载，图片下载
        testMessage("下载一张以蓝天白云为背景的图片文件");

        // 测试终端操作，执行代码
        testMessage("执行 Python3 脚本来执行数据分析");

        // 测试文件操作，保存用户档案
        testMessage("保存我的恋爱档案为文件");

        // 测试 PDF 生成
        testMessage("生成一份 ’武汉景点一日游计划‘PDF，包含时间和旅游地点");


    }

    private void testMessage(String message) {

        String chatId = UUID.randomUUID().toString();
        String answer = loveApp.doChatWithTools(message, chatId);
        Assertions.assertNotNull(answer);

    }

    @Test
    void doChatWithMcp() {
        String chatId = UUID.randomUUID().toString();
        // 测试地图 MCP 服务
        String message = "我的朋友住在武汉江汉路步行街，帮我找到附近3公里以内合适的约会地点";
        String answer = loveApp.doChatWithMcp(message, chatId);
        Assertions.assertNotNull(answer);

    }
}