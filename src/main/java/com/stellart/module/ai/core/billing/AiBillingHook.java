package com.stellart.module.ai.core.billing;

public interface AiBillingHook {
    void deductPoints(String modelId);
}

