package com.sighs.apricityui.render;

import com.sighs.apricityui.init.Element;
import com.sighs.apricityui.layout.Position;
import com.sighs.apricityui.webapi.TestDocumentFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FloatingItemTest {
    @Test
    void combinesIconScaleWithItemAndAncestorTransformsOnlyOnce() {
        var document = TestDocumentFactory.createDocument();
        var slot = new Element(document, "slot");
        var item = new Element(document, "item");
        document.body.appendChild(slot);
        slot.appendChild(item);
        slot.setAttribute("style", "transform: translate(70px, 50px) scale(2)");
        item.setAttribute("style", "transform: rotate(30deg) scale(0.75)");
        document.commitRenderState();
        assertEquals(3, FloatingItem.sourceScale(item, 2), 0.0001);
    }

    @ParameterizedTest
    @CsvSource({"1,1,0", "0.5,2,0", "2,0.75,-8", "0.375,1.5,-8"})
    void keepsTheVanillaCenterAndDecorationOffset(double viewport, double icon, int offset) {
        var document = TestDocumentFactory.createDocument();
        document.setViewportTransform(viewport, viewport, 3, 7);
        var node = FloatingItem.inDocument(document, new Object(), 92, 42, icon, "0", offset);
        Position center = document.documentToScreenPosition(
                new Position(node.xSupplier().getAsDouble() + 8, node.ySupplier().getAsDouble() + 8));
        assertEquals(100, center.x, 0.0001);
        assertEquals(50, center.y, 0.0001);
        assertEquals(icon, node.scaleSupplier().getAsDouble());
        assertEquals("0", node.overlayTextSupplier().get());
        assertEquals(offset, node.decorationOffsetYSupplier().getAsDouble() * icon * viewport, 0.0001);

        var gui = FloatingItem.inGui(document, new Object(), 92, 42, icon, "0", offset);
        assertEquals(center.x, gui.xSupplier().getAsDouble() + 8, 0.0001);
        assertEquals(center.y, gui.ySupplier().getAsDouble() + 8, 0.0001);
        assertEquals(viewport * icon, gui.scaleSupplier().getAsDouble(), 0.0001);
        assertEquals(offset, gui.decorationOffsetYSupplier().getAsDouble() * gui.scaleSupplier().getAsDouble(), 0.0001);
    }
}
