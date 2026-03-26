package com.stellart.module.ai.core.agent;

import com.agentsflex.core.message.AiMessage;
import com.agentsflex.core.message.ToolMessage;
import com.agentsflex.core.model.chat.response.AiMessageResponse;
import com.agentsflex.core.prompt.MemoryPrompt;
import com.agentsflex.model.chat.qwen.QwenChatModel;
import com.stellart.module.ai.infra.vendor.aliyun.AliyunWanxTool;
import com.stellart.module.ai.infra.vendor.gemini.GoogleGeminiTool;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class StellartAgent {

    private final QwenChatModel qwenChatModel;
    private final AliyunWanxTool wanxTool;
    private final GoogleGeminiTool geminiTool;

    public StellartAgent(QwenChatModel qwenChatModel, AliyunWanxTool wanxTool, GoogleGeminiTool geminiTool) {
        this.qwenChatModel = qwenChatModel;
        this.wanxTool = wanxTool;
        this.geminiTool = geminiTool;
    }

    /**
     * 执行一次 Stellart 对话（包含工具调用循环）。
     */
    public String chat(String systemPrompt, String userMessage) {
        MemoryPrompt prompt = new MemoryPrompt();
        prompt.setSystemMessage(systemPrompt);
        prompt.addUserMessage(userMessage);
        prompt.addToolsFromObject(wanxTool);
        prompt.addToolsFromObject(geminiTool);

        AiMessageResponse response = qwenChatModel.chat(prompt);
        int guard = 0;
        while (response != null && response.hasToolCalls()) {
            if (guard++ > 6) {
                break;
            }
            AiMessage aiMessage = response.getMessage();
            if (aiMessage != null) {
                prompt.addMessage(aiMessage);
            }
            List<ToolMessage> toolMessages = response.executeToolCallsAndGetToolMessages();
            prompt.addMessages(toolMessages);
            response = qwenChatModel.chat(prompt);
        }

        return response != null && response.getMessage() != null ? response.getMessage().getTextContent() : null;
    }
}

