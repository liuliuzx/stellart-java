package com.stellart.module.ai.service.strategy.impl;

import com.stellart.module.ai.config.AiImageProperties;
import com.stellart.module.ai.dto.GenerateImageReq;
import com.stellart.module.ai.dto.aliyun.AliyunImageParameters;

/**
 * 将业务入参 {@link GenerateImageReq} 与 yml 中阿里云厂商配置合并为 DashScope 调用所需的
 * 实际模型名与 {@link AliyunImageParameters}。
 * <p>
 * 万相与千问两个策略共用本类，避免重复维护「api-model 映射、默认 n/size、negative_prompt」等逻辑。
 */
final class AliyunImageReqAssembler {

    /** {@link AiImageProperties#getProviders()} 中阿里云条目的 key。 */
    static final String PROVIDER_KEY = "aliyun";

    private AliyunImageReqAssembler() {}

    /**
     * 一次生图调用在 HTTP 层需要的最小上下文。
     *
     * @param apiModel   最终写入请求 JSON {@code model} 字段的值（可能被配置覆盖）
     * @param parameters 请求体 {@code parameters} 块
     */
    record Context(String apiModel, AliyunImageParameters parameters) {}

    /**
     * 根据 {@code stellart.ai.image.providers.aliyun.models.<业务model>} 解析映射与默认项，
     * 拼装出 DashScope 请求用的 model 与 parameters。
     *
     * @param properties 全局生图配置
     * @param req        控制器传入的生图请求
     * @return 非 null；若某配置项未设置则使用请求内字段或合理默认值（如 {@code n} 默认为 1）
     */
    static Context assemble(AiImageProperties properties, GenerateImageReq req) {
        AiImageProperties.ProviderConfig cfg = properties.getProviders().get(PROVIDER_KEY);
        AiImageProperties.ProviderModelConfig mc =
                cfg != null && cfg.getModels() != null ? cfg.getModels().get(req.getModel()) : null;

        String apiModel = req.getModel();
        if (mc != null && mc.getApiModel() != null && !mc.getApiModel().isBlank()) {
            apiModel = mc.getApiModel();
        }

        int n = req.getN() != null ? req.getN() : (mc != null && mc.getDefaultN() != null ? mc.getDefaultN() : 1);
        String size = req.getSize();
        if ((size == null || size.isBlank()) && mc != null && mc.getDefaultSize() != null) {
            size = mc.getDefaultSize();
        }

        String negativePrompt = null;
        Boolean promptExtend = null;
        Boolean watermark = null;
        if (mc != null) {
            if (mc.getNegativePrompt() != null && !mc.getNegativePrompt().isBlank()) {
                negativePrompt = mc.getNegativePrompt();
            }
            promptExtend = mc.getPromptExtend();
            watermark = mc.getWatermark();
        }
        String sizeOrNull = (size != null && !size.isBlank()) ? size : null;
        AliyunImageParameters parameters =
                new AliyunImageParameters(n, sizeOrNull, negativePrompt, promptExtend, watermark);
        return new Context(apiModel, parameters);
    }
}
