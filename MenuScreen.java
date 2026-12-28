package com.starfix.giveaway.mc;

import com.starfix.giveaway.core.Games;
import com.starfix.giveaway.core.Scenery;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** The /gw control panel. */
public class MenuScreen extends Screen {
    private static final String[] KEYS = {"prize", "seconds", "twitch", "youtube"};
    private static final String[] LABELS = {"Prize", "Join time (seconds)", "Twitch channel", "YouTube live link"};
    private static final String[] DEFAULTS = {"$100M", "60", "", ""};
    private static final int PANEL_W = 472, PANEL_H = 262;

    private final Button[] games = new Button[Games.NAMES.length];
    private final java.util.List<Button> actions = new java.util.ArrayList<>();

    public MenuScreen() {
        super(Component.literal("Starfix's Giveaway Mod"));
    }

    private int left() {
        return (width - PANEL_W) / 2;
    }

    private int top() {
        return Math.max(2, (height - PANEL_H) / 2);
    }

    @Override
    protected void init() {
        int x = left() + 10, y = top() + 40;
        for (int i = 0; i < KEYS.length; i++) {
            String key = KEYS[i];
            EditBox field = new EditBox(font, x, y + i * 30, 150, 16, Component.literal(LABELS[i]));
            field.setMaxLength(200);
            field.setValue(GiveawayMod.setting(key, DEFAULTS[i]));
            field.setResponder(value -> GiveawayMod.SETTINGS.setProperty(key, value));
            addRenderableWidget(field);
        }

        for (int i = 0; i < Games.NAMES.length; i++) {
            int id = i;
            int bx = i == 0 ? left() + 170 : left() + 170 + ((i - 1) % 3) * 98;
            int by = i == 0 ? top() + 40 : top() + 58 + ((i - 1) / 3) * 16;
            games[i] = addRenderableWidget(Button.builder(label(i), b -> {
                GiveawayMod.SETTINGS.setProperty("game", String.valueOf(id));
                for (int j = 0; j < games.length; j++) games[j].setMessage(label(j));
                Sfx.play("block.note_block.pling", 1.5f, 0.6f);
            }).bounds(bx, by, i == 0 ? 292 : 96, 15).build());
        }

        int by = top() + 190;
        actions.clear();
        addAction(Button.builder(Component.literal("\u25B6 OPEN GIVEAWAY"), b -> {
            GiveawayMod.save();
            GiveawayMod.openEntries();
            Sfx.play("entity.player.levelup", 1f, 0.8f);
            onClose();
        }).bounds(left() + 10, by, 221, 20).build());
        addAction(Button.builder(Component.literal("Start game now"), b -> {
            GiveawayMod.save();
            GiveawayMod.draw(minecraft);
        }).bounds(left() + 241, by, 221, 20).build());
        addAction(Button.builder(Component.literal("Add 10 test players"), b -> {
            int from = GiveawayMod.ENTRIES.size();
            for (int i = from + 1; i <= from + 10; i++) {
                GiveawayMod.ENTRIES.chat("test:" + i, "Test" + i, "!join Test" + i, System.currentTimeMillis());
            }
            Sfx.play("entity.experience_orb.pickup", 1f, 0.8f);
        }).bounds(left() + 10, by + 22, 221, 20).build());
        addAction(Button.builder(Component.literal("Cancel giveaway"), b -> GiveawayMod.cancel())
            .bounds(left() + 241, by + 22, 221, 20).build());
    }

    private void addAction(Button button) {
        actions.add(addRenderableWidget(button));
    }

