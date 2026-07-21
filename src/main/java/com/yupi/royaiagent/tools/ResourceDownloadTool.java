package com.yupi.royaiagent.tools;


import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.http.HttpUtil;
import com.yupi.royaiagent.constant.FileConstant;
import com.yupi.royaiagent.tools.model.ImageInfo;
import com.yupi.royaiagent.tools.model.ResourceContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * 资源下载工具
 */
@Component
public class ResourceDownloadTool {

//    @Tool(description = "Download a resource from a given URL")
//    public String downloadResource(@ToolParam(description = "URL of the resource to download") String url, @ToolParam(description = "Name of the file to save the downloaded resource") String fileName) {
//        String fileDir = FileConstant.FILE_SAVE_DIR + "/download";
//        String filePath = fileDir + "/" + fileName;
//        try {
//            // 创建目录
//            FileUtil.mkdir(fileDir);
//            // 使用 Hutool 的 downloadFile 方法下载资源
//            HttpUtil.downloadFile(url, new File(filePath));
//            return "Resource downloaded successfully to: " + filePath;
//        } catch (Exception e) {
//            return "Error downloading resource: " + e.getMessage();
//        }
//    }

    private final ResourceContext resourceContext;

    public ResourceDownloadTool(ResourceContext resourceContext){
        this.resourceContext = resourceContext;
    }

    @Tool(description =
            """
            Download image resources extracted from webpages,
            The downloaded images will be used later
            for PDF generation.
            """)
    public String downloadResource(@ToolParam(description = "List of image information")List<ImageInfo> imageInfos) {

        String fileDir = FileConstant.FILE_SAVE_DIR + "/download";

        FileUtil.mkdir(fileDir);

        List<String> result = new ArrayList<>();

        try{
            for(ImageInfo imageInfo:imageInfos){

                String url = imageInfo.getUrl();
                //
                // 生成文件名
                //
                String fileName = imageInfo.getTitle() +".jpg";
                String filePath = fileDir +"/" +fileName;

                HttpUtil.downloadFile(url, new File(filePath));

                //
                // 回填本地路径
                //
                imageInfo.setLocalPath(filePath);

                //
                // 保存上下文
                //
                resourceContext.addImage(imageInfo);

                result.add(filePath);
            }

            return "Images downloaded successfully:" +result;
        }catch(Exception e){
            return "Download error:" +e.getMessage();
        }
    }

}

