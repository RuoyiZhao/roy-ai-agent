package com.yupi.royaiagent.rag;


import lombok.extern.slf4j.Slf4j;
import org.springdoc.core.converters.FileSupportConverter;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.markdown.MarkdownDocumentReader;
import org.springframework.ai.reader.markdown.config.MarkdownDocumentReaderConfig;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;


/**
 * 恋爱大师应用 markdown 文档读取加载器
 */
@Component
@Slf4j
public class LoveAppDocumentLoader {


    private final ResourcePatternResolver resourcePatternResolver;
    private final FileSupportConverter fileSupportConverter;

    public LoveAppDocumentLoader(ResourcePatternResolver resourcePatternResolver, FileSupportConverter fileSupportConverter) {
        this.resourcePatternResolver = resourcePatternResolver;
        this.fileSupportConverter = fileSupportConverter;
    }

    /**
     * 加载多篇 markdown 文档
     * @return
     */
    public List<Document> loadMarkdowns() {
        List<Document> allDocuments = new ArrayList<>();

        //加载多篇 markdown 文档
        try {
            Resource[] resources = resourcePatternResolver.getResources("classpath:document/*.md");
            for(Resource resource : resources) {
                String filename = resource.getFilename();
                String status = filename.substring(filename.length() - 6, filename.length() - 4);
                MarkdownDocumentReaderConfig config = MarkdownDocumentReaderConfig.builder()
                        .withHorizontalRuleCreateDocument(true)
                        .withIncludeCodeBlock(false)
                        .withIncludeBlockquote(false)
                        .withAdditionalMetadata("filename", filename)
                        .withAdditionalMetadata("status", status)
                        .build();
                MarkdownDocumentReader markdownDocumentReader = new MarkdownDocumentReader(resource, config);
                List<Document> documents = markdownDocumentReader.get();
                allDocuments.addAll(documents);
            }
        } catch (IOException e) {
            log.error("Markdown 文档加载失败" , e);
        }
        return allDocuments;
    }
}
