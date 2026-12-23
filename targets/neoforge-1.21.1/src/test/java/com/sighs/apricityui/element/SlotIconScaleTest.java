package com.sighs.apricityui.element;

import com.sighs.apricityui.init.Document;
import com.sighs.apricityui.init.Element;
import com.sighs.apricityui.parser.CSS;
import com.sighs.apricityui.render.RenderNode;
import com.sighs.apricityui.webapi.TestDocumentFactory;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class SlotIconScaleTest {
    @Test
    @SuppressWarnings("unchecked")
    void globalStyleLeavesIconScaleToTheSlotUnlessCssOverridesIt() throws Exception {
        // Loading the two platform elements registers them globally. Other tests
        // build generic slot/item elements and need their original factories.
        var field = Element.class.getDeclaredField("REGISTRY");
        field.setAccessible(true);
        var registry = (Map<String, BiFunction<Document, String, ? extends Element>>) field.get(null);
        var previousSlot = registry.get(AUISlot.TAG_NAME);
        var previousItem = registry.get(AUIItem.TAG_NAME);
        var document = TestDocumentFactory.createDocument();
        try {
            verifyIconScale(document);
        } finally {
            document.remove();
            registry.compute(AUISlot.TAG_NAME, (key, value) -> previousSlot);
            registry.compute(AUIItem.TAG_NAME, (key, value) -> previousItem);
        }
    }

    private void verifyIconScale(Document document) throws Exception {
        var rules = new HashMap<String, Map<String, CSS.Declaration>>();
        try (var stream = getClass().getResourceAsStream("/assets/apricityui/apricity/global.css")) {
            assertNotNull(stream);
            CSS.readCSS(new String(stream.readAllBytes(), StandardCharsets.UTF_8), rules, "global.css");
        }
        document.CSSCache.putAll(rules);
        document.rebuildSelectorIndex();
        var slot = new AUISlot(document);
        var item = new AUIItem(document);
        document.body.appendChild(slot);
        slot.appendChild(item);
        document.commitRenderState();
        var node = (RenderNode.ItemNode) item.createBodyRenderNodes().get(1);
        assertEquals(1.0, node.scaleSupplier().getAsDouble());

        slot.setAttribute("iconScale", "2");
        assertEquals(2.0, node.scaleSupplier().getAsDouble());
        document.body.getStyle().setProperty("--aui-slot-icon-scale", "0.75");
        document.commitRenderState();
        assertEquals(0.75, node.scaleSupplier().getAsDouble());
    }
}
