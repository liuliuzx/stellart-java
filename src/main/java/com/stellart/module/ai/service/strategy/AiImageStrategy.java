package com.stellart.module.ai.service.strategy;

import com.stellart.module.ai.dto.GenerateImageReq;

public interface AiImageStrategy {

    boolean supports(String model);

    String generate(GenerateImageReq req);
}
