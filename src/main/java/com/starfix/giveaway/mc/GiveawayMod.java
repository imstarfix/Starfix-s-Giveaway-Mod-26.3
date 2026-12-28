package com.starfix.giveaway.mc;

import com.starfix.giveaway.chat.ChatSource;
import com.starfix.giveaway.chat.TwitchChat;
import com.starfix.giveaway.chat.YouTubeChat;
import com.starfix.giveaway.core.Entries;
import com.starfix.giveaway.core.Game;
import com.starfix.giveaway.core.Games;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Properties;
import java.util.Random;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public class GiveawayMod implements ClientModInitializer {
    static final Entries ENTRIES = new Entries();
    static final Properties SETTINGS = new Properties();
    static long deadline;
    static String notice = "";
    static boolean open;
    static ChatSource twitch, youtube;
    private static boolean openMenu;
    private static long lastBeep;

    @Override
    public void onInitializeClient() {
        load();
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) ->
            dispatcher.register(ClientCommands.literal("gw").executes(c -> {
                openMenu = true; // opened on the next tick, after the chat screen has closed
                return 1;
            })));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (openMenu) {
                openMenu = false;
                client.gui.setScreen(new MenuScreen());
            }
            if (open) {
                long left = deadline - System.currentTimeMillis();
                if (left <= 0) draw(client);
                else if (left <= 5000 && left / 1000 != lastBeep) {
                    lastBeep = left / 1000;
                    Sfx.play("block.note_block.pling", 1f, 0.6f);
                }
            }
        });
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("starfix_giveaway", "panel"), (context, tick) -> panel(context));
    }

    static String setting(String key, String fallback) {
        return SETTINGS.getProperty(key, fallback);
    }

    static int number(String key, int fallback) {
        try {
            return Integer.parseInt(setting(key, "").trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("starfix-giveaway.properties");
    }

    private static void load() {
        try (Reader r = Files.newBufferedReader(file())) {
            SETTINGS.load(r);
        } catch (IOException ignored) {
            // first launch
        }
    }

    static void save() {
        try (Writer w = Files.newBufferedWriter(file())) {
            SETTINGS.store(w, "Starfix's Giveaway Mod");
        } catch (IOException e) {
            System.err.println("Could not save giveaway settings: " + e.getMessage());
        }
    }

    static void openEntries() {
        stopChats();
        ENTRIES.clear();
        open = true;
        deadline = System.currentTimeMillis() + Math.max(10, number("seconds", 60)) * 1000L;
        Minecraft client = Minecraft.getInstance();
        notice = "";
        ChatSource.Listener listener = (viewer, name, text) -> client.execute(() -> {
            if (open && ENTRIES.chat(viewer, name, text, System.currentTimeMillis())) {
                Sfx.play("entity.experience_orb.pickup", 1.2f, 0.5f);
            }
        });
        if (!setting("twitch", "").isBlank()) {
            twitch = new TwitchChat(setting("twitch", ""), listener);
            twitch.start();
        }
        if (!setting("youtube", "").isBlank()) {
            youtube = new YouTubeChat(setting("youtube", ""), listener);
            youtube.start();
        }
    }

    static void stopChats() {
        if (twitch != null) twitch.stop();
        if (youtube != null) youtube.stop();
        twitch = youtube = null;
    }

    static void cancel() {
        open = false;
        stopChats();
        ENTRIES.clear();
    }

    /** Closes entries and plays the game. Running it again with the same players is a reroll. */
    static void draw(Minecraft client) {
        open = false;
        stopChats();
        List<String> names = ENTRIES.names();
        if (names.isEmpty()) {
            notice = "Nobody joined.";
            client.gui.setScreen(new MenuScreen());
            return;
        }
        Game game = Games.create(number("game", 0), names, new Random());
        notice = "";
        client.gui.setScreen(new GameScreen(game, setting("prize", "")));
    }

    private static void panel(GuiGraphicsExtractor g) {
        Minecraft client = Minecraft.getInstance();
        if (!open || client.gui.screen() instanceof GameScreen) return;
        var font = client.font;
        long now = System.currentTimeMillis();
        long left = Math.max(0, (deadline - now + 999) / 1000);
        List<Entries.Entry> list = ENTRIES.list();
        int shown = Math.min(6, list.size());

        int glow = (now / 500) % 2 == 0 ? 0xFF55DDFF : 0xFFB060FF;
        Painter.card(g, 2, 2, 178, 82 + shown * 10, glow);
        g.text(font, "GIVEAWAY", 8, 8, 0xFF55DDFF);
        String count = String.valueOf(list.size());
        g.text(font, count, 170 - font.width(count), 8, 0xFFAAAAAA);
        g.pose().pushMatrix();
        g.pose().translate(8, 20);
        g.pose().scale(2, 2);
        g.text(font, left / 60 + ":" + String.format("%02d", left % 60), 0, 0, 0xFFFFFFFF);
        g.pose().popMatrix();
        g.text(font, "Type in chat", 68, 20, 0xFFCCCCCC);
        g.text(font, "!join <username>", 68, 30, 0xFF55DDFF);
        g.text(font, "Prize: " + setting("prize", ""), 8, 42, 0xFFFFDD55);
        g.text(font, "Game: " + Games.NAMES[gameId()], 8, 52, 0xFFFFFFFF);
        double total = Math.max(10, number("seconds", 60)) * 1000.0;
        g.fill(8, 63, 170, 65, 0xFF333344);
        g.fillGradient(8, 63, 8 + (int) (162 * Math.max(0, deadline - now) / total), 66, left <= 5 ? 0xFFFF4050 : 0xFF55FFC0, left <= 5 ? 0xFFFF9020 : 0xFF3090FF);
        for (int i = 0; i < shown; i++) {
            Entries.Entry e = list.get(list.size() - 1 - i);
            long ago = (now - e.at()) / 1000;
            String age = ago < 3 ? "now" : ago < 60 ? ago + "s" : ago / 60 + "m";
            g.pose().pushMatrix();
            g.pose().translate(8, 70 + i * 10);
            Skins.head(g, e.name());
            g.pose().popMatrix();
            g.text(font, e.name(), 19, 70 + i * 10, i == 0 && ago < 3 ? 0xFF55FF99 : 0xFFFFFFFF);
            g.text(font, age, 170 - font.width(age), 70 + i * 10, 0xFF888888);
        }
        if (list.size() > shown) {
            String more = "+" + (list.size() - shown) + " more";
            g.text(font, more, 170 - font.width(more), 70 + shown * 10, 0xFF888888);
        }
    }

    static int gameId() {
        int id = number("game", 0);
        return id >= 0 && id < Games.NAMES.length ? id : 0;
    }
}
