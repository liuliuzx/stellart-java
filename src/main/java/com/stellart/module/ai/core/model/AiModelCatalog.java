package com.stellart.module.ai.core.model;

import com.stellart.module.ai.config.StellartModelProperties;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 模型目录：前端展示 name -> (vendorModelId, preferredTool)。
 * <p>
 * 只读配置，不在代码中写死任何模型。
 */
@Component
public class AiModelCatalog {

    private final Map<String, AiModelConfig> displayNameToConfig;

    public AiModelCatalog(StellartModelProperties properties) {
        Map<String, AiModelConfig> map = new HashMap<>();

        if (properties != null) {
            List<AiModelConfig> models = properties.getModels();
            if (models != null) {
                for (AiModelConfig cfg : models) {
                    if (cfg == null || cfg.getName() == null || cfg.getName().isBlank()) {
                        continue;
                    }
                    map.put(normalize(cfg.getName()), cfg);
                }
            }

            Map<String, String> legacyMapping = properties.getModelMapping();
            if (legacyMapping != null) {
                for (Map.Entry<String, String> e : legacyMapping.entrySet()) {
                    if (e.getKey() == null || e.getKey().isBlank()) {
                        continue;
                    }
                    if (e.getValue() == null || e.getValue().isBlank()) {
                        continue;
                    }
                    String k = normalize(e.getKey());
                    AiModelConfig existing = map.get(k);
                    if (existing == null) {
                        AiModelConfig cfg = new AiModelConfig();
                        cfg.setName(e.getKey().trim());
                        cfg.setVendorModelId(e.getValue().trim());
                        map.put(k, cfg);
                    } else if (existing.getVendorModelId() == null || existing.getVendorModelId().isBlank()) {
                        existing.setVendorModelId(e.getValue().trim());
                    }
                }
            }
        }

        this.displayNameToConfig = Collections.unmodifiableMap(map);
    }

    public String resolveVendorModelId(String displayNameOrNull) {
        AiModelConfig cfg = resolve(displayNameOrNull);
        return cfg != null ? cfg.getVendorModelId() : null;
    }

    public String resolvePreferredTool(String displayNameOrNull) {
        AiModelConfig cfg = resolve(displayNameOrNull);
        return cfg != null ? cfg.getPreferredTool() : null;
    }

    public AiModelConfig resolve(String displayNameOrNull) {
        if (displayNameOrNull == null || displayNameOrNull.isBlank()) {
            return null;
        }
        return displayNameToConfig.get(normalize(displayNameOrNull));
    }

    private static String normalize(String s) {
        return s.trim().toLowerCase(Locale.ROOT);
    }
}

