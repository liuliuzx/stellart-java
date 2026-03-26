package com.stellart.module.api.service;

import com.stellart.module.ai.core.agent.StellartRoutingAgent;
import com.stellart.module.api.dto.StellartChatReq;
import org.springframework.stereotype.Service;

@Service
public class StellartService {

    private final StellartRoutingAgent stellartRoutingAgent;

    public StellartService(StellartRoutingAgent stellartRoutingAgent) {
        this.stellartRoutingAgent = stellartRoutingAgent;
    }

    public String chat(StellartChatReq req) {
        return stellartRoutingAgent.chat(req);
    }
}

