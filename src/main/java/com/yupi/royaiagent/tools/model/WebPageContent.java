package com.yupi.royaiagent.tools.model;

import lombok.Data;

import java.io.Serializable;

@Data
public class WebPageContent implements Serializable {

    /**
     * 网页标题
     */
    private String title;

    /**
     * 正文纯文本
     */
    private String content;

    /**
     * 正文HTML（给Image Tool使用）
     */
    private String articleHtml;


    public WebPageContent(String title, String content, String articleHtml) {
        this.title = title;
        this.content = content;
        this.articleHtml = articleHtml;
    }

    private static final long serialVersionUID = 1L;
}
