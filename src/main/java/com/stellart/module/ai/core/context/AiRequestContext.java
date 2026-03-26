package com.stellart.module.ai.core.context;

public final class AiRequestContext {

    private static final ThreadLocal<Context> CTX = new ThreadLocal<>();

    private AiRequestContext() {}

    public static void set(Context context) {
        CTX.set(context);
    }

    public static Context get() {
        return CTX.get();
    }

    public static void clear() {
        CTX.remove();
    }

    public record Context(String resolution, String aspectRatio, String pixelSize) {}
}

