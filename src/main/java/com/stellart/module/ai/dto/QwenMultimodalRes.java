package com.stellart.module.ai.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

/**
 * 千问多模态生图/编辑同步接口响应；失败时顶层可能带 {@code code}/{@code message}。
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class QwenMultimodalRes {

    private String code;
    private String message;

    @JsonProperty("request_id")
    private String requestId;

    private Output output;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Output {
        private List<Choice> choices;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Choice {
        @JsonProperty("finish_reason")
        private String finishReason;
        private Message message;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Message {
        private String role;
        private List<QwenMultimodalReq.ContentPart> content;
    }
}
