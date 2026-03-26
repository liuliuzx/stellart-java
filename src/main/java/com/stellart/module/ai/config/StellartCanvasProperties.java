package com.stellart.module.ai.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@Configuration
@ConfigurationProperties(prefix = "stellart.canvas")
public class StellartCanvasProperties {

    /**
     * 允许的分辨率选项（前端传入/意图识别），如：1K、2K、4K。
     */
    private List<String> resolutions = new ArrayList<>();

    /**
     * 分辨率对应的基准边长（像素），用于从 aspectRatio 推导 aliyun size（w*h）。
     * 例：1K->1024，2K->2048，4K->4096
     */
    private Map<String, Integer> resolutionBasePixels = new HashMap<>();

    /**
     * 允许的画幅比例选项（前端传入/意图识别），如：1:1、16:9 等。
     */
    private List<String> aspectRatios = new ArrayList<>();

    /**
     * 当前端和意图识别都没给出 resolution 时的默认值。
     */
    private String defaultResolution = "1K";

    /**
     * 当前端和意图识别都没给出 size/aspectRatio 时的默认值。
     */
    private String defaultAspectRatio = "1:1";
}

