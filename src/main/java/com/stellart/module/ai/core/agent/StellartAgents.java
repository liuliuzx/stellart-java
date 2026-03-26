package com.stellart.module.ai.core.agent;

import java.util.Locale;

/**
 * Stellart 智能体名称清单（前端展示/传参的名称）。
 * <p>
 * 约定：前端传 agent="auto" 或空 -> {@link #GENERAL_AUTO}。
 */
public enum StellartAgents {

    // ====== 通用风格（不明确指定风格） ======
    GENERAL_AUTO("Auto General", "通用绘图副驾（默认）"),
    GENERAL_BALANCED("General Balanced", "通用均衡风格：兼顾画面质量与可控性"),
    GENERAL_CREATIVE("General Creative", "通用创意风格：更大胆的构图与细节"),

    // ====== 明确风格 ======
    STYLE_PHOTOREAL("Photo Real", "照片级写实：更强调光影、镜头语言与真实材质"),
    STYLE_INK_CHINA("Ink China", "国风水墨：留白、宣纸质感、写意笔触"),
    STYLE_CYBERPUNK("Cyberpunk", "赛博朋克：霓虹、高对比、未来都市氛围");

    private final String agentName;
    private final String description;

    StellartAgents(String agentName, String description) {
        this.agentName = agentName;
        this.description = description;
    }

    public String getAgentName() {
        return agentName;
    }

    public String getDescription() {
        return description;
    }

    public static StellartAgents fromAgentName(String agentNameOrNull) {
        if (agentNameOrNull == null || agentNameOrNull.isBlank()) {
            return null;
        }
        String n = agentNameOrNull.trim().toLowerCase(Locale.ROOT);
        for (StellartAgents a : values()) {
            if (a.agentName.toLowerCase(Locale.ROOT).equals(n)) {
                return a;
            }
        }
        return null;
    }
}

