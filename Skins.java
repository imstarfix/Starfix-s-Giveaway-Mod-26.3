package com.starfix.giveaway.mc;

import java.io.ByteArrayInputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

/** Downloads skins by name (from mc-heads.net) and draws the front of the character. */
final class Skins {
    private Skins() {}

    private record Skin(Identifier id, int height) {}

    private static final Map<String, Skin> CACHE = new HashMap<>();
    private static final HttpClient HTTP = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(10)).followRedirects(HttpClient.Redirect.NORMAL).build();
    private static int counter;

    /** Draws a 16x32 character whose feet are at (0, 0). Render thread only. */
    static void draw(GuiGraphicsExtractor g, String name) {
        draw(g, name, true);
    }

    /** Without the fine details, for very big crowds. */
    static void draw(GuiGraphicsExtractor g, String name, boolean detail) {
        String key = name.toLowerCase(Locale.ROOT);
        if (!CACHE.containsKey(key)) {
            CACHE.put(key, null);
            download(key);
        }
        Skin s = CACHE.get(key);
        if (s == null) {
            placeholder(g, key);
            return;
        }
        boolean modern = s.height == 64;
        if (detail) outline(g);
        part(g, s, -4, -32, 8, 8, 8, 8);      // head
        part(g, s, -4, -24, 20, 20, 8, 12);   // body
        part(g, s, -8, -24, 44, 20, 4, 12);   // right arm
        part(g, s, 4, -24, modern ? 36 : 44, modern ? 52 : 20, 4, 12);
        part(g, s, -4, -12, 4, 20, 4, 12);    // right leg
        part(g, s, 0, -12, modern ? 20 : 4, modern ? 52 : 20, 4, 12);
        part(g, s, -4, -32, 40, 8, 8, 8);     // hat
        if (modern && detail) { // jacket, sleeves and trousers layers
            part(g, s, -4, -24, 20, 36, 8, 12);
            part(g, s, -8, -24, 44, 36, 4, 12);
            part(g, s, 4, -24, 52, 52, 4, 12);
            part(g, s, -4, -12, 4, 36, 4, 12);
            part(g, s, 0, -12, 4, 52, 4, 12);
        }
        if (detail) shade(g);
    }

    private static void outline(GuiGraphicsExtractor g) {
        g.fill(-5, -33, 5, -23, 0xCC101018);
        g.fill(-9, -25, 9, -11, 0xCC101018);
        g.fill(-5, -13, 5, 1, 0xCC101018);
    }

    /** Light from the upper left, so the flat skin looks rounded. */
    private static void shade(GuiGraphicsExtractor g) {
        g.fill(2, -32, 4, -24, 0x33000000);
        g.fill(-4, -32, 4, -31, 0x22FFFFFF);
        g.fill(-4, -25, 4, -23, 0x33000000);
        g.fill(5, -24, 8, -12, 0x2A000000);
        g.fill(-8, -24, -7, -12, 0x22FFFFFF);
        g.fill(2, -12, 4, 0, 0x2A000000);
        g.fill(-4, -13, 4, -12, 0x44000000);
    }

    /** Draws just the face, 8x8, with its top left corner at (0, 0). */
    static void head(GuiGraphicsExtractor g, String name) {
        String key = name.toLowerCase(Locale.ROOT);
        Skin s = CACHE.get(key);
        if (s == null) {
            g.fill(0, 0, 8, 8, 0xFFD8A878);
            return;
        }
        part(g, s, 0, 0, 8, 8, 8, 8);
        part(g, s, 0, 0, 40, 8, 8, 8);
    }

    private static void part(GuiGraphicsExtractor g, Skin s, int x, int y, int u, int v, int w, int h) {
        g.blit(RenderPipelines.GUI_TEXTURED, s.id, x, y, u, v, w, h, 64, s.height);
    }

    private static void placeholder(GuiGraphicsExtractor g, String key) {
        int shirt = 0xFF000000 | (key.hashCode() & 0x7F7F7F) | 0x404040;
        outline(g);
        g.fill(-4, -32, 4, -24, 0xFFD8A878);
        g.fill(-4, -32, 4, -29, 0xFF4A3020);
        g.fill(-2, -28, -1, -27, 0xFF202030);
        g.fill(1, -28, 2, -27, 0xFF202030);
        g.fill(-8, -24, 8, -12, shirt);
        g.fill(-4, -12, 4, 0, 0xFF303050);
        g.fill(0, -10, 1, 0, 0xFF18182C);
        shade(g);
    }

    private static void download(String name) {
        if (name.startsWith(".")) return; // Bedrock names have no Java skin
        HttpRequest request = HttpRequest.newBuilder(URI.create("https://mc-heads.net/skin/" + name))
            .timeout(Duration.ofSeconds(15)).header("User-Agent", "StarfixGiveawayMod").build();
        HTTP.sendAsync(request, HttpResponse.BodyHandlers.ofByteArray()).thenAccept(response -> {
            if (response.statusCode() != 200) return;
            Minecraft client = Minecraft.getInstance();
            client.execute(() -> {
                try {
                    NativeImage image = NativeImage.read(new ByteArrayInputStream(response.body()));
                    if (image.getWidth() != 64) {
                        image.close();
                        return;
                    }
                    Identifier id = Identifier.fromNamespaceAndPath("starfix_giveaway", "skin/" + counter++);
                    client.getTextureManager().register(id,
                        new DynamicTexture(() -> id.toString(), image));
                    CACHE.put(name, new Skin(id, image.getHeight()));
                } catch (Exception e) {
                    System.err.println("Skin failed for " + name + ": " + e.getMessage());
                }
            });
        });
    }
}
