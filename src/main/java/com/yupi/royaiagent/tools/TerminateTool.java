package com.yupi.royaiagent.tools;

import org.springframework.ai.tool.annotation.Tool;

/**
 * 终止工具
 */
public class TerminateTool {


    @Tool(description = """
            Terminate the interaction when the request is met OR if the assistant cannot proceed further with the task.
            When you have finished all the task, call this tol to end the work.
            """)
    public String doTerminate() {

        return "任务结束";

    }
}
