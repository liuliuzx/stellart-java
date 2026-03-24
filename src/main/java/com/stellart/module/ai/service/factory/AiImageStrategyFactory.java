package com.stellart.module.ai.service.factory;

import com.stellart.common.exception.BusinessException;
import com.stellart.module.ai.service.strategy.AiImageStrategy;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AiImageStrategyFactory {

    private final List<AiImageStrategy> strategies;

    public AiImageStrategyFactory(List<AiImageStrategy> strategies) {
        this.strategies = strategies;
    }

    public AiImageStrategy getStrategy(String model) {
        if (model == null || model.isBlank()) {
            throw new BusinessException("不支持的模型类型");
        }
        for (AiImageStrategy strategy : strategies) {
            if (strategy.supports(model)) {
                return strategy;
            }
        }
        throw new BusinessException("不支持的模型类型");
    }
}
