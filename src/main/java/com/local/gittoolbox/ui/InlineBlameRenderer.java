package com.local.gittoolbox.ui;

import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.editor.EditorCustomElementRenderer;
import com.intellij.openapi.editor.Inlay;
import com.intellij.openapi.editor.colors.EditorColorsScheme;
import com.intellij.openapi.editor.colors.EditorFontType;
import org.jetbrains.annotations.NotNull;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;

/**
 * Paints inline blame text at the end of the caret line.
 */
public final class InlineBlameRenderer implements EditorCustomElementRenderer {
    private static final int LEFT_PADDING = 28;
    private static final int RIGHT_PADDING = 8;

    private final Editor editor;
    private final String text;
    private final Font font;
    private final Color color;

    public InlineBlameRenderer(Editor editor, String text) {
        this.editor = editor;
        this.text = text;
        EditorColorsScheme scheme = editor.getColorsScheme();
        Font base = scheme.getFont(EditorFontType.PLAIN);
        this.font = base.deriveFont(Font.ITALIC, Math.max(10f, base.getSize2D() - 1f));
        this.color = new Color(0x8C8C8C);
    }

    @Override
    public int calcWidthInPixels(@NotNull Inlay inlay) {
        FontMetrics metrics = editor.getContentComponent().getFontMetrics(font);
        return LEFT_PADDING + metrics.stringWidth(text) + RIGHT_PADDING;
    }

    @Override
    public void paint(@NotNull Inlay inlay, @NotNull Graphics g, @NotNull Rectangle targetRegion,
                      @NotNull com.intellij.openapi.editor.markup.TextAttributes textAttributes) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setFont(font);
            g2.setColor(color);
            FontMetrics metrics = g2.getFontMetrics();
            int x = targetRegion.x + LEFT_PADDING;
            int y = targetRegion.y + (targetRegion.height - metrics.getHeight()) / 2 + metrics.getAscent();
            g2.clipRect(targetRegion.x, targetRegion.y, targetRegion.width, targetRegion.height);
            g2.drawString(text, x, y);
        } finally {
            g2.dispose();
        }
    }
}
