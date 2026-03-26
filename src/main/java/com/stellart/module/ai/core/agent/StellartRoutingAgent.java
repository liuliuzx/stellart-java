package com.stellart.module.ai.core.agent;

import com.agentsflex.core.agent.route.RoutingAgentRegistry;
import com.stellart.module.ai.config.StellartCanvasProperties;
import com.stellart.module.ai.core.context.AiRequestContext;
import com.stellart.module.ai.core.model.AiModelCatalog;
import com.stellart.module.api.dto.StellartChatReq;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Stellart 智能体路由中枢。
 * <p>
 * - 前端明确指定 agent：直接路由到对应风格智能体
 * - agent=auto 或空：走通用风格智能体（默认）
 */
@Component
public class StellartRoutingAgent {

    private final StellartAgent executor;
    private final AiModelCatalog modelCatalog;
    private final StellartCanvasProperties canvasProperties;

    public StellartRoutingAgent(StellartAgent executor, AiModelCatalog modelCatalog, StellartCanvasProperties canvasProperties) {
        this.executor = executor;
        this.modelCatalog = modelCatalog;
        this.canvasProperties = canvasProperties;
        buildRegistry();
    }

    public String chat(StellartChatReq req) {
        StellartAgents chosen = chooseAgent(req);

        String userMessage = req != null ? req.getMessage() : null;
        String resolution = resolveResolution(req, userMessage);
        String aspectRatio = resolveAspectRatio(req, userMessage);
        String aliyunPixelSize = resolveAliyunPixelSize(req, resolution, aspectRatio);

        AiRequestContext.set(new AiRequestContext.Context(resolution, aspectRatio, aliyunPixelSize));
        try {
            String systemPrompt = buildSystemPrompt(chosen, req, resolution, aspectRatio, aliyunPixelSize);
            return executor.chat(systemPrompt, userMessage);
        } finally {
            AiRequestContext.clear();
        }
    }

    private StellartAgents chooseAgent(StellartChatReq req) {
        String agentName = req != null ? req.getAgent() : null;
        if (agentName == null || agentName.isBlank() || "auto".equalsIgnoreCase(agentName)) {
            return StellartAgents.GENERAL_AUTO;
        }
        StellartAgents a = StellartAgents.fromAgentName(agentName);
        return a != null ? a : StellartAgents.GENERAL_AUTO;
    }

    private String buildSystemPrompt(
            StellartAgents agent,
            StellartChatReq req,
            String resolution,
            String aspectRatio,
            String aliyunPixelSize) {
        String base = "你是一个专业的 AI 绘图副驾（Stellart）。你需要把用户的意图扩写为专业提示词，并确保参数准确。";
        if (resolution != null && !resolution.isBlank()) {
            base += "如果用户要求分辨率：" + resolution + "，请在提示词中强调。";
        }
        if (aspectRatio != null && !aspectRatio.isBlank()) {
            base += "用户画幅比例为：" + aspectRatio + "。";
        }

        String style = switch (agent) {
            case GENERAL_AUTO -> "风格：通用（不强制具体风格）。";
            case GENERAL_BALANCED -> "风格：通用均衡（清晰、可控、少跑偏）。";
            case GENERAL_CREATIVE -> "风格：通用创意（更大胆的构图与细节）。";
            case STYLE_PHOTOREAL -> "风格：照片级写实（真实光影、镜头参数、材质细节）。";
            case STYLE_INK_CHINA -> "风格：国风水墨（宣纸、墨韵、留白、写意笔触）。";
            case STYLE_CYBERPUNK -> "风格：赛博朋克（霓虹、高对比、未来都市氛围、体积光）。";
        };

        String routing = buildModelRoutingPrompt(req);
        return base + style + routing;
    }

    private String buildModelRoutingPrompt(StellartChatReq req) {
        String modelDisplayName = req != null ? req.getModel() : null;
        String vendorModelId = modelCatalog.resolveVendorModelId(modelDisplayName);
        String preferredTool = modelCatalog.resolvePreferredTool(modelDisplayName);
        String sizeRaw = req != null ? req.getSize() : null;
        String userMessage = req != null ? req.getMessage() : null;
        String resolution = resolveResolution(req, userMessage);
        String aspectRatio = resolveAspectRatio(req, userMessage);
        String aliyunPixelSize = resolveAliyunPixelSize(req, resolution, aspectRatio);
        String geminiAspectRatio = resolveGeminiAspectRatio(sizeRaw, aspectRatio);

        if (modelDisplayName == null || modelDisplayName.isBlank() || "auto".equalsIgnoreCase(modelDisplayName)) {
            return "自主选择最合适的工具。若首选失败返回 EXECUTION_FAILED，请尝试另一个工具并向用户解释。";
        }

        if ("gemini".equalsIgnoreCase(preferredTool)) {
            String mid = vendorModelId != null ? vendorModelId : modelDisplayName;
            return "⚠️ 必须【首选】 draw_with_gemini 工具，严格传递 modelId='" + mid + "'，并传递 aspect_ratio='" + geminiAspectRatio + "'。"
                    + "如果返回 EXECUTION_FAILED，你必须立刻调用 draw_with_aliyun 作为降级方案，并向用户解释。";
        }

        if ("aliyun".equalsIgnoreCase(preferredTool)) {
            String mid = vendorModelId != null ? vendorModelId : modelDisplayName;
            return "⚠️ 必须【首选】 draw_with_aliyun 工具，严格传递 modelId='" + mid + "' 和 size='" + aliyunPixelSize + "'。"
                    + "如果返回 EXECUTION_FAILED，说明其宕机，你必须立刻调用 draw_with_gemini 作为降级方案，并向用户解释。";
        }

        String mid = vendorModelId != null ? vendorModelId : modelDisplayName;
        return "⚠️ 必须【首选】 draw_with_aliyun 工具，严格传递 modelId='" + mid + "' 和 size='" + aliyunPixelSize + "'。"
                + "如果返回 EXECUTION_FAILED，说明其宕机，你必须立刻调用 draw_with_gemini 作为降级方案，并向用户解释。";
    }

