package com.stellart.module.ai.dto.aliyun;

/**
 * DashScope 同步接口响应体顶层的错误形态约定。
 * <p>
 * 失败时通常返回非空的 {@code code} 与可读 {@code message}；成功时 {@code code} 多为空或不存在，
 * 具体以接口文档为准。实现类（如 {@link WanxImageRes}、{@link QwenImageRes}）通过实现本接口
 * 便于在统一位置根据 {@link #code()} 判定是否为业务错误。
 */
public interface AliyunDashScopeError {

    /** 错误码；成功响应中常为空。 */
    String code();

    /** 错误描述或成功时的附带信息。 */
    String message();
}
