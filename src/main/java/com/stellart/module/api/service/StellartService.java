package com.stellart.module.api.service;

import com.stellart.module.ai.core.agent.StellartRoutingAgent;
import com.stellart.module.ai.core.billing.AiBillingHook;
import com.stellart.module.ai.core.context.AiRequestContext;
import com.stellart.module.api.dto.StellartChatReq;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class StellartService implements AiBillingHook {

    private final StellartRoutingAgent stellartRoutingAgent;

    private static final Logger log = LoggerFactory.getLogger(StellartService.class);

    public StellartService(StellartRoutingAgent stellartRoutingAgent) {
        this.stellartRoutingAgent = stellartRoutingAgent;
    }

    public String chat(StellartChatReq req) {
        return stellartRoutingAgent.chat(req);
    }

    @Override
    public void deductPoints(String modelId) {
        // TODO Auto-generated method stub
        // TODO: 1. 从 ThreadLocal 或安全上下文中获取当前请求的 userId。 2. 调用积分钱包服务，根据 modelId 扣除对应的积分。
        AiRequestContext.Context ctx = AiRequestContext.get();
        // TODO: 若 ctx.resolution 为 "2K"/"4K"，请在扣费中叠加更高的分辨率成本（例如：2K 加价、4K 加价）。
        //       你可以从 ctx.pixelSize / ctx.aspectRatio 中进一步推导耗材成本。
        log.info("模型 [{}] 执行成功，已触发业务扣费。resolution={}, aspectRatio={}, pixelSize={}",
                modelId,
                ctx != null ? ctx.resolution() : null,
                ctx != null ? ctx.aspectRatio() : null,
                ctx != null ? ctx.pixelSize() : null);
    }
}

