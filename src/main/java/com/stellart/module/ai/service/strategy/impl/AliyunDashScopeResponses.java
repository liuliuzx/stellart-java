package com.stellart.module.ai.service.strategy.impl;

import com.stellart.common.exception.BusinessException;
import com.stellart.module.ai.dto.aliyun.AliyunDashScopeError;
import com.stellart.module.ai.dto.aliyun.QwenImageRes;
import com.stellart.module.ai.dto.aliyun.WanxImageRes;

/**
 * DashScope 生图响应的通用解析与错误判定，供万相 / 千问策略复用。
 * <p>
 * 不包含 HTTP 层逻辑，仅处理已反序列化后的 DTO。
 */
final class AliyunDashScopeResponses {

    private AliyunDashScopeResponses() {}

    /**
     * 若响应表示 API 级别失败（{@code code} 非空），抛出 {@link BusinessException}。
     * <p>
     * 应在解析图片 URL 之前调用，以便优先暴露服务端返回的诊断信息。
     *
     * @param res 万相或千问的响应根对象
     * @throws BusinessException 当 {@link AliyunDashScopeError#code()} 存在且非空白时
     */
    static void throwIfError(AliyunDashScopeError res) {
        String code = res.code();
        if (code != null && !code.isBlank()) {
            String msg = res.message();
            throw new BusinessException(
                    "阿里云生图失败: " + code + " — " + (msg != null && !msg.isBlank() ? msg : "未知错误"));
        }
    }

    /**
     * 从万相 {@code output.results} 取首张图片 URL（多图时与业务约定一致只返回第一张）。
     *
     * @param res 已判错的万相响应；若结构缺失则返回 null
     * @return 首张结果的 {@code url}，或 null
     */
    static String firstWanxImageUrl(WanxImageRes res) {
        if (res.output() == null || res.output().results() == null || res.output().results().isEmpty()) {
            return null;
        }
        WanxImageRes.WanxResult first = res.output().results().get(0);
        return first != null ? first.url() : null;
    }

    /**
     * 从千问 {@code output.choices[0].message.content} 中扫描首个非空 {@code image} 字段。
     *
     * @param res 已判错的千问响应；若结构缺失或无图片片段则返回 null
     * @return 图片 URL，或 null
     */
    static String firstQwenImageUrl(QwenImageRes res) {
        if (res.output() == null || res.output().choices() == null || res.output().choices().isEmpty()) {
            return null;
        }
        QwenImageRes.QwenAssistantMessage message = res.output().choices().get(0).message();
        if (message == null || message.content() == null) {
            return null;
        }
        for (QwenImageRes.QwenContentItem item : message.content()) {
            if (item == null) {
                continue;
            }
            String image = item.image();
            if (image != null && !image.isBlank()) {
                return image;
            }
        }
        return null;
    }
}
