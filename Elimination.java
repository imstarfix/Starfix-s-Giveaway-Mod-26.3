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
    private int batch;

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
            // batch size and timing are fixed at the start, so the pace never changes
            if (batch == 0) batch = Math.max(1, (actors.size() + 6) / 14);
            List<Actor> shuffled = new ArrayList<>(in);
            Collections.shuffle(shuffled, random);
            victims.clear();
            victims.addAll(shuffled.subList(0, Math.min(batch, in.size() - 1)));
            roundLength = 1.5;
            progress = 0;
            running = true;
            status = "";
            sound("item.trident.throw", 1.3f, 0.35f);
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
                ring(v.x, v.y - 16 * actorScale(), 34, 0xFFFFFFFF);
                popup("\u2716 " + v.name, v.x, v.y - 34 * actorScale(), 0xFFFF6070);
            }
            sound(impactSound(), 0.9f + fx.nextFloat() * 0.3f, 0.8f);
            status = victims.size() == 1 ? victims.get(0).name + " is out!" : victims.size() + " players are out!";
            running = false;
            pause = 0.45;
            end();
            if (alive().size() == 2) {
                popup("FINAL DUEL!", W / 2.0, 120, 0xFFFFD43C);
                sound("entity.ender_dragon.growl", 1.4f, 0.4f);
            }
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
