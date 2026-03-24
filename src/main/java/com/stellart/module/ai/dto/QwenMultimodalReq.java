package com.stellart.module.ai.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 百炼千问图像：文生图 / 图生图 / 编辑均走
 * {@code POST /services/aigc/multimodal-generation/generation}，请求体结构一致，
 * 仅 {@code messages[0].content} 中纯文本或 图片+文本 组合不同。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class QwenMultimodalReq {

    private String model;
    private Input input;
    private Parameters parameters;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Input {
        private List<Message> messages;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Message {
        private String role;
        private List<ContentPart> content;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class ContentPart {
        private String text;
        private String image;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Parameters {
        @JsonProperty("negative_prompt")
        private String negativePrompt;

        @JsonProperty("prompt_extend")
        private Boolean promptExtend;

        private Boolean watermark;
        private String size;
        private Integer n;

        private Integer seed;
    }
}
