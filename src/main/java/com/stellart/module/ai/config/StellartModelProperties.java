package com.stellart.module.ai.config;

import com.stellart.module.ai.core.model.AiModelConfig;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@Configuration
@ConfigurationProperties(prefix = "stellart.ai")
public class StellartModelProperties {

    /**
     * 推荐用这个：显式声明每个模型的厂商 ID + 首选工具。
     */
    private List<AiModelConfig> models = new ArrayList<>();

    /**
     * 兼容简版：只做 name -> vendorModelId 映射（yml key 为 model-mapping）。
     */
    private Map<String, String> modelMapping = new HashMap<>();
}

