package com.starfix.giveaway.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public abstract class Game {
    public static final int W = 640, H = 360;

    public enum Kind { RECT, DISC, TEXT }

    /** Drawing instruction. RECT: x,y,w,h. DISC: centre x,y, radius w. TEXT: centred at x,y, size w. */
    public record Shape(Kind kind, double x, double y, double w, double h, int color, String text) {}

    public final List<Actor> actors = new ArrayList<>();
    public final String title, hint;
    public String status = "";
    public Actor winner;
    protected final Random random;
    protected double time;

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
        time += dt;
        for (Actor a : actors) a.move(dt);
        if (winner == null) tick(dt);
    }

    protected void win(Actor a) {
        winner = a;
        status = a.name + " WINS!";
    }

    protected abstract void tick(double dt);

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
