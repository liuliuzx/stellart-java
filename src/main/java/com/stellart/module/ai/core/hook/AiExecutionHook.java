package com.stellart.module.ai.core.hook;

public interface AiExecutionHook {

    default void onSuccess(String modelId) {}

    default void onFailure(String modelId, String errorMessage) {}
}
