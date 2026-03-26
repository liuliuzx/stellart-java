package com.stellart.module.ai.infra.vendor.aliyun;

import com.agentsflex.core.model.chat.tool.annotation.ToolDef;
import com.agentsflex.core.model.chat.tool.annotation.ToolParam;
import com.stellart.module.ai.core.hook.AiExecutionHook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AliyunWanxTool {

    private static final Logger log = LoggerFactory.getLogger(AliyunWanxTool.class);

    private final List<AiExecutionHook> executionHooks;

    public AliyunWanxTool(List<AiExecutionHook> executionHooks) {
        this.executionHooks = executionHooks;
    }

    @ToolDef(
            name = "draw_with_aliyun",
            description = "生成中国风、普通插画。必须准确传入 prompt, modelId 和 size 参数。")
    public String drawWithWanx(
            @ToolParam(name = "prompt", description = "绘图提示词", required = true) String prompt,
            @ToolParam(name = "modelId", description = "模型ID", required = true) String modelId,
            @ToolParam(name = "size", description = "像素尺寸，如 1024*1024", required = true) String size) {
        try {
            // TODO: 在此处完成阿里云万相 HTTP 发包请求，并解析得到图片 URL
            String url = callWanxAndGetImageUrl(prompt, modelId, size);
            if (url == null || url.isBlank()) {
                throw new IllegalStateException("阿里云万相尚未接入，未获取到图片 URL");
            }

            for (AiExecutionHook hook : executionHooks) {
                hook.onSuccess(modelId);
            }
            return url;
        } catch (Exception e) {
            log.warn("Aliyun Wanx 调用失败，prompt={}, modelId={}, size={}", prompt, modelId, size, e);
            for (AiExecutionHook hook : executionHooks) {
                hook.onFailure(modelId, e.getMessage());
            }
            return "EXECUTION_FAILED: 阿里云万相 API 调用失败，请立刻切换备用模型工具。";
        }
    }

    private String callWanxAndGetImageUrl(String prompt, String modelId, String size) {
        return null;
    }
}

