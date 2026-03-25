package com.stellart.module.ai.dto;

import lombok.Data;

@Data
public class GenerateImageReq {

    /** 模型名，如 wanx-v1、cogview-3-flash；用于策略路由。 */
    @NotBlank(message = "模型名不能为空")
    private String model;

    /** 文生图提示词。 */
    @NotBlank(message = "提示词不能为空")
    private String prompt;

    /** 可选，如 1024*1024；不传则由各厂商默认。 */
    @Pattern(regexp = "^\\d+\\*\\d+$", message = "尺寸格式应为宽*高，如 1024*1024")
    private String size;

    /** 可选生成张数；不传默认为 1。 */
    private Integer n;
}
