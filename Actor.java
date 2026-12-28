package com.starfix.giveaway.core;

/** One entrant inside a game. x/y is the point between the feet, on a 640x360 stage. */
public final class Actor {
    public final String name;
    public double x, y, tx, ty, speed = 260;
    public boolean alive = true;
    /** Extra size for a player in the spotlight. */
    public double size = 1;

    public Actor(String name) {
        this.name = name;
    }

    public void place(double px, double py) {
        x = tx = px;
        y = ty = py;
    }

    public void walkTo(double px, double py) {
        tx = px;
        ty = py;
    }

    void move(double dt) {
        double dx = tx - x, dy = ty - y, d = Math.hypot(dx, dy), step = speed * dt;
        if (d <= step) {
            x = tx;
            y = ty;
        } else {
            x += dx / d * step;
            y += dy / d * step;
        }
    }
}
