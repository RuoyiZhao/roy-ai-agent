package com.yupi.royaiagent.tools;

import cn.hutool.core.io.FileUtil;
import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Image;
import com.itextpdf.layout.element.Paragraph;
import com.yupi.royaiagent.constant.FileConstant;
import com.yupi.royaiagent.tools.model.ImageInfo;
import com.yupi.royaiagent.tools.model.ResourceContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;

@Component
public class PDFGenerationTool {

    private final ResourceContext resourceContext;

    public PDFGenerationTool(ResourceContext resourceContext) {
        this.resourceContext = resourceContext;
    }


    @Tool(description = """
            Generate a PDF document.
            
            The PDF can include:
            - text content
            - downloaded images
            - travel plans
            - reports
            
            Images should come from previously downloaded resources.
            Do not put image URLs into the PDF.
            """)
    public String generatePDF(
            @ToolParam(description = "Name of the file to save the generated PDF") String fileName,
            @ToolParam(description = "Complete PDF content. Include title, description, schedule and detailed information.") String content) {
        String fileDir = FileConstant.FILE_SAVE_DIR + "/pdf";
        String filePath = fileDir + "/" + fileName;
        try {
            // 创建目录
            FileUtil.mkdir(fileDir);
            // 创建 PdfWriter 和 PdfDocument 对象
            try (PdfWriter writer = new PdfWriter(filePath);
                 PdfDocument pdf = new PdfDocument(writer);
                 Document document = new Document(pdf)) {
                // 自定义字体（需要人工下载字体文件到特定目录）
//                String fontPath = Paths.get("src/main/resources/static/fonts/simsun.ttf")
//                        .toAbsolutePath().toString();
//                PdfFont font = PdfFontFactory.createFont(fontPath,
//                        PdfFontFactory.EmbeddingStrategy.PREFER_EMBEDDED);
                // 使用内置中文字体
                PdfFont font = PdfFontFactory.createFont("STSongStd-Light", "UniGB-UCS2-H");
                document.setFont(font);
                // 创建段落
                Paragraph paragraph = new Paragraph(content);
                // 添加段落并关闭文档
                document.add(paragraph);

                //添加图片
                List<ImageInfo> images = resourceContext.getImages();

                for(ImageInfo imageInfo : images){
                    Image image = new Image(ImageDataFactory.create(imageInfo.getLocalPath()));

                    document.add(new Paragraph(imageInfo.getTitle()));

                    document.add(image);
                }
            }
            return "PDF generated successfully to: " + filePath;
        } catch (IOException e) {
            return "Error generating PDF: " + e.getMessage();
        }
    }
}

