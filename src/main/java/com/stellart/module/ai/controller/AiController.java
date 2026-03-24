package com.stellart.module.ai.controller;

import com.stellart.common.core.Result;
import com.stellart.module.ai.dto.GenerateImageReq;
import com.stellart.module.ai.service.factory.AiImageStrategyFactory;
import com.stellart.module.ai.service.strategy.AiImageStrategy;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiController {

    private final AiImageStrategyFactory factory;

    @PostMapping("/image/generate")
    public Result<String> generate(@RequestBody GenerateImageReq req) {
        AiImageStrategy strategy = factory.getStrategy(req.getModel());
        String url = strategy.generate(req);
        return Result.success(url);
    }
}
