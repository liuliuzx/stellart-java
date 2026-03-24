package com.stellart.module.ai.dto;

import lombok.Data;

@Data
public class GenerateImageReq {

    /** 模型名，如 wanx-v1、cogview-3-flash；用于策略路由。 */
    private String model;

    /** 文生图提示词。 */
    private String prompt;

    /** 可选，如 1024*1024；不传则由各厂商默认。 */
    private String size;

    /** 可选生成张数；不传默认为 1。 */
    private Integer n;
}
