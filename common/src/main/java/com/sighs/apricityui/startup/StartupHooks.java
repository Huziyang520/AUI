package com.sighs.apricityui.startup;

import com.sighs.apricityui.spi.AuiServices;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

public final class StartupHooks {
    private static final Logger LOGGER = LoggerFactory.getLogger("apricityui/startup");
    private static final AtomicBoolean DISPATCHED = new AtomicBoolean();
    private static final List<Method> HOOKS = new ArrayList<>();

    private static final AtomicBoolean FIRST_DRAW_PENDING = new AtomicBoolean();
    private static final StartupContext CONTEXT = createContext();

    private static StartupContext createContext() {
        // The Lite jar omits the browser implementation, not the startup event.
        try {
            return Class.forName("com.sighs.apricityui.startup.BrowserStartupContext")
                    .asSubclass(StartupContext.class).getDeclaredConstructor().newInstance();
        } catch (ClassNotFoundException lite) {
            return new StartupContext();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot initialize startup context", failure);
        }
    }

    public static StartupContext context() {
        return CONTEXT;
    }

    public static void draw(Object graphics, int guiWidth, int guiHeight, int rasterWidth, int rasterHeight) {
        if (FIRST_DRAW_PENDING.compareAndSet(true, false)) raiseScriptStartup();
        CONTEXT.draw(graphics, guiWidth, guiHeight, rasterWidth, rasterHeight);
    }

    public static void dispatch() {
        if (!DISPATCHED.compareAndSet(false, true)) {
            return;
        }

        CONTEXT.install();
        FIRST_DRAW_PENDING.set(true);
        dispatchHooks();
        CONTEXT.prepare();
    }

    private static void dispatchHooks() {
        final long startedNanos = System.nanoTime();
        discover();
        if (HOOKS.isEmpty()) {
            LOGGER.info("startup hooks: none registered");
            return;
        }
        final StartupContext context = context();
        int invoked = 0;
        for (Method hook : HOOKS) {
            try {
                hook.invoke(null, context);
                invoked++;
            } catch (InvocationTargetException failed) {
                LOGGER.error("@StartupHook {} threw", describe(hook), failed.getCause());
            } catch (Throwable failed) {
                LOGGER.error("@StartupHook {} could not run", describe(hook), failed);
            }
        }
        LOGGER.info("startup hooks: {}/{} invoked in {} ms", invoked, HOOKS.size(),
                (System.nanoTime() - startedNanos) / 1_000_000L);
    }

    private static void raiseScriptStartup() {
        try {
            AuiServices.script().startupPhase(context());
        } catch (Throwable failure) {
            LOGGER.error("startup script event failed", failure);
        }
    }

    private static void discover() {
        try {
            AuiServices.client().scanAnnotationStaticMethods(StartupHook.class, StartupHooks::register, () -> {
            });
        } catch (Throwable failure) {
            LOGGER.warn("startup hook scan failed: {}", failure.toString());
        }

        HOOKS.sort(Comparator.<Method>comparingInt(StartupHooks::priorityOf).reversed()
                .thenComparing(hook -> hook.getDeclaringClass().getName())
                .thenComparing(Method::getName));
    }

    private static synchronized void register(Method method) {
        if (!Modifier.isStatic(method.getModifiers())) {
            LOGGER.error("@StartupHook {} must be static", describe(method));
            return;
        }
        final Class<?>[] parameters = method.getParameterTypes();
        if (parameters.length != 1 || !parameters[0].isAssignableFrom(StartupContext.class)) {
            LOGGER.error("@StartupHook {} must take exactly one StartupContext parameter", describe(method));
            return;
        }
        try {
            method.setAccessible(true);
        } catch (Throwable ignored) {
        }
        if (!HOOKS.contains(method)) {
            HOOKS.add(method);
        }
    }

    private static int priorityOf(Method method) {
        final StartupHook hook = method.getAnnotation(StartupHook.class);
        return hook == null ? 0 : hook.priority();
    }

    private static String describe(Method method) {
        return method.getDeclaringClass().getName() + "#" + method.getName();
    }
}
