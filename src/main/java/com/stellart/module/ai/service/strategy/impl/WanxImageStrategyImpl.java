package com.stellart.module.ai.service.strategy.impl;

import com.stellart.common.exception.BusinessException;
import com.stellart.module.ai.config.AiImageProperties;
import com.stellart.module.ai.dto.GenerateImageReq;
import com.stellart.module.ai.dto.aliyun.WanxImageReq;
import com.stellart.module.ai.dto.aliyun.WanxImageReq.WanxInput;
import com.stellart.module.ai.dto.aliyun.WanxImageRes;
import com.stellart.module.ai.service.strategy.AiImageStrategy;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * 阿里云通义万相（Wanx）文生图策略：走 DashScope text2image 同步接口。
 * <p>
 * 与 {@link QwenImageStrategyImpl} 共用 {@link com.stellart.module.ai.config.AliyunClientConfig#aliyunRestClient(AiImageProperties)}
 * 注入的 {@link RestClient}，仅路径、请求体结构与响应解析不同。
 */
@Component
public class WanxImageStrategyImpl implements AiImageStrategy {

    /** DashScope 万相同步文生图路径（相对 {@link AiImageProperties.ProviderConfig#getBaseUrl()}）。 */
    private static final String WANX_IMAGE_PATH = "/services/aigc/text2image/image-synthesis";

    private final RestClient restClient;
    private final AiImageProperties properties;

    /**
     * @param restClient 名为 {@code aliyunRestClient} 的 Bean，已含 Bearer 与超时
     * @param properties 用于 {@link AliyunImageReqAssembler#assemble(AiImageProperties, GenerateImageReq)} 解析模型映射
     */
    public WanxImageStrategyImpl(
            @Qualifier("aliyunRestClient") RestClient restClient,
            AiImageProperties properties) {
        this.restClient = restClient;
        this.properties = properties;
    }

    /**
     * 业务模型名以 {@code wanx} 前缀标识时由本策略处理（区分大小写，与配置中的 key 保持一致）。
     */
    @Override
    public boolean supports(String model) {
        return model != null && model.startsWith("wanx");
    }

    /**
     * 组装 {@link WanxImageReq}，同步调用万相接口并返回首张图片 URL。
     * <p>
     * 必须设置 {@code X-DashScope-Async: disable} 以使用同步模式；响应由 Jackson 反序列化为 {@link WanxImageRes}。
     *
     * @param req 提示词、业务 model、张数、尺寸等
     * @return 生成图片的可访问 URL
     * @throws BusinessException 响应体为空、含错误码，或未返回有效图片地址时
     */
    @Override
    public String generate(GenerateImageReq req) {
        AliyunImageReqAssembler.Context ctx = AliyunImageReqAssembler.assemble(properties, req);
        WanxImageReq body = new WanxImageReq(ctx.apiModel(), new WanxInput(req.getPrompt()), ctx.parameters());
        WanxImageRes res = restClient.post()
                .uri(WANX_IMAGE_PATH)
                .header("X-DashScope-Async", "disable")
                .body(body)
                .retrieve()
                .body(WanxImageRes.class);
        if (res == null) {
            throw new BusinessException("阿里云生图返回为空");
        }
        AliyunDashScopeResponses.throwIfError(res);
        String url = AliyunDashScopeResponses.firstWanxImageUrl(res);
        if (url == null || url.isBlank()) {
            throw new BusinessException("阿里云生图未返回图片地址");
        }
        return url;
    }
}
