package com.starfix.giveaway.mc;

import com.starfix.giveaway.core.Actor;
import com.starfix.giveaway.core.Game;
import com.starfix.giveaway.core.Scenery;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Full screen show. Esc closes it. */
public class GameScreen extends Screen {
    private final Game game;
    private final String prize;
    private long last = System.nanoTime();
    private boolean announced;
    private double zoom = 1, focusX = Game.W / 2.0, focusY = Game.H / 2.0;

    public GameScreen(Game game, String prize) {
        super(Component.literal(game.title));
        this.game = game;
        this.prize = prize;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        long now = System.nanoTime();
        double frame = Math.min(0.25, (now - last) / 1e9);
        double left = frame;
        last = now;
        for (; left > 0; left -= 1 / 60.0) game.update(Math.min(left, 1 / 60.0));
        // at most a few sounds per frame so big rounds don't get deafening
        for (int i = 0; i < Math.min(4, game.sounds.size()); i++) {
            Game.Sound s = game.sounds.get(i);
            Sfx.play(s.id(), s.pitch(), s.volume());
        }
        game.sounds.clear();

        g.fillGradient(0, 0, width, height, Scenery.top(game.theme), Scenery.bottom(game.theme));

        int side = Math.max(84, Math.min(150, width / 5));
        float k = Math.min((width - side) / (float) Game.W, height / (float) Game.H);
        float ox = side + (width - side - Game.W * k) / 2, oy = (height - Game.H * k) / 2;
        g.pose().pushMatrix();
        g.pose().translate(ox, oy);
        g.pose().scale(k, k);
        g.pose().pushMatrix();
        g.pose().translate((float) game.shakeX(), (float) game.shakeY());
        boolean duel = camera(frame);
        g.pose().translate((float) focusX, (float) focusY);
        g.pose().scale((float) zoom, (float) zoom);
        g.pose().translate((float) -focusX, (float) -focusY);

        List<Game.Shape> shapes = new ArrayList<>();
        Scenery.draw(game.theme, game.clock(), shapes);
        Scenery.light(game.theme, game.clock(), shapes);
        game.background(shapes);
        List<Actor> alive = game.alive();
        if (duel) { // a spotlight on each of the last two
            for (Actor a : alive) {
                shapes.add(new Game.Shape(Game.Kind.GLOW, a.x, a.y - 14, 62, 62, 0x88FFF2B0, null));
            }
        }
        draw(g, shapes);

        List<Actor> sorted = new ArrayList<>(alive);
        sorted.sort((a, b) -> Double.compare(a.y, b.y));
        float scale = (float) game.actorScale() * 1.1f;
        for (Actor a : sorted) {
            if (a.y > Game.H + 30 || a.y < -10) continue; // off the stage
            float big = (float) (scale * a.size);
            boolean walking = Math.abs(a.tx - a.x) + Math.abs(a.ty - a.y) > 1 || game.theme == 2 ;
            double phase = game.clock() * (walking ? 14 : 3) + (a.name.hashCode() & 63);
            float hop = (float) (walking ? Math.abs(Math.sin(phase)) * 4 : Math.max(0, Math.sin(phase)) * 1.2);
            g.pose().pushMatrix(); // soft round shadow, squashed flat
            g.pose().translate((float) a.x, (float) a.y);
            g.pose().scale(1, 0.35f);
            Sprites.circle(g, 0, 0, 13 * big, 0xB0000000, true);
            g.pose().popMatrix();
            g.pose().pushMatrix();
            g.pose().translate((float) a.x, (float) a.y - hop * big);
            g.pose().rotate(walking ? (float) Math.sin(phase) * 0.1f : 0);
            g.pose().scale(big, big);
            Skins.draw(g, a.name, alive.size() <= 60);
            g.pose().popMatrix();
            if (alive.size() <= 24) {
                int half = (int) (font.width(a.name) * 0.375) + 3, ny = (int) (a.y - 33 * big - 8);
                g.fill((int) a.x - half, ny - 5, (int) a.x + half, ny + 5, 0x99101018);
                label(g, a.name, a.x, ny, 0.75, 0xFFFFFFFF);
            }
        }

        for (Game.Flyer f : game.flyers) {
            g.pose().pushMatrix();
            g.pose().translate((float) f.x, (float) f.y);
            g.pose().rotate((float) f.angle);
            g.pose().scale(scale, scale);
            g.pose().translate(0, 16);
            Skins.draw(g, f.name);
            g.pose().popMatrix();
        }

        shapes.clear();
        game.foreground(shapes);
        Scenery.overlay(game.theme, game.clock(), shapes);
        if (game.winner == null) game.effects(shapes);
        draw(g, shapes);
        g.pose().popMatrix(); // end of screen shake

        Painter.card(g, 134, 2, 506, 54, 0xFFFFD43C);
        for (int side2 = 0; side2 < 2; side2++) { // ribbon ends
            int x = side2 == 0 ? 120 : 506;
            g.fill(x, 14, x + 14, 40, 0xFFC02848);
            g.fill(x + (side2 == 0 ? 0 : 9), 23, x + (side2 == 0 ? 5 : 14), 31, 0xFF7A1830);
        }
        label(g, "\u00A7l" + game.title, Game.W / 2.0, 15, 2, 0xFFFFD43C);
        label(g, game.hint, Game.W / 2.0, 31, 1, 0xFFFFFFFF);
        label(g, "Prize: " + prize + "   \u2022   " + alive.size() + " left", Game.W / 2.0, 42, 0.9, 0xFF55FFC0);
        int bar = (int) (360 * alive.size() / (double) game.actors.size());
        g.fill(140, 49, 500, 51, 0xFF302048);
        g.fillGradient(140, 49, 140 + bar, 51, 0xFF55FFC0, 0xFF3090FF);
        if (!game.status.isEmpty()) {
            int half = (int) (font.width(game.status) * 0.6) + 10;
            g.fill(320 - half, 344, 320 + half, 359, 0xB0101018);
            label(g, game.status, Game.W / 2.0, 352, 1.2, 0xFFFFFFFF);
        }

        int count = game.countdown();
        if (count >= 0) {
            double part = game.clock() % 1, pulse = 1 - part;
            if (count > 0) { // title card while the countdown runs
                double slide = Math.min(1, game.clock() * 2.5);
                int shift = (int) ((1 - slide * (2 - slide)) * 640);
                g.fill(0, 118, Game.W, 252, 0xA0000000);
                g.fill(-shift, 122, Game.W - shift, 124, 0xFFFFD43C);
                g.fill(shift, 246, Game.W + shift, 248, 0xFFFFD43C);
                label(g, "\u00A7l" + game.title, 320 - shift, 142, 3, 0xFFFFFFFF);
            }
            for (int i = 0; i < 24; i++) {
                double a = i * Math.PI / 12 + game.clock() * 2, r = 36 + part * 30;
                int px = (int) (320 + Math.cos(a) * r), py = (int) (202 + Math.sin(a) * r);
                g.fill(px - 2, py - 2, px + 2, py + 2, (int) (255 * pulse) << 24 | 0xFFD43C);
            }
            label(g, count == 0 ? "\u00A7lGO!" : "\u00A7l" + count, 320, 202, 5 + pulse * 3,
                count == 0 ? 0xFF55FF77 : 0xFFFFD43C);
        }

        double fade = 1 - game.clock() * 2.5;
        if (fade > 0) g.fill(0, 0, Game.W, Game.H, (int) (fade * 255) << 24);

        if (game.winner != null) {
            winner(g);
            shapes.clear();
            game.effects(shapes);
            draw(g, shapes);
        }
        g.pose().popMatrix();

        // keep anything that left the stage out of the borders, then the list of who is out
        g.fill(side, 0, width, (int) oy, Scenery.top(game.theme));
        g.fill(side, (int) Math.ceil(oy + Game.H * k), width, height, Scenery.bottom(game.theme));
        sidebar(g, side);
    }

