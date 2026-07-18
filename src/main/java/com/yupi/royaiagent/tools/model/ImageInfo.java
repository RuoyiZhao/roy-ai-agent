package com.yupi.royaiagent.tools.model;

import lombok.Data;

import java.io.Serializable;


/**
 * 图片信息对象
 * 给每一个图片地址 url 补充关于图片的详细信息，提供给 LLM
 */
@Data
public class ImageInfo implements Serializable {

    private static final long serialVersionUID = 994542471761228180L;

    /**
     * 图片URL
     */
    private String url;

    /**
     * 图片alt
     */
    private String alt;

    /**
     * 图片title
     */
    private String title;

    /**
     * 图片附近正文
     */
    private String nearbyText;

    /**
     * 下载后的本地路径
     */
    private String localPath;

}
