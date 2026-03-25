package com.stellart.module.ai.service.strategy.impl;

import com.stellart.common.exception.BusinessException;
import com.stellart.module.ai.config.AiImageProperties;
import com.stellart.module.ai.dto.GenerateImageReq;
import com.stellart.module.ai.dto.aliyun.QwenImageReq;
import com.stellart.module.ai.dto.aliyun.QwenImageReq.QwenInput;
import com.stellart.module.ai.dto.aliyun.QwenImageReq.QwenMessage;
import com.stellart.module.ai.dto.aliyun.QwenImageReq.QwenTextPart;
import com.stellart.module.ai.dto.aliyun.QwenImageRes;
import com.stellart.module.ai.service.strategy.AiImageStrategy;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

/**
 * 阿里云 Qwen-Image 文生图策略：走 DashScope {@code multimodal-generation} 接口。
 * <p>
 * 将提示词包装为单轮 user 多模态消息；与万相共用同一 {@link RestClient} Bean，减少连接与配置重复。
 */
@Component
public class QwenImageStrategyImpl implements AiImageStrategy {

    /** DashScope Qwen-Image 多模态生成路径。 */
    private static final String QWEN_IMAGE_PATH = "/services/aigc/multimodal-generation/generation";

    private final RestClient restClient;
    private final AiImageProperties properties;

    /**
     * @param restClient 名为 {@code aliyunRestClient} 的 Bean
     * @param properties 用于解析 {@code api-model} 与默认 parameters
     */
    public QwenImageStrategyImpl(
            @Qualifier("aliyunRestClient") RestClient restClient,
            AiImageProperties properties) {
        this.restClient = restClient;
        this.properties = properties;
    }

    /**
     * 业务模型名以 {@code qwen-image} 前缀标识时由本策略处理。
     */
    @Override
    public boolean supports(String model) {
        return model != null && model.startsWith("qwen-image");
    }

    /**
     * 组装 {@link QwenImageReq}（user + 文本 content），POST 后反序列化为 {@link QwenImageRes}，取首张图片 URL。
     *
     * @param req 提示词、业务 model、张数、尺寸等
     * @return 生成图片的可访问 URL
     * @throws BusinessException 响应体为空、含错误码，或未返回有效图片地址时
     */
    @Override
    public String generate(GenerateImageReq req) {
        AliyunImageReqAssembler.Context ctx = AliyunImageReqAssembler.assemble(properties, req);
        QwenImageReq body = new QwenImageReq(
                ctx.apiModel(),
                new QwenInput(List.of(new QwenMessage("user", List.of(new QwenTextPart(req.getPrompt()))))),
                ctx.parameters());
        QwenImageRes res = restClient.post()
                .uri(QWEN_IMAGE_PATH)
                .body(body)
                .retrieve()
                .body(QwenImageRes.class);
        if (res == null) {
            throw new BusinessException("阿里云生图返回为空");
        }
        AliyunDashScopeResponses.throwIfError(res);
        String url = AliyunDashScopeResponses.firstQwenImageUrl(res);
        if (url == null || url.isBlank()) {
            throw new BusinessException("阿里云生图未返回图片地址");
        }
        return url;
    }
}
