package com.yupi.royaiagent.advisor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClientMessageAggregator;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.*;
import org.springframework.ai.chat.model.MessageAggregator;
import reactor.core.publisher.Flux;

/**
 * 自定义 日志 Advisor
 * 打印 info 级别的日志，只输出单词只字用户提示词和 AI 回复的文本
 */
@Slf4j
public class MyLoggerAdvisor  implements CallAdvisor, StreamAdvisor {

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    @Override
    public int getOrder() {
        return 0;
    }

    private ChatClientRequest before(ChatClientRequest request){
        log.info("AI request: {}", request.prompt());
        return request;
    }

    private void observeAfter(ChatClientResponse chatClientResponse){
        log.info("AI response: {}", chatClientResponse.chatResponse().getResult().getOutput().getText());
    }

    @Override
    public ChatClientResponse adviseCall(ChatClientRequest chatClientRequest, CallAdvisorChain chain) {

        chatClientRequest = before(chatClientRequest);

        ChatClientResponse chatClientResponse = chain.nextCall(chatClientRequest);

        observeAfter(chatClientResponse);

        return chatClientResponse;
    }

    @Override
    public Flux<ChatClientResponse> adviseStream(ChatClientRequest chatClientRequest, StreamAdvisorChain chain) {

        chatClientRequest = before(chatClientRequest);

        Flux<ChatClientResponse> chatClientResponseFlux = chain.nextStream(chatClientRequest);

        return (new ChatClientMessageAggregator().aggregateChatClientResponse(chatClientResponseFlux, this::observeAfter));

    }

}
