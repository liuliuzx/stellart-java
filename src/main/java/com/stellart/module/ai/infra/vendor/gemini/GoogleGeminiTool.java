package com.stellart.module.ai.infra.vendor.gemini;

import com.agentsflex.core.model.chat.tool.annotation.ToolDef;
import com.agentsflex.core.model.chat.tool.annotation.ToolParam;
import com.stellart.module.ai.core.hook.AiExecutionHook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class GoogleGeminiTool {

    private static final Logger log = LoggerFactory.getLogger(GoogleGeminiTool.class);

    private final List<AiExecutionHook> executionHooks;

    public GoogleGeminiTool(List<AiExecutionHook> executionHooks) {
        this.executionHooks = executionHooks;
    }

    @ToolDef(
            name = "draw_with_gemini",
            description = "生成照片级写实。必须准确传入 prompt, modelId 和 aspect_ratio(如'1:1')。")
    public String drawWithGemini(
            @ToolParam(name = "prompt", description = "绘图提示词", required = true) String prompt,
            @ToolParam(name = "modelId", description = "模型ID", required = true) String modelId,
            @ToolParam(name = "aspect_ratio", description = "宽高比，如 1:1", required = true) String aspectRatio) {
        try {
            // TODO: 在此处完成 Gemini HTTP 发包请求，并解析得到图片 URL
            String url = callGeminiAndGetImageUrl(prompt, modelId, aspectRatio);
            if (url == null || url.isBlank()) {
                throw new IllegalStateException("Gemini 尚未接入，未获取到图片 URL");
            }

            for (AiExecutionHook hook : executionHooks) {
                hook.onSuccess(modelId);
            }
            return url;
        } catch (Exception e) {
            log.warn("Gemini 调用失败，prompt={}, modelId={}, aspect_ratio={}", prompt, modelId, aspectRatio, e);
            for (AiExecutionHook hook : executionHooks) {
                hook.onFailure(modelId, e.getMessage());
            }
            return "EXECUTION_FAILED: Gemini API 调用失败，请立刻切换备用模型工具。";
        }
    }

    private String callGeminiAndGetImageUrl(String prompt, String modelId, String aspectRatio) {
        return null;
    }
}

