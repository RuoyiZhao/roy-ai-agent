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
        String userPrompt = """
                我的另一半住在北京三里屯附近，请帮我找到1个附近3公里之内的景点，
                并结合1张景点图片，给出一份简单的约会计划，
                并以 PDF 格式输出 """;

//        String userPrompt = """
//                please help identify a good date location within 3 km of taiguli in Chengdu,\s
//                including a simple plan with online images, activity suggestions,and ambiance descriptions, \s
//                all compiled into a professional PDF document""";

        String answer = yuManus.run(userPrompt);
        Assertions.assertNotNull(answer);
    }
}
