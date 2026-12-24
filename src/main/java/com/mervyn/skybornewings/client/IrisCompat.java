package com.mervyn.skybornewings.client;

import java.lang.reflect.Method;

public class IrisCompat {
    private static Object api;
    private static Method inUse, shadows;
    private static boolean looked;

    public static boolean shadersOn() {
        look();
        return ask(inUse);
    }

    public static boolean shadowPass() {
        look();
        return ask(shadows);
    }

    private static void look() {
        if (looked) return;
        looked = true;
        try {
            Class<?> cls = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            inUse = cls.getMethod("isShaderPackInUse");
            shadows = cls.getMethod("isRenderingShadowPass");
            api = cls.getMethod("getInstance").invoke(null);
        } catch (ReflectiveOperationException | LinkageError e) {
            api = null;
        }
    }

    private static boolean ask(Method question) {
        if (api == null) return false;
        try {
            return (boolean) question.invoke(api);
        } catch (ReflectiveOperationException e) {
            return false;
        }
    }
}
