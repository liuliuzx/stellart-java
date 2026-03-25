package com.stellart.module.ai.dto.aliyun;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

/**
 * Qwen-Image 多模态生成响应体，对齐 {@code output.choices[].message.content[]} 结构。
 * <p>
 * 文生图成功时，通常在某个 {@link QwenContentItem} 上出现 {@code image} 字段（图片 URL）；
 * 失败时检查顶层 {@link #code()}。
 *
 * @param code    错误码（成功时常为空）
 * @param message 错误信息或说明
 * @param output  含 {@code choices}，与对话类接口一致
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record QwenImageRes(String code, String message, QwenOutput output) implements AliyunDashScopeError {

    /** 模型候选输出列表，一般取首个 choice。 */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record QwenOutput(List<QwenChoice> choices) {}

    /** 单条候选，内含助手侧 {@link QwenAssistantMessage}。 */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record QwenChoice(QwenAssistantMessage message) {}

    /** 助手消息体，{@code content} 为多模态片段数组。 */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record QwenAssistantMessage(List<QwenContentItem> content) {}

    /**
     * 多模态内容片段：可能仅含 {@code text}、仅含 {@code image}，或二者之一。
     * 解析生图结果时扫描首个非空 {@link #image()}。
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record QwenContentItem(String text, String image) {}
}
