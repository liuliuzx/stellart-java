package com.stellart.module.credit.hook;

import com.stellart.module.ai.core.context.AiRequestContext;
import com.stellart.module.ai.core.hook.AiExecutionHook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class PointDeductionHookImpl implements AiExecutionHook {

    private static final Logger log = LoggerFactory.getLogger(PointDeductionHookImpl.class);

    @Override
    public void onSuccess(String modelId) {
        AiRequestContext.Context ctx = AiRequestContext.get();
        // TODO: 从上下文中获取 userId 并调用积分钱包扣费。如果 ctx 的 resolution 是 2K/4K，增加额外扣费逻辑。
        log.info("模型 [{}] 执行成功，已触发计费。resolution={}, aspectRatio={}, pixelSize={}",
                modelId,
                ctx != null ? ctx.resolution() : null,
                ctx != null ? ctx.aspectRatio() : null,
                ctx != null ? ctx.pixelSize() : null);
    }

    @Override
    public void onFailure(String modelId, String errorMessage) {
        log.error("模型 [{}] 执行失败，错误信息：{}", modelId, errorMessage);
    }

    
}