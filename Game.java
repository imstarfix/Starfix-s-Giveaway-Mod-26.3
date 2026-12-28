package com.starfix.giveaway.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public abstract class Game {
    public static final int W = 640, H = 360;

    public enum Kind { RECT, DISC, TEXT, GLOW }

    /** Drawing instruction. RECT: x,y,w,h. DISC and soft GLOW: centre x,y, radius w. TEXT: centred at x,y, size w. */
    public record Shape(Kind kind, double x, double y, double w, double h, int color, String text) {}

    public final List<Actor> actors = new ArrayList<>();
    public final String title, hint;
    public String status = "";
    public Actor winner;
    protected final Random random;
    protected double time;

    public record Sound(String id, float pitch, float volume) {}

    /** A knocked out character spinning off the stage. */
    public static final class Flyer {
        public final String name;
        public double x, y, vx, vy, angle, spin, age;

        Flyer(String name, double x, double y) {
            this.name = name;
            this.x = x;
            this.y = y;
        }
    }

    private static final class Wave {
        double x, y, size, age;
        int color;
    }

    private static final class Popup {
        String text;
        double x, y, age;
        int color;
    }

    private final List<Wave> waves = new ArrayList<>();
    private final List<Popup> popups = new ArrayList<>();
    private double flash, heart;
    private int flashColor;

    private static final class Particle {
        double x, y, vx, vy, gravity, life, size;
        int color;
    }

    /** Knocked out players, in the order they went out. */
    public final List<String> out = new ArrayList<>();
    private final java.util.Set<Actor> listed = new java.util.HashSet<>();
    public final List<Flyer> flyers = new ArrayList<>();
    public final List<Sound> sounds = new ArrayList<>();
    private final List<Particle> particles = new ArrayList<>();
    /** Visual effects use their own randomness so they never influence who wins. */
    protected final Random fx = new Random();
    public int theme;
    private double intro = 3, clock, shake, winAge, firework;
    private int lastCount = 4;

    protected Game(String title, String hint, List<String> names, Random random) {
        if (names.isEmpty()) throw new IllegalArgumentException("no players");
        this.title = title;
        this.hint = hint;
        this.random = random;
        for (String n : names) actors.add(new Actor(n));
    }

    /** Size of the characters; 1.0 means 16x32 stage units. */
    public double actorScale() {
        int n = actors.size();
        return n <= 10 ? 1.7 : n <= 30 ? 1.3 : n <= 70 ? 0.95 : 0.65;
    }

    public List<Actor> alive() {
        List<Actor> list = new ArrayList<>();
        for (Actor a : actors) if (a.alive) list.add(a);
        return list;
    }

    public final void update(double dt) {
        clock += dt;
        shake = Math.max(0, shake - dt * 14);
        updateEffects(dt);
        for (Actor a : actors) a.move(dt);
        if (intro <= 0 || theme == 8) always(dt);
        if (intro > 0) {
            intro -= dt;
            int n = (int) Math.ceil(intro);
            if (n != lastCount) {
                lastCount = n;
                if (n > 0) sound("block.note_block.hat", 1f, 1f);
                else sound("block.note_block.pling", 1.5f, 1f);
            }
            return;
        }
        time += dt;
        if (winner == null && actors.size() > 1 && alive().size() <= 3) {
            heart -= dt;
            if (heart <= 0) {
                heart = 0.7;
                sound("block.note_block.basedrum", 0.6f, 1f);
            }
        }
        if (winner == null) {
            tick(dt);
            for (Actor a : actors) if (!a.alive && listed.add(a)) out.add(a.name);
            return;
        }
        winAge += dt;
        firework -= dt;
        if (firework <= 0 && winAge < 6) {
            firework = 0.4;
            double x = 80 + fx.nextInt(480), y = 50 + fx.nextInt(150);
            int color = bright();
            burst(x, y, 44, color, 170, 120);
            burst(x, y, 16, 0xFFFFFFFF, 80, 90);
            ring(x, y, 55, color);
            sound("entity.firework_rocket.blast", 0.8f + fx.nextFloat() * 0.5f, 0.6f);
        }
    }

    protected void win(Actor a) {
        winner = a;
        status = a.name + " WINS!";
        flash(0xFFFFFF, 1);
        shake(6);
        sound("entity.player.levelup", 1f, 1f);
        sound("entity.firework_rocket.launch", 1f, 1f);
        for (int i = 0; i < 3; i++) ring(a.x, a.y - 20, 60 + i * 45, 0xFFFFD43C);
        sound("ui.toast.challenge_complete", 1f, 1f);
        for (int i = 0; i < 160; i++) {
            particle(fx.nextInt(W), -fx.nextInt(300), fx.nextInt(41) - 20, 40 + fx.nextInt(70), 10, 5,
                2 + fx.nextInt(3), bright());
        }
    }

    /** Seconds on the animation clock, including the countdown. */
    public double clock() {
        return clock;
    }

    /** 3, 2, 1 during the countdown, 0 while "GO!" shows, -1 afterwards. */
    public int countdown() {
        return intro > 0 ? (int) Math.ceil(intro) : intro > -0.7 && time < 0.7 ? 0 : -1;
    }

    public double winAge() {
        return winAge;
    }

    public double shakeX() {
        return Math.sin(clock * 90) * shake;
    }

    public double shakeY() {
        return Math.cos(clock * 77) * shake * 0.7;
    }

    protected void sound(String id, float pitch, float volume) {
        sounds.add(new Sound(id, pitch, volume));
    }

    protected void shake(double amount) {
        shake = Math.max(shake, amount);
    }

    private int bright() {
        int[] c = {0xFFFF4F6D, 0xFFFFC93C, 0xFF55FF88, 0xFF4FD8FF, 0xFFB87CFF, 0xFFFFFFFF};
        return c[fx.nextInt(c.length)];
    }

    private void particle(double x, double y, double vx, double vy, double gravity, double life, double size, int color) {
        if (particles.size() >= 350) return;
        Particle p = new Particle();
        p.x = x;
        p.y = y;
        p.vx = vx;
        p.vy = vy;
        p.gravity = gravity;
        p.life = life;
        p.size = size;
        p.color = color;
        particles.add(p);
    }

    protected void burst(double x, double y, int count, int color, double speed, double gravity) {
        for (int i = 0; i < count; i++) {
            double a = fx.nextDouble() * Math.PI * 2, v = speed * (0.3 + fx.nextDouble() * 0.7);
            particle(x, y, Math.cos(a) * v, Math.sin(a) * v, gravity, 0.6 + fx.nextDouble() * 0.6,
                2 + fx.nextInt(4), color);
        }
    }

    protected void ring(double x, double y, double size, int color) {
        if (waves.size() >= 24) return;
        Wave w = new Wave();
        w.x = x;
        w.y = y;
        w.size = size;
        w.color = color;
        waves.add(w);
    }

    protected void popup(String text, double x, double y, int color) {
        if (popups.size() >= 8) popups.remove(0);
        Popup p = new Popup();
        p.text = text;
        p.x = Math.max(60, Math.min(W - 60, x));
        p.y = y;
        p.color = color;
        popups.add(p);
    }

    protected void flash(int rgb, double amount) {
        flashColor = rgb & 0xFFFFFF;
        flash = Math.max(flash, amount);
    }

    protected void fling(Actor a) {
        if (flyers.size() >= 40) return;
        Flyer f = new Flyer(a.name, a.x, a.y - 16 * actorScale());
        f.vx = (a.x < W / 2.0 ? -1 : 1) * (60 + fx.nextInt(160));
        f.vy = -220 - fx.nextInt(140);
        f.spin = (fx.nextBoolean() ? 1 : -1) * (6 + fx.nextInt(8));
        flyers.add(f);
        ring(f.x, f.y, 34, 0xFFFFFFFF);
        burst(f.x, f.y, 10, 0xFFFFE070, 130, 160);
    }

    private void updateEffects(double dt) {
        for (Flyer f : flyers) {
            f.age += dt;
            f.x += f.vx * dt;
            f.y += f.vy * dt;
            f.vy += 520 * dt;
            f.angle += f.spin * dt;
            if (fx.nextDouble() < dt * 30) {
                particle(f.x + fx.nextInt(9) - 4, f.y + fx.nextInt(9) - 4, 0, -10, 0, 0.45, 3 + fx.nextInt(3), 0xAAEEEEFF);
            }
        }
        flyers.removeIf(f -> f.age > 2 || f.y > H + 60);
        for (Particle p : particles) {
            p.life -= dt;
            p.x += p.vx * dt;
            p.y += p.vy * dt;
            p.vy += p.gravity * dt;
        }
        particles.removeIf(p -> p.life <= 0 || p.y > H + 10);
        for (Wave w : waves) w.age += dt;
        waves.removeIf(w -> w.age > 0.45);
        for (Popup p : popups) {
            p.age += dt;
            p.y -= 24 * dt;
        }
        popups.removeIf(p -> p.age > 1.3);
        flash = Math.max(0, flash - dt * 2.5);
    }

    public void effects(List<Shape> out) {
        if (flash > 0) rect(out, -40, -40, W + 80, H + 80, (int) (Math.min(1, flash) * 140) << 24 | flashColor);
        for (Wave w : waves) {
            double k = w.age / 0.45, radius = 6 + w.size * k;
            int color = (int) (220 * (1 - k)) << 24 | (w.color & 0xFFFFFF);
            for (int i = 0; i < 24; i++) {
                double a = i * Math.PI / 12;
                double px = w.x + Math.cos(a) * radius, py = w.y + Math.sin(a) * radius * 0.7;
                glow(out, px, py, 7, (color >>> 25) << 24 | (color & 0xFFFFFF));
                disc(out, px, py, 2, color);
            }
        }
        for (Popup p : popups) text(out, p.text, p.x, p.y, 1.1, p.color);
        for (Particle p : particles) {
            double fade = Math.min(1, p.life * 2.5);
            int rgb = p.color & 0xFFFFFF, a = (int) ((p.color >>> 24) * fade);
            glow(out, p.x, p.y, p.size + 4, (a / 2) << 24 | rgb);
            rect(out, p.x - p.vx * 0.025 - p.size / 4, p.y - p.vy * 0.025 - p.size / 4, p.size / 2, p.size / 2, (a / 2) << 24 | rgb);
            rect(out, p.x - p.size / 2, p.y - p.size / 2, p.size, p.size, a << 24 | rgb);
        }
    }

    protected abstract void tick(double dt);

    /** Ambient motion that continues between and during rounds. */
    protected void always(double dt) {}

    /** Shapes behind the characters. */
    public void background(List<Shape> out) {}

    /** Shapes in front of the characters. */
    public void foreground(List<Shape> out) {}

    protected static void rect(List<Shape> o, double x, double y, double w, double h, int color) {
        o.add(new Shape(Kind.RECT, x, y, w, h, color, null));
    }

    protected static void disc(List<Shape> o, double x, double y, double r, int color) {
        o.add(new Shape(Kind.DISC, x, y, r, r, color, null));
    }

    protected static void glow(List<Shape> o, double x, double y, double r, int color) {
        o.add(new Shape(Kind.GLOW, x, y, r, r, color, null));
    }

    protected static void text(List<Shape> o, String s, double x, double y, double size, int color) {
        o.add(new Shape(Kind.TEXT, x, y, size, 0, color, s));
    }

    /** Puts everyone on a centred grid inside the given box. */
    protected void grid(double left, double top, double width, double height) {
        int n = actors.size();
        int cols = Math.max(1, (int) Math.ceil(Math.sqrt(n * width / height)));
        int rows = (n + cols - 1) / cols;
        for (int i = 0; i < n; i++) {
            int row = i / cols, inRow = Math.min(cols, n - row * cols);
            double x = left + width / 2 + (i % cols - (inRow - 1) / 2.0) * (width / cols);
            actors.get(i).place(x, top + (row + 1) * (height / rows));
        }
    }

    /** Puts everyone on an ellipse around the middle of the stage. */
    protected void ring(double rx, double ry, double turn) {
        int n = actors.size();
        for (int i = 0; i < n; i++) {
            double a = turn + i * Math.PI * 2 / n - Math.PI / 2;
            actors.get(i).place(W / 2.0 + Math.cos(a) * rx, H / 2.0 + 30 + Math.sin(a) * ry);
        }
    }
}
