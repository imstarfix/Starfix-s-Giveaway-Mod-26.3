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

    public MenuScreen() {
        super(Component.literal("Starfix's Giveaway Mod"));
    }

    private int top() {
        return Math.max(20, height / 2 - 105);
    }

    @Override
    protected void init() {
        int x = width / 2 - 60, y = top();
        for (int i = 0; i < KEYS.length; i++) {
            String key = KEYS[i];
            EditBox field = new EditBox(font, x, y + i * 22, 180, 18, Component.literal(LABELS[i]));
            field.setMaxLength(200);
            field.setValue(GiveawayMod.setting(key, DEFAULTS[i]));
            field.setResponder(value -> GiveawayMod.SETTINGS.setProperty(key, value));
            addRenderableWidget(field);
        }
        y += 92;
        addRenderableWidget(Button.builder(gameLabel(), b -> {
            int next = (GiveawayMod.gameId() + 1) % Games.NAMES.length;
            GiveawayMod.SETTINGS.setProperty("game", String.valueOf(next));
            b.setMessage(gameLabel());
        }).bounds(width / 2 - 150, y, 300, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Open giveaway"), b -> {
            GiveawayMod.save();
            GiveawayMod.openEntries();
            onClose();
        }).bounds(width / 2 - 150, y + 24, 148, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Start game now"), b -> {
            GiveawayMod.save();
            GiveawayMod.draw(minecraft);
        }).bounds(width / 2 + 2, y + 24, 148, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Add 10 test players"), b -> {
            int from = GiveawayMod.ENTRIES.size();
            for (int i = from + 1; i <= from + 10; i++) {
                GiveawayMod.ENTRIES.chat("test:" + i, "Test" + i, "!join Test" + i, System.currentTimeMillis());
            }
        }).bounds(width / 2 - 150, y + 48, 148, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Cancel giveaway"), b -> GiveawayMod.cancel())
            .bounds(width / 2 + 2, y + 48, 148, 20).build());
    }

    private Component gameLabel() {
        return Component.literal("Game: " + Games.NAMES[GiveawayMod.gameId()]);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        int y = top();
        g.centeredText(font, title, width / 2, y - 14, 0xFFFFD43C);
        for (int i = 0; i < LABELS.length; i++) {
            g.text(font, LABELS[i], width / 2 - 170, y + i * 22 + 5, 0xFFDDDDDD);
        }
        String status = "Players: " + GiveawayMod.ENTRIES.size() + "  " + GiveawayMod.notice;
        if (GiveawayMod.twitch != null) status += "  |  Twitch: " + GiveawayMod.twitch.status();
        if (GiveawayMod.youtube != null) status += "  |  YouTube: " + GiveawayMod.youtube.status();
        g.centeredText(font, status, width / 2, y + 166, 0xFF55DDFF);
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
