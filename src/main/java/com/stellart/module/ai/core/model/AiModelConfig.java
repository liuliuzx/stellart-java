package com.stellart.module.ai.core.model;

import lombok.Data;

@Data
public class AiModelConfig {
    /**
     * 前端展示/传递的模型名称（唯一）。
     */
    private String name;

    /**
     * 厂商侧真实模型 ID（下发给工具的 modelId）。
     */
    private String vendorModelId;

    /**
     * 首选工具：aliyun / gemini。
     */
    private String preferredTool;
}

