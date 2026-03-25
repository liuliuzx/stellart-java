package com.stellart.module.ai.dto.aliyun;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * Qwen-Image 多模态生成请求体，对应
 * {@code POST /services/aigc/multimodal-generation/generation}。
 * <p>
 * 文生图场景下将用户提示词封装为单条 user 消息，{@code content} 为含 {@code text} 部件的列表，
 * 与 DashScope 对话式多模态入参格式一致。
 *
 * @param model      DashScope 侧 Qwen-Image 模型名
 * @param input      含 {@code messages} 数组
 * @param parameters 与万相共用的生成参数块（张数、尺寸等）
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record QwenImageReq(String model, QwenInput input, AliyunImageParameters parameters) {

    /** 多模态输入根节点，文生图时仅含一问一答结构中的 user 消息。 */
    public record QwenInput(List<QwenMessage> messages) {}

    /** 单条对话消息，{@code role} 为 {@code user}/{@code assistant} 等。 */
    public record QwenMessage(String role, List<QwenTextPart> content) {}

    /** 文本模态片段；纯文生图请求中仅使用 {@code text}。 */
    public record QwenTextPart(String text) {}
}
