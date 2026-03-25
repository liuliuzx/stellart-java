package com.stellart.module.ai.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

/**
 * 阿里云 DashScope HTTP 客户端的 Spring 装配。
 * <p>
 * 将 {@link AiImageProperties} 中 {@code stellart.ai.image.providers.aliyun} 的配置
 * 固化为可注入的 {@link RestClient}，供万相、千问等策略复用，避免在各策略中重复构建客户端。
 */
@Configuration
public class AliyunClientConfig {

    /** 与 {@link AiImageProperties#getProviders()} 的键一致。 */
    private static final String PROVIDER_ALIYUN = "aliyun";

    /**
     * 专用于调用 DashScope 的 {@link RestClient}。
     * <ul>
     *   <li>Base URL 取自配置并去除末尾 {@code /}</li>
     *   <li>默认请求头：{@code Authorization: Bearer &lt;api-key&gt;}、{@code Content-Type: application/json}</li>
     *   <li>连接超时 10 秒，读取超时 60 秒（生图接口可能较慢）</li>
     * </ul>
     *
     * @param properties 全局生图配置（含各厂商 baseUrl、apiKey）
     * @return 已配置鉴权与超时的客户端；若 aliyun 未配置 base-url / api-key 则启动失败
     */
    @Bean(name = "aliyunRestClient")
    RestClient aliyunRestClient(AiImageProperties properties) {
        AiImageProperties.ProviderConfig cfg = properties.getProviders().get(PROVIDER_ALIYUN);
        if (cfg == null || cfg.getBaseUrl() == null || cfg.getBaseUrl().isBlank()
                || cfg.getApiKey() == null || cfg.getApiKey().isBlank()) {
            throw new IllegalStateException("stellart.ai.image.providers.aliyun 未配置 base-url / api-key");
        }
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout((int) Duration.ofSeconds(10).toMillis());
        factory.setReadTimeout((int) Duration.ofSeconds(60).toMillis());
        return RestClient.builder()
                .baseUrl(cfg.getBaseUrl().replaceAll("/$", ""))
                .requestFactory(factory)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + cfg.getApiKey())
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }
}
