package com.stellart.module.ai.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.LinkedHashMap;
import java.util.Map;

@Data
@Configuration
@ConfigurationProperties(prefix = "stellart.ai.image")
public class AiImageProperties {

    /**
     * 各厂商连接信息，键与实现中 {@code getProviders().get("aliyun")} 等一致。
     */
    private Map<String, ProviderConfig> providers = new LinkedHashMap<>();

    @Data
    public static class ProviderConfig {
        /** 厂商 API 根路径，如 https://dashscope.aliyuncs.com/api/v1 */
        private String baseUrl;
        private String apiKey;
        /**
         * 该厂商下各模型的静态配置；键一般与前端传入的 {@code model} 一致，
         * 用于默认尺寸、实际 API 模型名等。
         */
        private Map<String, ProviderModelConfig> models = new LinkedHashMap<>();
    }

    /**
     * 单个厂商内某一模型的配置（不同厂商可只使用其中部分字段）。
     */
    @Data
    public static class ProviderModelConfig {
        /**
         * 调用厂商 HTTP API 时使用的模型名；不填则沿用请求中的 {@code model}。
         */
        private String apiModel;
        private String defaultSize;
        private Integer defaultN;
        /** 阿里云万相：负向提示 */
        private String negativePrompt;
        /** 阿里云万相：提示词智能改写 */
        private Boolean promptExtend;
        /** 阿里云万相：水印 */
        private Boolean watermark;
    }
}
