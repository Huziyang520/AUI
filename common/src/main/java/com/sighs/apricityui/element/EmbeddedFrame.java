package com.sighs.apricityui.element;

import com.sighs.apricityui.layout.Size;

/** A replaced element whose embedded document owns text selection and input. */
public interface EmbeddedFrame {
    Size getIntrinsicSize();

    boolean canEditText();

    void insertText(String text);
}
