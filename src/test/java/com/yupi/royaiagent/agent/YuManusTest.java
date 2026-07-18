package com.yupi.royaiagent.agent;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class YuManusTest {

    @Resource
    private YuManus yuManus;

    @Test
    public void run() {
//        String userPrompt = """
//                我和我的对象准备去三峡人家旅行，请帮我推荐1个附近2公里之内的餐厅，
//                并结合1张这家餐厅图片，给出一份简单的约会计划，附上时间，
//                并以 PDF 格式输出 """;


        String userPrompt = """
                给你一个 网页 URL： https://pub-zhtb.hizh.cn/a/202307/14/AP64b104c0e4b0446cf6ac3e7d.html，
                帮我提取里面的1张景点图片，给出一份简单的关于这个景点的旅行计划，附上时间，
                并以 PDF 格式输出
                """;

//        String userPrompt = """
//                please help identify a good date location within 3 km of taiguli in Chengdu,\s
//                including a simple plan with online images, activity suggestions,and ambiance descriptions, \s
//                all compiled into a professional PDF document""";

        String answer = yuManus.run(userPrompt);
        Assertions.assertNotNull(answer);
    }
}