    /** Moves in gently on the final two, and back out again afterwards. */
    private boolean camera(double seconds) {
        List<Actor> alive = game.alive();
        boolean duel = game.winner == null && alive.size() == 2 && game.actors.size() > 2;
        double wantedZoom = 1, x = Game.W / 2.0, y = Game.H / 2.0;
        if (duel) {
            Actor a = alive.get(0), b = alive.get(1);
            wantedZoom = 1.14;
            x = (a.x + b.x) / 2;
            y = Math.max(0, Math.min(Game.H, (a.y + b.y) / 2));
        }
        double ease = 1 - Math.exp(-seconds * 3);
        zoom += (wantedZoom - zoom) * ease;
        focusX += (x - focusX) * ease;
        focusY += (y - focusY) * ease;
        return duel;
    }

    private void sidebar(GuiGraphicsExtractor g, int w) {
        g.fillGradient(0, 0, w, height, 0xFF2A1250, 0xFF0C0818);
        g.fill(w - 2, 0, w, height, 0xFFFFD43C);
        g.fill(4, 4, w - 6, 30, 0x66000000);
        g.centeredText(font, "\u00A7lELIMINATED", w / 2, 8, 0xFFFF5070);
        g.centeredText(font, game.out.size() + " out  |  " + game.alive().size() + " left", w / 2, 19, 0xFFBBBBCC);

        int rows = Math.max(1, (height - 50) / 13);
        int shown = Math.min(rows, game.out.size());
        for (int i = 0; i < shown; i++) {
            int place = game.out.size() - i; // newest at the top
            String name = game.out.get(place - 1);
            int y = 35 + i * 13;
            g.fill(4, y, w - 6, y + 12, i == 0 ? 0x99C02040 : i % 2 == 0 ? 0x33FFFFFF : 0x1AFFFFFF);
            g.pose().pushMatrix();
            g.pose().translate(6, y + 2);
            Skins.head(g, name);
            g.pose().popMatrix();
            String label = name;
            while (label.length() > 1 && font.width(label) > w - 26) label = label.substring(0, label.length() - 1);
            g.text(font, label, 18, y + 2, i == 0 ? 0xFFFFFFFF : 0xFFAAAAB8);
        }
        if (game.out.isEmpty()) g.centeredText(font, "nobody yet", w / 2, 40, 0xFF777788);
        if (game.out.size() > shown) {
            g.centeredText(font, "+" + (game.out.size() - shown) + " more", w / 2, height - 12, 0xFF888899);
        }
    }

