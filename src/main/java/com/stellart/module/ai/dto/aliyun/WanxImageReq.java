package com.stellart.module.ai.dto.aliyun;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * 通义万相「文生图」同步请求体，对应
 * {@code POST /services/aigc/text2image/image-synthesis}。
 *
 * @param model      DashScope 模型名（可与业务侧 model 不同，由 yml 中 {@code api-model} 映射）
 * @param input      包含正向提示词 {@code prompt}
 * @param parameters 张数、尺寸、负向提示等生成参数
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record WanxImageReq(String model, WanxInput input, AliyunImageParameters parameters) {

    /**
     * 万相同步接口的 {@code input} 块，当前仅承载文生图提示词。
     *
     * @param prompt 正向提示词
     */
    public record WanxInput(String prompt) {}
}
