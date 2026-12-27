package com.starfix.giveaway.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Round based knockout. Victims are always picked uniformly at random from the players still in,
 * so every entrant has the same chance to win. Subclasses only provide the animation.
 */
public abstract class Elimination extends Game {
    protected final List<Actor> victims = new ArrayList<>();
    protected double progress, roundLength;
    private double pause = 0.6;
    private boolean running;

    protected Elimination(String title, String hint, List<String> names, Random random) {
        super(title, hint, names, random);
    }

    @Override
    protected final void tick(double dt) {
        List<Actor> in = alive();
        if (in.size() == 1) {
            win(in.get(0));
            return;
        }
        if (!running) {
            pause -= dt;
            if (pause > 0) return;
            int n = in.size();
            List<Actor> shuffled = new ArrayList<>(in);
            Collections.shuffle(shuffled, random);
            victims.clear();
            victims.addAll(shuffled.subList(0, Math.max(1, n / 10)));
            roundLength = n > 30 ? 0.9 : n > 12 ? 1.2 : n > 5 ? 1.8 : 2.8;
            progress = 0;
            running = true;
            status = "";
            begin();
            sound(startSound(), 1f, 0.7f);
            return;
        }
        progress = Math.min(1, progress + dt / roundLength);
        animate(dt);
        if (progress >= 1) {
            for (Actor v : victims) {
                v.alive = false;
                knockOut(v);
            }
            sound(impactSound(), 0.9f + fx.nextFloat() * 0.3f, 0.8f);
            status = victims.size() == 1 ? victims.get(0).name + " is out!" : victims.size() + " players are out!";
            running = false;
            pause = alive().size() > 12 ? 0.4 : 1.0;
            end();
        }
    }

    protected boolean running() {
        return running;
    }

    protected String startSound() {
        return "block.note_block.bass";
    }

    protected String impactSound() {
        return "entity.player.hurt";
    }

    /** Effect for one eliminated player. */
    protected void knockOut(Actor v) {
        burst(v.x, v.y - 16 * actorScale(), 14, 0xFFFFFFFF, 90, 60);
    }

    protected void begin() {}

    protected void animate(double dt) {}

    protected void end() {}
}
