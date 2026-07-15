package com.yupi.royaiagent.tools;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FIleOperationToolTest {

    @Test
    void readFile() {
        FIleOperationTool fIleOperationTool = new FIleOperationTool();
        String fileName = "AI编程.txt";
        String result = fIleOperationTool.readFile(fileName);
        Assertions.assertNotNull(result);
    }

    @Test
    void writeFile() {
        FIleOperationTool fIleOperationTool = new FIleOperationTool();
        String fileName = "AI编程.txt";
        String content = "学习工具调用";
        String result = fIleOperationTool.writeFile(fileName, content);
        Assertions.assertNotNull(result);

    }
}