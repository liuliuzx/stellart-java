package com.stellart.module.api.dto;

import lombok.Data;

@Data
public class StellartChatReq {
    /**
     * 用户意图
     */
    private String message;

    /**
     * 具体模型名称（前端展示/传递），如 "Wan2.6-t2i", "Nano Banana Pro"；"auto" 或空代表自动选择
     */
    private String model;

    /**
     * 智能体名称（前端展示/传递），如 "Auto General", "Ink China", "Photo Real"；"auto" 代表通用风格智能体
     */
    private String agent;

    /**
     * 硬性像素尺寸，如 "1024*1024"
     */
    private String size;

    /**
     * 分辨率语义描述，如 "4K高清"
     */
    private String resolution;
}

