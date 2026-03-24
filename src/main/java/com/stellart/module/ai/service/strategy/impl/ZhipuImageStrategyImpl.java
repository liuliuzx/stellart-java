package com.stellart.module.ai.service.strategy.impl;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.stellart.common.exception.BusinessException;
import com.stellart.module.ai.config.AiImageProperties;
import com.stellart.module.ai.dto.GenerateImageReq;
import com.stellart.module.ai.service.strategy.AiImageStrategy;
import jakarta.annotation.PostConstruct;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class ZhipuImageStrategyImpl implements AiImageStrategy {

    private static final String PROVIDER_KEY = "zhipu";

    private final AiImageProperties properties;
    private RestClient restClient;

    public ZhipuImageStrategyImpl(AiImageProperties properties) {
        this.properties = properties;
    }

    @PostConstruct
    void init() {
        AiImageProperties.ProviderConfig cfg = properties.getProviders().get(PROVIDER_KEY);
        if (cfg == null || cfg.getBaseUrl() == null || cfg.getBaseUrl().isBlank()
                || cfg.getApiKey() == null || cfg.getApiKey().isBlank()) {
            throw new IllegalStateException("stellart.ai.image.providers.zhipu 未配置 base-url / api-key");
        }
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout((int) Duration.ofSeconds(10).toMillis());
        factory.setReadTimeout((int) Duration.ofSeconds(60).toMillis());
        this.restClient = RestClient.builder()
                .baseUrl(cfg.getBaseUrl().replaceAll("/$", ""))
                .requestFactory(factory)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + cfg.getApiKey())
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    @Override
    public boolean supports(String model) {
        return model != null && model.regionMatches(true, 0, "cogview", 0, "cogview".length());
    }

    @Override
    public String generate(GenerateImageReq req) {
        AiImageProperties.ProviderConfig cfg = properties.getProviders().get(PROVIDER_KEY);
        AiImageProperties.ProviderModelConfig mc =
                cfg.getModels() != null ? cfg.getModels().get(req.getModel()) : null;

        String apiModel = req.getModel();
        if (mc != null && mc.getApiModel() != null && !mc.getApiModel().isBlank()) {
            apiModel = mc.getApiModel();
        }

        String size = req.getSize();
        if ((size == null || size.isBlank()) && mc != null && mc.getDefaultSize() != null) {
            size = mc.getDefaultSize();
        }
        Integer n = req.getN() != null ? req.getN() : (mc != null ? mc.getDefaultN() : null);

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", apiModel);
        body.put("prompt", req.getPrompt());
        if (size != null && !size.isBlank()) {
            body.put("size", size);
        }
        if (n != null) {
            body.put("n", n);
        }

        String raw = restClient.post()
                .uri("/images/generations")
                .body(body)
                .retrieve()
                .body(String.class);

        if (raw == null || raw.isBlank()) {
            throw new BusinessException("智谱生图返回为空");
        }
        JSONObject root = JSONUtil.parseObj(raw);
        JSONObject err = root.getJSONObject("error");
        if (err != null && !err.isEmpty()) {
            String msg = err.getStr("message", err.toString());
            throw new BusinessException("智谱生图失败: " + msg);
        }
        var data = root.getJSONArray("data");
        if (data == null || data.isEmpty()) {
            throw new BusinessException("智谱生图未返回图片地址");
        }
        String url = data.getJSONObject(0).getStr("url");
        if (url == null || url.isBlank()) {
            throw new BusinessException("智谱生图未返回图片地址");
        }
        return url;
    }
}
