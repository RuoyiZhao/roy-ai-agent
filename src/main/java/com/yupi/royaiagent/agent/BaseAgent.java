package com.yupi.royaiagent.agent;


import cn.hutool.core.util.StrUtil;
import com.yupi.royaiagent.agent.model.AgentState;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * 抽象基础代理类，用于管理状态和执行流程
 *
 * 提供状态转换，内存管理和基于步骤的执行循环的基础功能
 * 子类必须实现 step 方法
 */
@Data
@Slf4j
public abstract class BaseAgent {

    // 核心属性
    private String name;

    // 提示词
    private String systemPrompt;
    private String nextStepPrompt;

    // 代理状态
    private AgentState state = AgentState.IDLE;

    // 执行步骤控制
    private int currentStep = 0;
    private int maxSteps = 10;


    // LLM 大模型 (需要自主维护会话记忆上下文）
    private ChatClient chatClient;

    // Memory 记忆
    private List<Message> messageList = new ArrayList<>();


    /**
     *
     * @param userPrompt 用户提示词
     * @return
     */
    public String run(String userPrompt) {
        // 基础校验
        if(this.state != AgentState.IDLE) {
            throw new RuntimeException("Agent is already running, current state: " + this.state );
        }
        if(StrUtil.isBlank(userPrompt)) {
            throw new RuntimeException("user prompt is empty");
        }

        // 执行，更改状态
        this.state = AgentState.RUNNING;
        // 记录消息上下文
        messageList.add(new UserMessage(userPrompt));
        // 保存结果列表
        List<String> results = new ArrayList<>();

        try {
            // 执行循环
            for(int i = 0; i < maxSteps && state != AgentState.FINISHED; i++) {
                int stepNumber = currentStep + 1;
                currentStep = stepNumber;
                log.info("Step #" + stepNumber + ": " + userPrompt);
                // 单独执行
                String stepResult = step();
                String result = "Step: " + stepNumber + ": " + stepResult;
                results.add(result);
            }
            // 检查是否超出步骤限制
            if( currentStep == maxSteps ) {
                state = AgentState.FINISHED;
                results.add("Terminated: Reached max steps ( " + maxSteps + " )" );
            }
            return String.join("\n", results);
        } catch (Exception e) {
            state = AgentState.ERROR;
            log.error("Error running agent " + userPrompt + ": " + e.getMessage(), e);
            return  "Error running agent " + userPrompt + ": " + e.getMessage();
        } finally {
            // 清理资源
            this.cleanUp();
        }
    }


    /**
     * 运行代理 （流式输出）
     * @param userPrompt
     * @return
     */
    public SseEmitter runStream(String userPrompt) {

        // 创建一个超时时间较长的 SseEmitter
        SseEmitter ssemitter = new SseEmitter(180000L); // 3分钟超时

        // 使用线程异步处理，避免堵塞主线程

        CompletableFuture.runAsync(() -> {

            try {
                // 基础校验
                if(this.state != AgentState.IDLE) {
                    ssemitter.send("错误无法从当前状态运行代理" + this.state);
                    ssemitter.complete();
                    return;
                    //throw new RuntimeException("Agent is already running, current state: " + this.state );
                }
                if(StrUtil.isBlank(userPrompt)) {
                    ssemitter.send("无法使用空提示词运行代理");
                    ssemitter.complete();
                    throw new RuntimeException("user prompt is empty");
                }

            } catch (Exception e) {

                ssemitter.completeWithError(e);


            }


            // 执行，更改状态
            this.state = AgentState.RUNNING;
            // 记录消息上下文
            messageList.add(new UserMessage(userPrompt));
            // 保存结果列表
            List<String> results = new ArrayList<>();

            try {
                // 执行循环
                for(int i = 0; i < maxSteps && state != AgentState.FINISHED; i++) {
                    int stepNumber = currentStep + 1;
                    currentStep = stepNumber;
                    log.info("Step #" + stepNumber + ": " + userPrompt);
                    // 单独执行
                    String stepResult = step();
                    String result = "Step: " + stepNumber + ": " + stepResult;
                    results.add(result);

                    //输出当前每一步的结果到 SSE
                    ssemitter.send(result);
                }
                // 检查是否超出步骤限制
                if( currentStep == maxSteps ) {
                    state = AgentState.FINISHED;
                    results.add("Terminated: Reached max steps ( " + maxSteps + " )" );
                    ssemitter.send("执行结束。达到最大步骤");
                }
                // 正常完成
                ssemitter.complete();
                //return String.join("\n", results);
            } catch (Exception e) {
                state = AgentState.ERROR;
                log.error("Error running agent " + userPrompt + ": " + e.getMessage(), e);
                try {
                    ssemitter.send("执行错误" + e.getMessage());
                    ssemitter.complete();
                } catch (IOException ex) {
                    ssemitter.completeWithError(ex);
                }
                ssemitter.complete();
                //return  "Error running agent " + userPrompt + ": " + e.getMessage();
            } finally {
                // 清理资源
                this.cleanUp();
            }

        });

        // 设置超时回调
        ssemitter.onTimeout(() -> {
            this.state = AgentState.ERROR;
            this.cleanUp();
            log.warn("SSE connection timeout");
        });

        // 设置完成回调
        ssemitter.onCompletion(() -> {
            if(this.state == AgentState.RUNNING) {
                this.state = AgentState.FINISHED;
            }
            this.cleanUp();
            log.info("SSE connection completed");
        });

        return ssemitter;



    }

    /**
     * 定义单个步骤
     * @return
     */
    public abstract String step();


    /**
     * 清理资源
     */
    protected void cleanUp() {

    }










}
