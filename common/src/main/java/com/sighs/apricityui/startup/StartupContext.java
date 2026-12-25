package com.sighs.apricityui.startup;

import com.sighs.apricityui.spi.AuiServices;

import java.nio.file.Path;
import java.util.function.DoubleSupplier;

/** Shared startup API. Page operations are inert when the browser is not bundled. */
public class StartupContext {
    private static final String PHASE = "startup";
    private final long startedNanos = System.nanoTime();

    StartupContext() {}

    void install() {}

    void prepare() {}

    void draw(Object graphics, int guiWidth, int guiHeight, int rasterWidth, int rasterHeight) {}

    public void showPage(String html) {}

    public void showPageUrl(String url) {}

    public void loadProject(String project) {}

    public void eval(String script) {}

    public void hide() {}

    public boolean webViewAvailable() {
        return false;
    }

    public String webViewUnavailableReason() {
        return "WebView is not included in ApricityUI Lite";
    }

    public int rasterWidth() {
        return 0;
    }

    public int rasterHeight() {
        return 0;
    }

    public int windowWidth() {
        return (int) Math.round(number(0.0d, () -> AuiServices.client().getWindowWidth()));
    }

    public int windowHeight() {
        return (int) Math.round(number(0.0d, () -> AuiServices.client().getWindowHeight()));
    }

    public int guiWidth() {
        return (int) number(0.0d, () -> AuiServices.client().getScaledWidth());
    }

    public int guiHeight() {
        return (int) number(0.0d, () -> AuiServices.client().getScaledHeight());
    }

    public double guiScale() {
        final int scaled = guiWidth();
        if (scaled <= 0) {
            return 1.0d;
        }
        final double physical = windowWidth();
        return physical > 0.0d ? physical / scaled : 1.0d;
    }

    public Path gameDirectory() {
        try {
            return AuiServices.client().getGameDirectory();
        } catch (Throwable failure) {
            return null;
        }
    }

    public long elapsedMillis() {
        return (System.nanoTime() - startedNanos) / 1_000_000L;
    }

    public String phase() {
        return PHASE;
    }

    private static double number(double fallback, DoubleSupplier supplier) {
        try {
            final double value = supplier.getAsDouble();
            return Double.isFinite(value) ? value : fallback;
        } catch (Throwable failure) {
            return fallback;
        }
    }
}
