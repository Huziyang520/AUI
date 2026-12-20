package com.sighs.apricityui.dev;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sighs.apricityui.dev.debug.ExternalDebugServer;
import com.sighs.apricityui.dev.resource.ResourcePreviewDialog;
import com.sighs.apricityui.init.Document;
import com.sighs.apricityui.layout.Position;
import com.sighs.apricityui.spi.DeveloperTools;
import org.slf4j.Logger;

public final class BuiltinDeveloperTools extends DeveloperTools {
    @Override public boolean available() { return true; }
    @Override public void installLogBridge(Logger logger) { DevToolsLogBridge.install(logger); }
    @Override public void drainLogs() { DevTools.drainLogs(); }
    @Override public void startDebugServer() { ExternalDebugServer.startIfEnabled(); }
    @Override public void reconcileDebugServer() { ExternalDebugServer.reconcileConfiguration(); }
    @Override public void tickDebugServer() { ExternalDebugServer.tick(); }

    @Override
    public void refresh() {
        DevTools.refresh();
        ResourceManager.refresh();
    }

    @Override public void toggleInspector() { DevTools.toggle(); }
    @Override public void toggleResourceManager() { ResourceManager.toggle(); }
    @Override public void openResourceManager() { ResourceManager.open(); }
    @Override public void closeResourceManager() { ResourceManager.close(); }
    @Override public boolean isResourceManagerOpen() { return ResourceManager.isOpen(); }
    @Override public Document getToolDocument() { return DevTools.getToolDocument(); }
    @Override public boolean selectDocument(Document document) { return DevTools.selectDocument(document); }
    @Override public boolean prepareRender(Document document) { return DevTools.prepareRender(document); }
    @Override public void handleInspectMouseMove(Position position) { DevTools.handleInspectMouseMove(position); }
    @Override public boolean handleInspectMouseDown(Position position, int button) {
        return DevTools.handleInspectMouseDown(position, button);
    }
    @Override public boolean handleInspectMouseUp(int button) { return DevTools.handleInspectMouseUp(button); }
    @Override public void drawPreview(PoseStack pose, Document owner) { ResourcePreviewDialog.draw(pose, owner); }
    @Override public void drawWorldPreview(PoseStack pose, Document owner) { ResourcePreviewDialog.drawInWorld(pose, owner); }
}
