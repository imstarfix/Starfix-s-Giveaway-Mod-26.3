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

    public GameScreen(Game game, String prize) {
        super(Component.literal(game.title));
        this.game = game;
        this.prize = prize;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        long now = System.nanoTime();
        double left = Math.min(0.25, (now - last) / 1e9);
        last = now;
        for (; left > 0; left -= 1 / 60.0) game.update(Math.min(left, 1 / 60.0));
        // at most a few sounds per frame so big rounds don't get deafening
        for (int i = 0; i < Math.min(4, game.sounds.size()); i++) {
            Game.Sound s = game.sounds.get(i);
            Sfx.play(s.id(), s.pitch(), s.volume());
        }
        game.sounds.clear();

        g.fillGradient(0, 0, width, height, Scenery.top(game.theme), Scenery.bottom(game.theme));

        float k = Math.min(width / (float) Game.W, height / (float) Game.H);
        g.pose().pushMatrix();
        g.pose().translate((width - Game.W * k) / 2, (height - Game.H * k) / 2);
        g.pose().scale(k, k);
        g.pose().pushMatrix();
        g.pose().translate((float) game.shakeX(), (float) game.shakeY());

        List<Game.Shape> shapes = new ArrayList<>();
        Scenery.draw(game.theme, game.clock(), shapes);
        game.background(shapes);
        draw(g, shapes);

        List<Actor> alive = game.alive();
        List<Actor> sorted = new ArrayList<>(alive);
        sorted.sort((a, b) -> Double.compare(a.y, b.y));
        float scale = (float) game.actorScale();
        for (Actor a : sorted) {
            boolean walking = Math.abs(a.tx - a.x) + Math.abs(a.ty - a.y) > 1 || game.theme == 2;
            double phase = game.clock() * (walking ? 14 : 3) + (a.name.hashCode() & 63);
            float hop = (float) (walking ? Math.abs(Math.sin(phase)) * 4 : Math.max(0, Math.sin(phase)) * 1.2);
            g.fill((int) (a.x - 7 * scale), (int) a.y - 1, (int) (a.x + 7 * scale), (int) a.y + 2, 0x55000000);
            g.pose().pushMatrix();
            g.pose().translate((float) a.x, (float) a.y - hop * scale);
            g.pose().rotate(walking ? (float) Math.sin(phase) * 0.1f : 0);
            g.pose().scale(scale, scale);
            Skins.draw(g, a.name);
            g.pose().popMatrix();
            if (alive.size() <= 16) label(g, a.name, a.x, a.y - 32 * scale - 7, 0.8, 0xFFFFFFFF);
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
        if (game.winner == null) game.effects(shapes);
        draw(g, shapes);
        g.pose().popMatrix(); // end of screen shake

        g.fill(140, 4, 500, 52, 0xB0101018);
        g.fill(140, 52, 500, 54, 0xFFFFD43C);
        label(g, game.title, Game.W / 2.0, 16, 2, 0xFFFFD43C);
        label(g, game.hint, Game.W / 2.0, 32, 1, 0xFFFFFFFF);
        label(g, "Prize: " + prize + "   Players left: " + alive.size(), Game.W / 2.0, 44, 1, 0xFF55DDFF);
        if (!game.status.isEmpty()) {
            int half = (int) (font.width(game.status) * 0.6) + 10;
            g.fill(320 - half, 344, 320 + half, 359, 0xB0101018);
            label(g, game.status, Game.W / 2.0, 352, 1.2, 0xFFFFFFFF);
        }

        int count = game.countdown();
        if (count >= 0) {
            double pulse = 1 - (game.clock() % 1);
            label(g, count == 0 ? "GO!" : String.valueOf(count), 320, 190, 6 + pulse * 3,
                count == 0 ? 0xFF55FF77 : 0xFFFFD43C);
        }

        if (game.winner != null) {
            winner(g);
            shapes.clear();
            game.effects(shapes);
            draw(g, shapes);
        }
        g.pose().popMatrix();
    }

    private void winner(GuiGraphicsExtractor g) {
        double age = game.winAge();
        float pop = (float) Math.min(1, age * 3);
        pop += (float) (Math.sin(Math.min(1, age * 2) * Math.PI) * 0.15);
        g.fill(0, 0, Game.W, Game.H, 0x99000000);
        g.pose().pushMatrix();
        g.pose().translate(320, 190);
        g.pose().scale(pop, pop);
        g.fill(-153, -113, 153, 113, 0xFFFFD43C);
        g.fill(-150, -110, 150, 110, 0xF0181028);
        g.pose().pushMatrix(); // spinning rays behind the champion
        g.pose().translate(0, -5);
        g.pose().rotate((float) game.clock() * 0.6f);
        for (int i = 0; i < 12; i++) {
            g.pose().rotate((float) (Math.PI / 6));
            g.fill(-3, 18, 3, 52, 0x44FFD43C);
            g.fill(-6, 52, 6, 66, 0x22FFD43C);
        }
        g.pose().popMatrix();
        label(g, "WINNER", 0, -90, 3, 0xFFFFD43C);
        g.pose().pushMatrix();
        g.pose().translate(0, 40 - (float) Math.abs(Math.sin(game.clock() * 5)) * 12);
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
        g.pose().pushMatrix();
        g.pose().translate((float) x, (float) y);
        g.pose().scale((float) size, (float) size);
        g.centeredText(font, s, 0, -4, color);
        g.pose().popMatrix();
    }

    private void draw(GuiGraphicsExtractor g, List<Game.Shape> shapes) {
        for (Game.Shape s : shapes) {
            int x = (int) Math.round(s.x()), y = (int) Math.round(s.y());
            switch (s.kind()) {
                case RECT -> g.fill(x, y, x + (int) Math.round(s.w()), y + (int) Math.round(s.h()), s.color());
                case DISC -> {
                    // big circles are drawn in 2px rows to save draw calls
                    int r = (int) s.w(), step = r > 24 ? 2 : 1;
                    for (int dy = -r; dy < r; dy += step) {
                        double mid = dy + step / 2.0;
                        int half = (int) Math.sqrt(Math.max(0, r * r - mid * mid));
                        g.fill(x - half, y + dy, x + half, y + dy + step, s.color());
                    }
                }
                case TEXT -> label(g, s.text(), s.x(), s.y(), s.w(), s.color());
            }
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
