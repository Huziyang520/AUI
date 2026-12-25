package com.sighs.apricityui.spi;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sighs.apricityui.init.Document;
import com.sighs.apricityui.layout.Position;
import org.slf4j.Logger;

/** Client hooks shared by all loaders. Lite has no inspector, preview windows or debug server. */
public class DeveloperTools {
    public static final DeveloperTools TOOLS = load();

    private static DeveloperTools load() {
        try {
            return Class.forName("com.sighs.apricityui.dev.BuiltinDeveloperTools")
                    .asSubclass(DeveloperTools.class).getDeclaredConstructor().newInstance();
        } catch (ClassNotFoundException lite) {
            return new DeveloperTools();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot initialize developer tools", failure);
        }
    }

    public boolean available() { return false; }
    public void installLogBridge(Logger logger) {}
    public void drainLogs() {}
    public void startDebugServer() {}
    public void reconcileDebugServer() {}
    public void tickDebugServer() {}
    public void refresh() {}
    public void toggleInspector() {}
    public void toggleResourceManager() {}
    public void openResourceManager() {}
    public void closeResourceManager() {}
    public boolean isResourceManagerOpen() { return false; }
    public Document getToolDocument() { return null; }
    public boolean selectDocument(Document document) { return false; }
    public boolean prepareRender(Document document) { return false; }
    public void handleInspectMouseMove(Position position) {}
    public boolean handleInspectMouseDown(Position position, int button) { return false; }
    public boolean handleInspectMouseUp(int button) { return false; }
    public void drawPreview(PoseStack pose, Document owner) {}
    public void drawWorldPreview(PoseStack pose, Document owner) {}
}
