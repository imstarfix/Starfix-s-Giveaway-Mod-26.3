package com.starfix.giveaway.mc;

import com.starfix.giveaway.core.Game;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Draws the shapes a game describes. */
final class Painter {
    private Painter() {}

    static void label(GuiGraphicsExtractor g, Font font, String s, double x, double y, double size, int color) {
        g.pose().pushMatrix();
        g.pose().translate((float) x, (float) y);
        g.pose().scale((float) size, (float) size);
        g.centeredText(font, s, 0, -4, color);
        g.pose().popMatrix();
    }

    static void draw(GuiGraphicsExtractor g, Font font, List<Game.Shape> shapes) {
        for (Game.Shape s : shapes) {
            switch (s.kind()) {
                case RECT -> rect(g, s);
                case DISC -> Sprites.circle(g, s.x(), s.y(), s.w(), s.color(), false);
                case GLOW -> Sprites.circle(g, s.x(), s.y(), s.w(), s.color(), true);
                case TEXT -> label(g, font, s.text(), s.x(), s.y(), s.w(), s.color());
            }
        }
    }

    /** Moving things sit between pixels, so they glide instead of stepping. */
    private static void rect(GuiGraphicsExtractor g, Game.Shape s) {
        int x = (int) Math.floor(s.x()), y = (int) Math.floor(s.y());
        int w = (int) Math.round(s.w()), h = (int) Math.round(s.h());
        if (x == s.x() && y == s.y() || w <= 0 || h <= 0) {
            g.fill(x, y, x + w, y + h, s.color());
            return;
        }
        g.pose().pushMatrix();
        g.pose().translate((float) s.x(), (float) s.y());
        g.fill(0, 0, w, h, s.color());
        g.pose().popMatrix();
    }

    /** A glossy game button, painted over the plain vanilla one. */
    static void button(GuiGraphicsExtractor g, Font font, String s, int x, int y, int w, int h,
                       int top, int bottom, boolean hover, boolean picked) {
        int border = picked ? 0xFFFFE060 : hover ? 0xFFFFFFFF : 0xFF120820;
        g.fill(x, y + 1, x + w, y + h - 1, border);
        g.fill(x + 1, y, x + w - 1, y + h, border);
        g.fillGradient(x + 1, y + 1, x + w - 1, y + h - 1, top, bottom);
        g.fill(x + 2, y + 1, x + w - 2, y + h / 2, hover ? 0x40FFFFFF : 0x22FFFFFF); // shine
        g.fill(x + 1, y + h - 3, x + w - 1, y + h - 1, 0x40000000);
        double size = Math.min(1, (w - 8) / (double) Math.max(1, font.width(s)));
        label(g, font, s, x + w / 2.0, y + h / 2.0 + (hover ? -0.5 : 0.5), size, 0xFFFFFFFF);
    }

    /** A framed card: drop shadow, coloured border and a gradient body. */
    static void card(GuiGraphicsExtractor g, int x1, int y1, int x2, int y2, int border) {
        g.fill(x1 + 3, y1 + 3, x2 + 3, y2 + 3, 0x66000000);
        g.fill(x1 + 1, y1, x2 - 1, y2, border);
        g.fill(x1, y1 + 1, x2, y2 - 1, border);
        g.fillGradient(x1 + 2, y1 + 2, x2 - 2, y2 - 2, 0xF0281850, 0xF00C0818);
        g.fill(x1 + 3, y1 + 3, x2 - 3, y1 + 4, 0x44FFFFFF);
    }
}
