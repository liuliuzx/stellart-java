package com.stellart.module.ai.dto;

import lombok.Data;

@Data
public class ImageToImageDTO {

    /** 正向提示词 */
    private String prompt;
    /** 参考图（垫图）URL，须公网可访问 */
    private String refImage;
    /** 输出尺寸，如 1024*1024 */
    private String size;
    /**
     * 垫图模式（万相 wanx 专用；千问多模态图生图不使用，可忽略）。
     */
    private String refMode;
    /**
     * 与参考图的相似度（万相 wanx 专用；千问多模态不使用，可忽略）。
     */
    private Double refStrength;
}
