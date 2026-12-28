package com.starfix.giveaway.mc;

import com.mojang.blaze3d.platform.NativeImage;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

/**
 * Circles and glows as small ready-made pictures, so each one costs a single draw
 * instead of hundreds of thin strips. Render thread only.
 */
final class Sprites {
    private Sprites() {}

    private static final int SIZE = 64, LIMIT = 900;
    private static final Map<Long, Identifier> CACHE = new HashMap<>();
    private static int counter;

    /** A circle or soft glow of radius r centred on x, y. */
    static void circle(GuiGraphicsExtractor g, double x, double y, double r, int color, boolean soft) {
        int alpha = Math.min(255, (color >>> 24) + 4) & 0xF8; // rounded, so fades reuse pictures
        if (alpha == 0 || r <= 0) return;
        Identifier id = get(alpha << 24 | (color & 0xF0F0F0), soft);
        if (id == null) return;
        g.pose().pushMatrix();
        g.pose().translate((float) (x - r), (float) (y - r));
        g.pose().scale((float) (r * 2 / SIZE), (float) (r * 2 / SIZE));
        g.blit(RenderPipelines.GUI_TEXTURED, id, 0, 0, 0, 0, SIZE, SIZE, SIZE, SIZE);
        g.pose().popMatrix();
    }

    private static Identifier get(int color, boolean soft) {
        long key = (color & 0xFFFFFFFFL) | (soft ? 1L << 32 : 0);
        Identifier id = CACHE.get(key);
        if (id != null) return id;
        var textures = Minecraft.getInstance().getTextureManager();
        if (CACHE.size() >= LIMIT) { // start over rather than grow forever
            CACHE.values().forEach(textures::release);
            CACHE.clear();
        }
        NativeImage image = new NativeImage(SIZE, SIZE, false);
        for (int py = 0; py < SIZE; py++) {
            for (int px = 0; px < SIZE; px++) {
                double dx = px + 0.5 - SIZE / 2.0, dy = py + 0.5 - SIZE / 2.0;
                double distance = Math.sqrt(dx * dx + dy * dy) / (SIZE / 2.0);
                double strength = soft
                    ? Math.pow(Math.max(0, 1 - distance), 1.6)
                    : Math.max(0, Math.min(1, (1 - distance) * SIZE / 2.0));
                int a = (int) ((color >>> 24) * strength);
                image.setPixel(px, py, a << 24 | (color & 0xFFFFFF));
            }
        }
        Identifier made = Identifier.fromNamespaceAndPath("starfix_giveaway", "sprite/" + counter++);
        textures.register(made, new DynamicTexture(() -> made.toString(), image));
        CACHE.put(key, made);
        return made;
    }
}
