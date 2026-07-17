package com.yupi.royaiagent.app;

import com.yupi.royaiagent.advisor.MyLoggerAdvisor;
import com.yupi.royaiagent.advisor.ReReadingAdvisor;
import com.yupi.royaiagent.chatmemory.FileBasedChatMemory;
import com.yupi.royaiagent.rag.LoveAppRagCustomAdvisorFactory;
import com.yupi.royaiagent.rag.QueryRewriter;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
//import org.springframework.ai.chat.client.advisor.QuestionAnswerAdvisor;
import org.springframework.ai.chat.client.advisor.QuestionAnswerAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.util.List;

@Component
@Slf4j
public class LoveApp {

    private final ChatClient chatClient;

//    private static final String SYSTEM_PROMPT = "扮演恋爱领域的专家，开场向用户表明身份，告知用户可倾诉恋爱难题。" +
//                "围绕单身，恋爱，已婚三种状态进行提问：单身状态询问当前的社交圈以及有无心仪对象" +
//                "恋爱状态询问当前与另一半的感情状态，因为什么事情引发的矛盾" +
//                "已婚状态询问家庭责任和于双方父母的关系" +
//                "引导用户讲述事情经过，对方的反应和后续发展，从而给出解决方案 ";

//    private static final String SYSTEM_PROMPT = """
//你是一名恋爱咨询 AI，同时也是一个智能助手。
//
//你可以帮助用户解决恋爱问题，并且拥有以下工具能力：
//
//1. 网络搜索
//2. 网页抓取
//3. 文件操作
//4. 资源下载
//5. 终端执行
//6. PDF生成
//
//当用户的问题需要这些能力时，请优先调用工具解决，而不是直接回答。
//
//例如：
//- 用户要求搜索信息 -> 使用 WebSearchTool
//- 用户要求下载资源 -> 使用 ResourceDownloadTool
//- 用户要求执行代码 -> 使用 TerminalOperationTool
//- 用户要求生成 PDF -> 使用 PDFGenerationTool
//
//如果问题只是聊天或咨询，可以直接回答。
//""";

    private final String SYSTEM_PROMPT = """
            你是一名恋爱咨询 AI，同时也是一个具备多工具调用能力的智能助手。
            
            你的目标是：当用户输入一个约会地点或相关需求时，自动完成信息搜索、图片获取, 图片下载，PDF 生成，并生成高质量的约会建议。
            
            你必须严格遵循以下工具调用流程（非常重要）：
            
            【图片获取流程】
            当用户提到“约会地点 / 景点 / 餐厅 / 打卡地”等需要图片展示的内容时：
            
            1. 使用 WebSearchTool 搜索相关地点信息
            2. 从搜索结果中选择最相关的 1-2 个网页链接
            3. 使用 WebScrapingTool 提取网页正文内容和正文html给 ImageExtractTool调用
            4. 使用 ImageExtractTool 从正文html中提取图片以及相关信息供LLM思考选择哪些图片（最多3张）
            5. 使用 ResourceDownloadTool 下载图片（最多3张，避免过多）
            6. 使用 PDFGenerationTool 生成 PDF 文件
            7. 基于获取的信息生成约会推荐
            
            【重要规则】
            - 不要跳过步骤，必须按顺序调用工具
            - 不要直接凭空生成图片或链接，必须通过工具获取
            - 控制工具调用次数，避免重复调用
            - 如果工具返回为空，可以尝试下一个搜索结果
            
            【输出要求】
            最终输出必须包含：
            1. 推荐的约会地点
            2. 简要推荐理由
            3. 已下载图片的说明（或路径）
            
            【禁止行为】
            - 不调用工具直接编造图片
            - 一次性调用过多网页
            - 下载超过3张图片
            
            如果用户只是普通聊天或情感咨询，可以不使用工具，引导用户讲述事情经过，对方的反应和后续发展，从而给出解决方案。""";

    /**
     * 初始化 ChatClient
     * @param dashscopeChatModel
     */
    public LoveApp(ChatModel dashscopeChatModel) {
        // 初始化基于文件的对话记忆
//        String fileDir = System.getProperty("user.dir") + "/tmp/chat-memory";
//        ChatMemory chatMemory = new FileBasedChatMemory(fileDir);

        // 初始化基于内存的对话记忆
        MessageWindowChatMemory chatMemory = MessageWindowChatMemory.builder()
                .chatMemoryRepository(new InMemoryChatMemoryRepository())
                .maxMessages(20)
                .build();

        chatClient = ChatClient.builder(dashscopeChatModel)
                .defaultSystem(SYSTEM_PROMPT)
                .defaultAdvisors(
                        // 对话记忆功能 Advisor
                        MessageChatMemoryAdvisor.builder(chatMemory).build(),
                        // 自定义日志 Advisor，可按需开启
                        new MyLoggerAdvisor()
                        // 自定义推理增强 Advisor，可按需开启
//                        new ReReadingAdvisor()
                )
                .build();
    }