    private void winner(GuiGraphicsExtractor g) {
        double age = game.winAge();
        float pop = (float) Math.min(1, age * 3);
        pop += (float) (Math.sin(Math.min(1, age * 2) * Math.PI) * 0.15);
        g.fill(0, 0, Game.W, Game.H, 0x99000000);
        g.pose().pushMatrix();
        g.pose().translate(320, 190);
        g.pose().scale(pop, pop);
        Painter.card(g, -156, -116, 156, 116, 0xFFFFD43C);
        for (int i = 0; i < 26; i++) { // chasing lights around the frame
            int c = (i + (int) (game.clock() * 8)) % 3 == 0 ? 0xFFFFFFFF : 0xFF806018;
            g.fill(-151 + i * 12, -113, -148 + i * 12, -110, c);
            g.fill(-151 + i * 12, 110, -148 + i * 12, 113, c);
        }
        g.pose().pushMatrix(); // spinning rays behind the champion
        g.pose().translate(0, -5);
        g.pose().rotate((float) game.clock() * 0.6f);
        for (int i = 0; i < 12; i++) {
            g.pose().rotate((float) (Math.PI / 6));
            g.fill(-3, 18, 3, 52, 0x44FFD43C);
            g.fill(-6, 52, 6, 66, 0x22FFD43C);
        }
        g.pose().popMatrix();
        Sprites.circle(g, 0, -10, 105 + Math.sin(game.clock() * 4) * 8, 0x90FFD860, true);
        label(g, "WINNER", 0, -90, 3, 0xFFFFD43C);
        g.fillGradient(-42, 40, 42, 50, 0xFFFFE070, 0xFFB07810); // podium
        g.fill(-30, 38, 30, 40, 0xFFFFF0A0);
        int up = (int) (Math.abs(Math.sin(game.clock() * 5)) * 12);
        g.fill(-13, -68 - up, 13, -62 - up, 0xFFFFC820); // crown
        for (int i = -1; i <= 1; i++) {
            g.fill(i * 10 - 3, -74 - up, i * 10 + 3, -68 - up, 0xFFFFC820);
            g.fill(i * 10 - 1, -66 - up, i * 10 + 1, -64 - up, 0xFFFF3050);
        }
        g.pose().pushMatrix();
        g.pose().translate(0, 38 - (float) Math.abs(Math.sin(game.clock() * 5)) * 12);
        g.pose().scale(3, 3);
        Skins.draw(g, game.winner.name);
        g.pose().popMatrix();
        label(g, game.winner.name, 0, 62, 2, 0xFFFFFFFF);
        label(g, "wins " + prize, 0, 82, 1.3, 0xFF55FF77);
        label(g, "Name copied - press Esc to close", 0, 100, 0.8, 0xFFAAAAAA);
        g.pose().popMatrix();
        if (!announced) {
            announced = true;
            minecraft.keyboardHandler.setClipboard(game.winner.name);
        }
    }

    private void label(GuiGraphicsExtractor g, String s, double x, double y, double size, int color) {
        Painter.label(g, font, s, x, y, size, color);
    }

    private void draw(GuiGraphicsExtractor g, List<Game.Shape> shapes) {
        Painter.draw(g, font, shapes);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