    private void buildRegistry() {
        RoutingAgentRegistry r = new RoutingAgentRegistry();
        for (StellartAgents a : StellartAgents.values()) {
            r.register(a.getAgentName(), a.getDescription(), (chatModel, userInput, memoryPrompt) -> null);
        }
    }

    private static String toAspectRatio(String size) {
        if (size == null || size.isBlank() || !size.contains("*")) {
            return "1:1";
        }
        String[] parts = size.split("\\*");
        if (parts.length != 2) {
            return "1:1";
        }
        try {
            int w = Integer.parseInt(parts[0].trim());
            int h = Integer.parseInt(parts[1].trim());
            if (w <= 0 || h <= 0) {
                return "1:1";
            }
            int g = gcd(w, h);
            return (w / g) + ":" + (h / g);
        } catch (NumberFormatException e) {
            return "1:1";
        }
    }

    private static int gcd(int a, int b) {
        int x = Math.abs(a);
        int y = Math.abs(b);
        while (y != 0) {
            int t = x % y;
            x = y;
            y = t;
        }
        return x == 0 ? 1 : x;
    }

    private String resolveResolution(StellartChatReq req, String userMessage) {
        String r = req != null ? req.getResolution() : null;
        if (r != null && !r.isBlank()) {
            return r.trim();
        }
        List<String> allowed = canvasProperties != null ? canvasProperties.getResolutions() : null;
        String detected = detectOneOf(userMessage, allowed);
        if (detected != null) {
            return detected;
        }
        return canvasProperties != null ? canvasProperties.getDefaultResolution() : "1K";
    }

    private String resolveAspectRatio(StellartChatReq req, String userMessage) {
        String s = req != null ? req.getSize() : null;
        if (s != null && !s.isBlank()) {
            s = s.trim();
            if (s.contains("*")) {
                return toAspectRatio(s);
            }
            if (s.contains(":")) {
                return s;
            }
        }
        List<String> allowed = canvasProperties != null ? canvasProperties.getAspectRatios() : null;
        String detected = detectOneOf(userMessage, allowed);
        if (detected != null) {
            return detected;
        }
        return canvasProperties != null ? canvasProperties.getDefaultAspectRatio() : "1:1";
    }

    private String resolveAliyunPixelSize(StellartChatReq req, String resolution, String aspectRatio) {
        String s = req != null ? req.getSize() : null;
        if (s != null && !s.isBlank() && s.contains("*")) {
            return s.trim();
        }
        int base = 1024;
        if (canvasProperties != null && canvasProperties.getResolutionBasePixels() != null) {
            Integer b = canvasProperties.getResolutionBasePixels().get(resolution);
            if (b == null) {
                b = canvasProperties.getResolutionBasePixels().get(resolution == null ? null : resolution.trim());
            }
            if (b != null && b > 0) {
                base = b;
            }
        }
        int[] wh = ratioToPixels(aspectRatio, base);
        return wh[0] + "*" + wh[1];
    }

    private static String resolveGeminiAspectRatio(String sizeRaw, String fallbackAspectRatio) {
        if (sizeRaw != null && !sizeRaw.isBlank()) {
            String s = sizeRaw.trim();
            if (s.contains(":")) {
                return s;
            }
            if (s.contains("*")) {
                return toAspectRatio(s);
            }
        }
        return fallbackAspectRatio != null ? fallbackAspectRatio : "1:1";
    }

    private static String detectOneOf(String text, List<String> allowed) {
        if (text == null || text.isBlank() || allowed == null || allowed.isEmpty()) {
            return null;
        }
        String lower = text.toLowerCase(Locale.ROOT);
        for (String opt : allowed) {
            if (opt == null || opt.isBlank()) {
                continue;
            }
            String o = opt.trim();
            if (lower.contains(o.toLowerCase(Locale.ROOT))) {
                return o;
            }
        }
        return null;
    }

    private static int[] ratioToPixels(String aspectRatio, int base) {
        // base 作为较长边（接近 1K/2K/4K 的语义），根据比例推导 w/h
        int wRatio = 1;
        int hRatio = 1;
        if (aspectRatio != null) {
            Matcher m = Pattern.compile("\\b(\\d+)\\s*:\\s*(\\d+)\\b").matcher(aspectRatio);
            if (m.find()) {
                try {
                    wRatio = Integer.parseInt(m.group(1));
                    hRatio = Integer.parseInt(m.group(2));
                } catch (NumberFormatException ignored) {
                    wRatio = 1;
                    hRatio = 1;
                }
            }
        }
        if (wRatio <= 0 || hRatio <= 0) {
            wRatio = 1;
            hRatio = 1;
        }

        boolean widthIsLonger = wRatio >= hRatio;
        int longSide = base;
        int shortSide = (int) Math.round((longSide * (widthIsLonger ? (double) hRatio / wRatio : (double) wRatio / hRatio)));

        int w = widthIsLonger ? longSide : shortSide;
        int h = widthIsLonger ? shortSide : longSide;

        // 对齐到 8 的倍数，避免部分生图模型对尺寸的限制
        w = roundToMultiple(w, 8);
        h = roundToMultiple(h, 8);
        if (w <= 0) w = 8;
        if (h <= 0) h = 8;
        return new int[]{w, h};
    }

    private static int roundToMultiple(int v, int multiple) {
        if (multiple <= 1) {
            return v;
        }
        return Math.max(multiple, (v / multiple) * multiple);
    }
}

