package com.stellart.module.ai.dto.aliyun;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * DashScope 文生图类接口共用的 {@code parameters} JSON 对象。
 * <p>
 * 万相 text2image 与 Qwen-Image multimodal 均支持在请求体中附带该块（具体字段以官方文档为准）。
 * 序列化时 {@code null} 字段会被忽略（{@link JsonInclude.Include#NON_NULL}），便于只传实际需要的参数。
 *
 * @param n               生成张数
 * @param size            尺寸，如 {@code 1024*1024}
 * @param negativePrompt  负向提示词（JSON 键 {@code negative_prompt}）
 * @param promptExtend    是否开启提示词智能改写（JSON 键 {@code prompt_extend}）
 * @param watermark       是否带水印（JSON 键 {@code watermark}）
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record AliyunImageParameters(
        Integer n,
        String size,
        @JsonProperty("negative_prompt") String negativePrompt,
        @JsonProperty("prompt_extend") Boolean promptExtend,
        @JsonProperty("watermark") Boolean watermark
) {}