    private Component label(int i) {
        String name = Games.NAMES[i];
        return Component.literal(GiveawayMod.gameId() == i ? "\u00A7a\u00A7l\u2714 " + name : name);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        int x = left(), y = top();
        long ms = System.currentTimeMillis();
        int theme = GiveawayMod.gameId() == 0 ? 1 + (int) (ms / 2500 % (Games.NAMES.length - 1)) : GiveawayMod.gameId();
        float zoom = Math.max(width / 640f, height / 360f);
        g.fillGradient(0, 0, width, height, Scenery.top(theme), Scenery.bottom(theme));
        g.pose().pushMatrix();
        g.pose().translate((width - 640 * zoom) / 2, (height - 360 * zoom) / 2);
        g.pose().scale(zoom, zoom);
        java.util.List<com.starfix.giveaway.core.Game.Shape> map = new java.util.ArrayList<>();
        Scenery.draw(theme, ms % 600000 / 1000.0, map);
        Scenery.overlay(theme, ms % 600000 / 1000.0, map);
        Painter.draw(g, font, map);
        g.pose().popMatrix();
        g.fill(0, 0, width, height, 0x55080414);
        for (int i = 0; i < 70; i++) { // confetti drifting down behind the panel
            int cx = (i * 97) % Math.max(1, width);
            int cy = (int) ((i * 53 + ms / (18 + i % 7 * 4)) % Math.max(1, height));
            g.fill(cx, cy, cx + 3, cy + 3, rainbow(i / 14.0f));
        }
        float hue = (ms % 4000) / 4000f;
        for (int i = 0; i < PANEL_W + 8; i += 4) { // moving rainbow border
            int color = rainbow(hue + i / 300f);
            g.fill(x - 4 + i, y - 4, x + i, y - 1, color);
            g.fill(x - 4 + i, y + PANEL_H + 1, x + i, y + PANEL_H + 4, color);
        }
        for (int i = 0; i < PANEL_H + 2; i += 4) {
            int color = rainbow(hue + i / 300f);
            g.fill(x - 4, y - 1 + i, x - 1, y + 3 + i, color);
            g.fill(x + PANEL_W + 1, y - 1 + i, x + PANEL_W + 4, y + 3 + i, color);
        }
        g.fillGradient(x, y, x + PANEL_W, y + PANEL_H, 0xEE241640, 0xEE0C0818);
        g.fill(x + 164, y + 30, x + 165, y + 186, 0x55B080FF);
        g.fill(x + 8, y + 186, x + PANEL_W - 8, y + 187, 0x55B080FF);
        g.fillGradient(x, y, x + PANEL_W, y + 26, 0xFF7B45D8, 0xFF3A1C70);
        for (int i = 0; i < 14; i++) { // twinkling stars in the header
            int sx = x + 6 + (i * 71) % (PANEL_W - 12), sy = y + 4 + (i * 13) % 18;
            if ((ms / 300 + i) % 3 == 0) g.fill(sx, sy, sx + 2, sy + 2, 0xFFFFE070);
        }
        g.centeredText(font, "\u00A7l\u2605 STARFIX'S GIVEAWAY MOD \u2605", width / 2, y + 9, 0xFFFFD43C);
        for (int i = 0; i < LABELS.length; i++) {
            g.text(font, LABELS[i], x + 10, y + 30 + i * 30, 0xFF55DDFF);
        }
        g.text(font, "Pick a game", x + 170, y + 30, 0xFF55DDFF);

        String status = "Players: " + GiveawayMod.ENTRIES.size() + "  " + GiveawayMod.notice;
        if (GiveawayMod.twitch != null) status += "  |  Twitch: " + GiveawayMod.twitch.status();
        if (GiveawayMod.youtube != null) status += "  |  YouTube: " + GiveawayMod.youtube.status();
        g.centeredText(font, status, width / 2, y + 242, 0xFF88FF99);

        for (Button b : games) { // glow around the chosen game
            if (b != games[GiveawayMod.gameId()]) continue;
            g.fill(b.getX() - 2, b.getY() - 2, b.getX() + b.getWidth() + 2, b.getY() + b.getHeight() + 2, rainbow(hue * 3));
        }

        // newest players, with their faces, under the text fields
        var joined = GiveawayMod.ENTRIES.list();
        for (int i = 0; i < Math.min(8, joined.size()); i++) {
            String name = joined.get(joined.size() - 1 - i).name();
            {
                g.pose().pushMatrix();
                g.pose().translate(x + 10 + i * 19, y + 156);
                g.pose().scale(1.4f, 1.4f);
                Skins.head(g, name);
                g.pose().popMatrix();
            }
        }

        super.extractRenderState(g, mouseX, mouseY, delta);
        skinButtons(g, mouseX, mouseY, hue);
    }

    /** The vanilla buttons still take the clicks; this paints our own look on top of them. */
    private void skinButtons(GuiGraphicsExtractor g, int mouseX, int mouseY, float hue) {
        for (int i = 0; i < games.length; i++) {
            boolean picked = GiveawayMod.gameId() == i;
            int color = rainbow(i / 23f);
            paint(g, games[i], (picked ? "\u2714 " : "") + Games.NAMES[i], picked ? 0xFF38C860 : blend(color, 0.55),
                picked ? 0xFF137038 : blend(color, 0.25), mouseX, mouseY, picked);
        }
        int[][] colors = {{0xFF40D070, 0xFF147840}, {0xFF4098FF, 0xFF1848A8}, {0xFF9860E0, 0xFF482080}, {0xFFE05068, 0xFF801830}};
        for (int i = 0; i < actions.size(); i++) {
            Button b = actions.get(i);
            paint(g, b, b.getMessage().getString(), colors[i][0], colors[i][1], mouseX, mouseY, false);
        }
    }

    private void paint(GuiGraphicsExtractor g, Button b, String text, int top, int bottom, int mouseX, int mouseY, boolean picked) {
        boolean hover = mouseX >= b.getX() && mouseX < b.getX() + b.getWidth()
            && mouseY >= b.getY() && mouseY < b.getY() + b.getHeight();
        Painter.button(g, font, text, b.getX(), b.getY(), b.getWidth(), b.getHeight(), top, bottom, hover, picked);
    }

    private static int blend(int color, double k) {
        int r = (int) ((color >> 16 & 255) * k), gr = (int) ((color >> 8 & 255) * k), b = (int) ((color & 255) * k);
        return 0xFF000000 | r << 16 | gr << 8 | b;
    }

    private static int rainbow(float hue) {
        hue -= (float) Math.floor(hue);
        return java.awt.Color.HSBtoRGB(hue, 0.65f, 1f) | 0xFF000000;
    }

    @Override
    public void removed() {
        GiveawayMod.save();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
