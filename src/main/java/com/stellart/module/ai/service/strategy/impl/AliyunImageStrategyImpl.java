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
public class AliyunImageStrategyImpl implements AiImageStrategy {

    private static final String PROVIDER_KEY = "aliyun";

    private final AiImageProperties properties;
    private RestClient restClient;

    public AliyunImageStrategyImpl(AiImageProperties properties) {
        this.properties = properties;
    }

    @PostConstruct
    void init() {
        AiImageProperties.ProviderConfig cfg = properties.getProviders().get(PROVIDER_KEY);
        if (cfg == null || cfg.getBaseUrl() == null || cfg.getBaseUrl().isBlank()
                || cfg.getApiKey() == null || cfg.getApiKey().isBlank()) {
            throw new IllegalStateException("stellart.ai.image.providers.aliyun 未配置 base-url / api-key");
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
        return model != null && model.regionMatches(true, 0, "wanx", 0, "wanx".length());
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

        int n = req.getN() != null ? req.getN() : (mc != null && mc.getDefaultN() != null ? mc.getDefaultN() : 1);
        String size = req.getSize();
        if ((size == null || size.isBlank()) && mc != null && mc.getDefaultSize() != null) {
            size = mc.getDefaultSize();
        }

        Map<String, Object> input = new LinkedHashMap<>();
        input.put("prompt", req.getPrompt());

        Map<String, Object> parameters = new LinkedHashMap<>();
        parameters.put("n", n);
        if (size != null && !size.isBlank()) {
            parameters.put("size", size);
        }
        if (mc != null) {
            if (mc.getNegativePrompt() != null && !mc.getNegativePrompt().isBlank()) {
                parameters.put("negative_prompt", mc.getNegativePrompt());
            }
            if (mc.getPromptExtend() != null) {
                parameters.put("prompt_extend", mc.getPromptExtend());
            }
            if (mc.getWatermark() != null) {
                parameters.put("watermark", mc.getWatermark());
            }
        }

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", apiModel);
        body.put("input", input);
        body.put("parameters", parameters);

        String raw = restClient.post()
                .uri("/services/aigc/text2image/image-synthesis")
                .header("X-DashScope-Async", "disable")
                .body(body)
                .retrieve()
                .body(String.class);

        if (raw == null || raw.isBlank()) {
            throw new BusinessException("阿里云生图返回为空");
        }
        JSONObject root = JSONUtil.parseObj(raw);
        JSONObject output = root.getJSONObject("output");
        var results = output != null ? output.getJSONArray("results") : null;
        if (results != null && !results.isEmpty()) {
            String url = results.getJSONObject(0).getStr("url");
            if (url != null && !url.isBlank()) {
                return url;
            }
        }
        Object codeObj = root.get("code");
        if (codeObj != null && !String.valueOf(codeObj).isBlank()) {
            String code = String.valueOf(codeObj);
            String msg = root.getStr("message", "未知错误");
            throw new BusinessException("阿里云生图失败: " + code + " — " + msg);
        }
        throw new BusinessException("阿里云生图未返回图片地址");
    }
}
