package com.stellart.module.ai.dto.aliyun;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

/**
 * 通义万相文生图同步响应体，与官方 JSON 对齐以便 {@link org.springframework.web.client.RestClient} 反序列化。
 * <p>
 * 成功时从 {@code output.results[]} 取首张 {@link WanxResult#url()}；失败时检查顶层 {@link #code()}。
 *
 * @param code    错误码（成功时常为空）
 * @param message 错误信息或说明
 * @param output  成功时的结果容器，内含 {@code results}
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record WanxImageRes(String code, String message, WanxOutput output) implements AliyunDashScopeError {

    /** 万相输出块：{@code results} 为生成结果列表。 */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record WanxOutput(List<WanxResult> results) {}

    /** 单张生成结果，含可访问的图片 URL。 */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record WanxResult(String url) {}
}
