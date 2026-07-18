package com.yupi.royaiagent.tools.model;

import lombok.Data;

import java.io.Serializable;

/**
 * 网页内容对象
 */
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

//    /**
//     * 正文HTML（给Image Tool使用）
//     */
//    private String articleHtml;

    /**
     * 用来提取 正文HTML 的 key
     */
    private String resourceId;


    public WebPageContent(String title, String content, String resourceId) {
        this.title = title;
        this.content = content;
        this.resourceId = resourceId;
    }

    private static final long serialVersionUID = 1L;
}