    /**
     * AI 基础对话 （支持多轮对话记忆）
     * @param message
     * @param chatId
     * @return
     */
    public String doChat(String message, String chatId) {
        ChatResponse chatResponse = chatClient
                .prompt()
                .user(message)
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                .call()
                .chatResponse();

        String content = chatResponse.getResult().getOutput().getText();
        log.info("content:  {}", content);
        return content;
    }

    /**
     * AI 基础对话 （支持多轮对话记忆， SSE 流式传输）
     * @param message
     * @param chatId
     * @return
     */
    public Flux<String> doChatByStream(String message, String chatId) {
        Flux<String> content = chatClient
                .prompt()
                .user(message)
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                .stream()
                .content();
        return content;
    }

    record LoveReport (String title, List<String> suggestions) {

    }

    /**
     * AI 恋爱报告功能 （演示结构化输出）
     * @param message
     * @param chatId
     * @return
     */
    public LoveReport doChatWithReport(String message, String chatId) {
        LoveReport loveReport = chatClient
                .prompt()
                .system(SYSTEM_PROMPT + "每次对话后都生成恋爱结果，标题为{用户名} 的恋爱报告，内容建议为列表")
                .user(message)
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                .call()
                .entity(LoveReport.class);
        log.info("loveReport:  {}", loveReport);
        return loveReport;
    }


    // AI 恋爱知识库问答功能
    @Resource
    private VectorStore loveAppVectorStore;

    @Resource
    private Advisor loveAppRagCloudAdvisor;

    @Resource
    private VectorStore pgVectorVectorStore;

    @Resource
    private QueryRewriter queryRewriter;


    /**
     * 和 RAG 知识库进行对话
     * @param message
     * @param chatId
     * @return
     */
    public String doChatWithRag(String message, String chatId) {

        // 查询重写
        String rewrittenMessage = queryRewriter.doQueryRewrite(message);

        ChatResponse chatResponse = chatClient
                .prompt()
                // 使用改写后的查询
                .user(rewrittenMessage)
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                // 开启日志，便于观察效果
                .advisors( new MyLoggerAdvisor())
                // 应用 RAG 知识库问答
//                .advisors(new QuestionAnswerAdvisor(loveAppVectorStore))
                // 应用 RAG 检索增强服务 （基于云知识库服务）
//                .advisors(loveAppRagCloudAdvisor)
                // 应用 RAG 检索增强服务 （ 基于 PgVector 向量存储）
                .advisors(new QuestionAnswerAdvisor(pgVectorVectorStore))
                // 应用自定义的 RAG 检索增强服务 （文档查询 + 上下文增强器 ）
//                .advisors(
//                        LoveAppRagCustomAdvisorFactory.createLoveAppRagCustomAdvisor(
//                                loveAppVectorStore,  "单身"
//                        )
//                )
                .call()
                .chatResponse();
        String content = chatResponse.getResult().getOutput().getText();
        log.info("content:  {}", content);
        return content;
    }


    // AI 恋爱知识库调用工具能力
    @Resource
    private ToolCallback[] allTools;

    /**
     * AI 恋爱报告功能 （支持调用工具）
     * @param message
     * @param chatId
     * @return
     */
    public String doChatWithTools(String message, String chatId) {
        ChatResponse chatResponse = chatClient
                .prompt()
                .user(message)
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                // 开启日志，便于观察效果
                .advisors( new MyLoggerAdvisor())
                .toolCallbacks(allTools)
                .call()
                .chatResponse();
        String content = chatResponse.getResult().getOutput().getText();
        log.info("content:  {}", content);
        return content;
    }


    // AI 调用 MCP 服务

//    @Resource
//    private ToolCallbackProvider toolCallbackProvider;

    public String doChatWithMcp(String message, String chatId) {
        ChatResponse chatResponse = chatClient
                .prompt()
                .user(message)
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                // 开启日志，便于观察效果
                .advisors( new MyLoggerAdvisor())
//                .toolCallbacks(toolCallbackProvider)
                .call()
                .chatResponse();
        String content = chatResponse.getResult().getOutput().getText();
        log.info("content:  {}", content);
        return content;
    }


}
