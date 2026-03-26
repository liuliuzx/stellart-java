package com.stellart.module.api.controller;

import com.stellart.common.core.Result;
import com.stellart.module.api.dto.StellartChatReq;
import com.stellart.module.api.service.StellartService;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stellart")
public class StellartController {

    private final StellartService stellartService;

    public StellartController(StellartService stellartService) {
        this.stellartService = stellartService;
    }

    @PostMapping("/chat")
    public Result<String> chat(@RequestBody StellartChatReq req) {
        return Result.success(stellartService.chat(req));
    }
}

