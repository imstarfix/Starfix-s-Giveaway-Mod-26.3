package com.starfix.giveaway.mc;

import com.starfix.giveaway.core.Actor;
import com.starfix.giveaway.core.Game;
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

        for (int y = 0; y < height; y += 16) {
            for (int x = 0; x < width; x += 16) {
                g.fill(x, y, x + 16, y + 16, ((x + y) / 16) % 2 == 0 ? 0xFF3C7A34 : 0xFF377230);
            }
        }

        float k = Math.min(width / (float) Game.W, height / (float) Game.H);
        g.pose().pushMatrix();
        g.pose().translate((width - Game.W * k) / 2, (height - Game.H * k) / 2);
        g.pose().scale(k, k);

        List<Game.Shape> shapes = new ArrayList<>();
        game.background(shapes);
        draw(g, shapes);

        List<Actor> alive = game.alive();
        List<Actor> sorted = new ArrayList<>(alive);
        sorted.sort((a, b) -> Double.compare(a.y, b.y));
        float scale = (float) game.actorScale();
        for (Actor a : sorted) {
            character(g, a.name, (float) a.x, (float) a.y, scale);
            if (alive.size() <= 16) label(g, a.name, a.x, a.y - 32 * scale - 6, 0.8, 0xFFFFFFFF);
        }

        shapes.clear();
        game.foreground(shapes);
        draw(g, shapes);

        label(g, game.title, Game.W / 2.0, 14, 2, 0xFFFFD43C);
        label(g, game.hint, Game.W / 2.0, 32, 1, 0xFFFFFFFF);
        label(g, "Prize: " + prize + "   Players left: " + alive.size(), Game.W / 2.0, 45, 1, 0xFF55DDFF);
        label(g, game.status, Game.W / 2.0, 353, 1.2, 0xFFFFFFFF);

        if (game.winner != null) {
            g.fill(170, 80, 470, 300, 0xE0101018);
            label(g, "WINNER", 320, 102, 3, 0xFFFFD43C);
            character(g, game.winner.name, 320, 230, 3);
            label(g, game.winner.name, 320, 250, 2, 0xFFFFFFFF);
            label(g, "wins " + prize, 320, 270, 1.3, 0xFF55FF77);
            label(g, "Name copied - press Esc to close", 320, 290, 0.8, 0xFFAAAAAA);
            if (!announced) {
                announced = true;
                minecraft.keyboardHandler.setClipboard(game.winner.name);
            }
        }
        g.pose().popMatrix();
    }

    private void character(GuiGraphicsExtractor g, String name, float x, float y, float scale) {
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(scale, scale);
        Skins.draw(g, name);
        g.pose().popMatrix();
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
                    int r = (int) s.w();
                    for (int dy = -r; dy < r; dy++) {
                        int half = (int) Math.sqrt(r * r - (dy + 0.5) * (dy + 0.5));
                        g.fill(x - half, y + dy, x + half, y + dy + 1, s.color());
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
