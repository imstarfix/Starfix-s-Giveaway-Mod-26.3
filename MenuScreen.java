package com.starfix.giveaway.mc;

import com.starfix.giveaway.core.Games;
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
    private static final int PANEL_W = 380, PANEL_H = 236;

    private final Button[] games = new Button[Games.NAMES.length];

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
            int bx = i == 0 ? left() + 170 : left() + 170 + ((i - 1) % 2) * 101;
            int by = i == 0 ? top() + 40 : top() + 59 + ((i - 1) / 2) * 17;
            games[i] = addRenderableWidget(Button.builder(label(i), b -> {
                GiveawayMod.SETTINGS.setProperty("game", String.valueOf(id));
                for (int j = 0; j < games.length; j++) games[j].setMessage(label(j));
                Sfx.play("block.note_block.pling", 1.5f, 0.6f);
            }).bounds(bx, by, i == 0 ? 200 : 99, 16).build());
        }

        int by = top() + 170;
        addRenderableWidget(Button.builder(Component.literal("\u25B6 OPEN GIVEAWAY"), b -> {
            GiveawayMod.save();
            GiveawayMod.openEntries();
            Sfx.play("entity.player.levelup", 1f, 0.8f);
            onClose();
        }).bounds(left() + 10, by, 179, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Start game now"), b -> {
            GiveawayMod.save();
            GiveawayMod.draw(minecraft);
        }).bounds(left() + 191, by, 179, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Add 10 test players"), b -> {
            int from = GiveawayMod.ENTRIES.size();
            for (int i = from + 1; i <= from + 10; i++) {
                GiveawayMod.ENTRIES.chat("test:" + i, "Test" + i, "!join Test" + i, System.currentTimeMillis());
            }
            Sfx.play("entity.experience_orb.pickup", 1f, 0.8f);
        }).bounds(left() + 10, by + 22, 179, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Cancel giveaway"), b -> GiveawayMod.cancel())
            .bounds(left() + 191, by + 22, 179, 20).build());
    }

    private Component label(int i) {
        String name = Games.NAMES[i];
        return Component.literal(GiveawayMod.gameId() == i ? "\u00A7a\u00A7l\u2714 " + name : name);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        int x = left(), y = top();
        long ms = System.currentTimeMillis();
        g.fillGradient(0, 0, width, height, 0xB0200A40, 0xD0050210);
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
        g.fill(x, y, x + PANEL_W, y + PANEL_H, 0xF0171026);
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
        g.centeredText(font, status, width / 2, y + 220, 0xFF88FF99);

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
