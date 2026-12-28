package com.starfix.giveaway.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** The minigames. */
public final class Games {
    private Games() {}

    public static final String[] NAMES = {
        "Random Game", "Hot Potato", "Race", "Wheel of Fortune", "Disappearing Floor", "Tournament",
        "Russian Roulette", "Meteors", "Rising Lava", "Sumo", "Musical Chairs", "Bomb Boxes", "Sword Fight",
        "Boat Race", "Shark Attack", "Tornado", "Anvil Drop", "UFO Abduction", "Cannon Blast",
        "Lightning Storm", "Snowball Fight", "Balloon Pop", "Rocket Ride"
    };

    /** id 0 picks a random game. */
    public static Game create(int id, List<String> names, Random r) {
        if (id <= 0 || id >= NAMES.length) id = 1 + r.nextInt(NAMES.length - 1);
        Game game = id > 12 ? MoreGames.create(id, names, r) : switch (id) {
            case 1 -> new HotPotato(names, r);
            case 2 -> new Race(names, r);
            case 3 -> new Wheel(names, r);
            case 4 -> new Floor(names, r);
            case 5 -> new Tournament(names, r);
            case 6 -> new Roulette(names, r);
            case 7 -> new Meteors(names, r);
            case 8 -> new Lava(names, r);
            case 9 -> new Sumo(names, r);
            case 10 -> new Chairs(names, r);
            case 11 -> new Boxes(names, r);
            default -> new Swords(names, r);
        };
        game.theme = id;
        return game;
    }

    static final class HotPotato extends Elimination {
        private Actor holder, from;
        private double pass;

        @Override
        protected String startSound() {
            return "entity.tnt.primed";
        }

        @Override
        protected String impactSound() {
            return "entity.generic.explode";
        }

        @Override
        protected void knockOut(Actor v) {
            shake(7);
            burst(v.x, v.y - 14, 30, 0xFFFF9020, 190, 80);
            burst(v.x, v.y - 14, 14, 0xFF555555, 90, -40);
            fling(v);
        }

        HotPotato(List<String> n, Random r) {
            super("HOT POTATO", "Don't hold the TNT when it blows", n, r);
            ring(270, 115, 0);
        }

        @Override
        protected void begin() {
            holder = from = random(alive());
            pass = 0;
        }

        private Actor random(List<Actor> l) {
            return l.get(random.nextInt(l.size()));
        }

        @Override
        protected void animate(double dt) {
            pass += dt;
            if (progress > 0.8) {
                if (holder != victims.get(0)) {
                    from = holder;
                    holder = victims.get(0);
                    pass = 0;
                }
            } else if (pass >= 0.22) {
                from = holder;
                holder = random(alive());
                pass = 0;
                sound("block.note_block.hat", (float) (1 + progress), 0.5f);
            }
        }

        @Override
        public void foreground(List<Shape> o) {
            if (!running() || holder == null) return;
            double k = Math.min(1, pass / 0.18), up = 34 * actorScale();
            double x = from.x + (holder.x - from.x) * k, y = from.y + (holder.y - from.y) * k - up;
            rect(o, x - 8, y - 14, 16, 16, 0xFFD03830);
            rect(o, x - 8, y - 9, 16, 6, 0xFFEEEEEE);
            text(o, "TNT", x, y - 9, 0.6, 0xFF222222);
            if (progress > 0.8) {
                for (Actor v : victims) disc(o, v.x, v.y - up / 2, (progress - 0.8) * 120, 0xAAFF9020);
            }
        }
    }

    static final class Race extends Game {
        private final double[] pace;
        private double change;

        Race(List<String> n, Random r) {
            super("RACE", "First one to the finish line wins", n, r);
            pace = new double[actors.size()];
            double step = 260.0 / actors.size();
            for (int i = 0; i < actors.size(); i++) actors.get(i).place(30, 75 + step * (i + 0.8));
        }

        @Override
        public double actorScale() {
            return Math.max(0.6, Math.min(1.5, 260.0 / actors.size() / 26));
        }

        @Override
        protected void tick(double dt) {
            if (time < 2) return;
            change -= dt;
            if (change <= 0) {
                for (int i = 0; i < pace.length; i++) pace[i] = 15 + random.nextDouble() * 80;
                change = 0.6;
            }
            Actor first = null;
            for (int i = 0; i < pace.length; i++) {
                Actor a = actors.get(i);
                a.place(a.x + pace[i] * dt, a.y);
                if (first == null || a.x > first.x) first = a;
            }
            status = first.name + " is in the lead";
            if ((int) (time * 6) != (int) ((time - dt) * 6)) {
                sound("block.note_block.hat", 0.8f + (float) (first.x / 600), 0.3f);
                for (Actor a : actors) burst(a.x - 6, a.y - 2, 1, 0xAAD8B890, 25, 0);
            }
            if (first.x >= 590) win(first);
        }

        @Override
        public void background(List<Shape> o) {
            rect(o, 20, 62, 600, 285, 0xFF8A5A36);
            for (int y = 62; y < 347; y += 15) {
                rect(o, 590, y, 8, 8, 0xFFFFFFFF);
                rect(o, 598, y + 7, 8, 8, 0xFFFFFFFF);
            }
        }
    }

    static final class Wheel extends Game {
        private static final double SPIN = 2.2, LENGTH = 7;
        private final int pick;

        Wheel(List<String> n, Random r) {
            super("WHEEL OF FORTUNE", "Whoever is under the arrow wins", n, r);
            pick = r.nextInt(actors.size());
            ring(250, 112, 0);
        }

        @Override
        protected void tick(double dt) {
            // one constant speed, ending exactly with the winner under the arrow
            double turn = -Math.PI * 2 * pick / actors.size() - SPIN * Math.max(0, LENGTH - time);
            ring(250, 112, turn);
            int n = actors.size(), top = 0;
            for (int i = 1; i < n; i++) if (actors.get(i).y < actors.get(top).y) top = i;
            if (!actors.get(top).name.equals(status)) {
                status = actors.get(top).name;
                sound("block.note_block.hat", 1.4f, 0.5f);
                burst(W / 2.0, 92, 3, 0xFFFFE060, 70, 160);
            }
            if (time >= LENGTH) {
                ring(250, 112, -Math.PI * 2 * pick / n);
                Actor a = actors.get(pick);
                burst(a.x, a.y - 16, 60, 0xFFFFD43C, 200, 90);
                win(a);
            }
        }

        @Override
        public void background(List<Shape> o) {
            double cx = W / 2.0, cy = H / 2.0 + 30, turn = -time * SPIN;
            disc(o, cx, cy, 82, 0xFFFFC93C);
            disc(o, cx, cy, 74, 0xFF3A1670);
            int[] colors = {0xFFFF4F6D, 0xFF4FD8FF, 0xFF55FF88, 0xFFFFC93C};
            for (int i = 0; i < 16; i++) {
                double a = turn + i * Math.PI / 8;
                for (int k = 2; k <= 6; k++) disc(o, cx + Math.cos(a) * k * 11, cy + Math.sin(a) * k * 11, 2 + k / 2.0, colors[i % 4]);
            }
            disc(o, cx, cy, 14, 0xFFFFFFFF);
            disc(o, cx, cy, 9, 0xFFFFC93C);
        }

        @Override
        public void foreground(List<Shape> o) {
            for (int i = 0; i < 6; i++) rect(o, W / 2.0 - 12 + i * 2, 62 + i * 4, 24 - i * 4, 4, 0xFFFF3040);
        }
    }

    static final class Floor extends Elimination {
        private final List<double[]> home = new ArrayList<>();

        @Override
        protected String startSound() {
            return "block.wooden_trapdoor.open";
        }

        @Override
        protected String impactSound() {
            return "entity.player.hurt";
        }

        @Override
        protected void knockOut(Actor v) {
            burst(v.x, H - 8, 10, 0xFF8888AA, 80, -30);
        }

        Floor(List<String> n, Random r) {
            super("DISAPPEARING FLOOR", "Red tiles are about to fall", n, r);
            grid(60, 70, 520, 270);
            for (Actor a : actors) home.add(new double[] {a.x, a.y});
        }

        @Override
        protected void animate(double dt) {
            if (progress > 0.7) for (Actor v : victims) v.place(v.x, v.y + 260 * dt);
        }

        @Override
        public void background(List<Shape> o) {
            double s = actorScale();
            for (int i = 0; i < actors.size(); i++) {
                Actor a = actors.get(i);
                if (!a.alive) continue;
                boolean doomed = running() && victims.contains(a);
                if (doomed && progress > 0.7) continue;
                int color = doomed && (int) (progress * 12) % 2 == 0 ? 0xFFE03030 : 0xFF9AA4B0;
                rect(o, home.get(i)[0] - 12 * s, home.get(i)[1] - 3, 24 * s, 9 * s, color);
            }
        }
    }

    static final class Tournament extends Elimination {
        private Actor hero;
        private double[] heroHome, victimHome;

        @Override
        protected String startSound() {
            return "entity.player.attack.sweep";
        }

        @Override
        protected String impactSound() {
            return "block.anvil.land";
        }

        @Override
        protected void knockOut(Actor v) {
            shake(4);
            burst(v.x, v.y - 16, 16, 0xFFFFE070, 150, 200);
            fling(v);
        }

        Tournament(List<String> n, Random r) {
            super("TOURNAMENT", "One on one until a champion remains", n, r);
            grid(30, 200, 580, 140);
        }

        @Override
        protected void begin() {
            List<Actor> others = alive();
            others.removeAll(victims);
            hero = others.get(random.nextInt(others.size()));
            Actor v = victims.get(0);
            heroHome = new double[] {hero.x, hero.y};
            victimHome = new double[] {v.x, v.y};
            hero.speed = v.speed = 700;
            hero.walkTo(300, 160);
            v.walkTo(340, 160);
        }

        @Override
        protected void end() {
            hero.walkTo(heroHome[0], heroHome[1]);
            for (Actor v : victims.subList(1, victims.size())) v.speed = 260;
        }

        @Override
        public void background(List<Shape> o) {
            rect(o, 240, 160, 160, 14, 0xFFB08850);
        }

        @Override
        public void foreground(List<Shape> o) {
            if (!running()) return;
            text(o, hero.name + "  VS  " + victims.get(0).name, W / 2.0, 80, 1.2, 0xFFFFFFFF);
            if (progress > 0.45 && (int) (progress * 14) % 2 == 0) disc(o, 320, 135, 10, 0xDDFFF080);
        }
    }

    static final class Roulette extends Elimination {
        private static final double CX = W / 2.0, CY = H / 2.0 + 30;
        private final List<double[]> graves = new ArrayList<>();
        private Actor aimed;
        private double next, angle = -Math.PI / 2, spin, recoil;
        private boolean fired;

        Roulette(List<String> n, Random r) {
            super("RUSSIAN ROULETTE", "Click... click... BANG", n, r);
            ring(250, 112, 0);
        }

        @Override
        protected String startSound() {
            return "item.crossbow.loading_middle";
        }

        @Override
        protected String impactSound() {
            return "entity.lightning_bolt.impact";
        }

        @Override
        protected void knockOut(Actor v) {
            graves.add(new double[] {v.x, v.y});
            burst(v.x, v.y - 30, 30, 0xFFD02030, 160, 260);
            burst(v.x, v.y - 20, 14, 0xFF999999, 60, -60);
            fling(v);
        }

        @Override
        protected void begin() {
            aimed = alive().get(0);
            next = 0;
            fired = false;
        }

        @Override
        protected void animate(double dt) {
            recoil = Math.max(0, recoil - dt * 45);
            next -= dt;
            if (progress < 0.6) {
                spin += dt * 16 * (1 - progress);
                if (next <= 0) {
                    List<Actor> in = alive();
                    aimed = in.get(random.nextInt(in.size()));
                    next = 0.16;
                    sound("item.flintandsteel.use", 1.6f, 0.8f);
                    sound("block.note_block.basedrum", 0.6f, 0.8f);
                }
            } else {
                if (aimed != victims.get(0)) sound("block.lever.click", 0.6f, 1f);
                aimed = victims.get(0);
            }
            double want = Math.atan2(aimed.y - 20 - CY, aimed.x - CX);
            angle += Math.atan2(Math.sin(want - angle), Math.cos(want - angle)) * Math.min(1, dt * 18);
            if (!fired && progress >= 0.82) {
                fired = true;
                recoil = 18;
                shake(12);
                flash(0xFF2010, 1);
                sound("entity.generic.explode", 1.8f, 1f);
                sound("entity.lightning_bolt.thunder", 1.6f, 0.5f);
                for (Actor v : victims) {
                    ring(v.x, v.y - 24, 50, 0xFFFFB030);
                    burst(v.x, v.y - 24, 16, 0xFFFFD040, 200, 60);
                }
                popup("BANG!", CX, CY - 70, 0xFFFF4040);
            }
        }

        private void bar(List<Shape> o, double from, double to, double side, double r, int color) {
            double dx = Math.cos(angle), dy = Math.sin(angle);
            for (double k = from; k <= to; k += r * 0.6) {
                double m = k - recoil;
                disc(o, CX + dx * m - dy * side, CY + dy * m + dx * side, r, color);
            }
        }

        @Override
        public void background(List<Shape> o) {
            disc(o, CX, CY + 5, 100, 0xFF2A1608);
            disc(o, CX, CY, 98, 0xFF6A3C1C);
            disc(o, CX, CY, 88, 0xFF1F6A3A);
            disc(o, CX, CY, 74, 0xFF247844);
            for (int i = 0; i < 24; i++) {
                double a = i * Math.PI / 12;
                disc(o, CX + Math.cos(a) * 93, CY + Math.sin(a) * 93, 2, 0xFFFFD43C);
            }
            for (double[] g : graves) {
                rect(o, g[0] - 9, g[1] - 20, 18, 20, 0xFF8A8A94);
                rect(o, g[0] - 6, g[1] - 24, 12, 4, 0xFF8A8A94);
                rect(o, g[0] - 1, g[1] - 18, 3, 12, 0xFF404048);
                rect(o, g[0] - 5, g[1] - 14, 11, 3, 0xFF404048);
            }
            double flip = Math.cos(angle) < 0 ? -1 : 1;
            bar(o, -40, -16, 18 * flip, 9, 0xFF7A4A22);
            bar(o, -24, 0, 5 * flip, 8, 0xFF404450);
            bar(o, 10, 80, -5 * flip, 8, 0xFF8890A0);
            bar(o, 10, 80, -8 * flip, 3, 0xFFE0E8F8);
            bar(o, 72, 78, -16 * flip, 3, 0xFF303440);
            double x = CX - Math.cos(angle) * recoil, y = CY - Math.sin(angle) * recoil;
            disc(o, x, y, 25, 0xFF505868);
            disc(o, x, y, 21, 0xFF808898);
            for (int i = 0; i < 6; i++) {
                double a = spin + i * Math.PI / 3;
                disc(o, x + Math.cos(a) * 13, y + Math.sin(a) * 13, 5, i == 0 ? 0xFFFFC040 : 0xFF20242C);
            }
        }

        /** Darkens the room except for a circle of light. */
        private void spotlight(List<Shape> o, double x, double y, double radius) {
            for (int row = 56; row < H; row += 4) {
                double dy = row + 2 - y;
                if (Math.abs(dy) >= radius) {
                    rect(o, 0, row, W, 4, 0x88000000);
                    continue;
                }
                double half = Math.sqrt(radius * radius - dy * dy);
                if (x - half > 0) rect(o, 0, row, x - half, 4, 0x88000000);
                if (x + half < W) rect(o, x + half, row, W - x - half, 4, 0x88000000);
            }
        }

        @Override
        public void foreground(List<Shape> o) {
            if (!running() || aimed == null) return;
            double tx = aimed.x, ty = aimed.y - 16 * actorScale();
            if (progress >= 0.6) spotlight(o, tx, ty, 90 - (progress - 0.6) * 100);
            for (double k = 0.34; k < 0.94; k += 0.04) rect(o, CX + (tx - CX) * k, CY + (ty - CY) * k, 2, 2, 0xCCFF3030);
            double r = 18 * actorScale();
            for (int i = 0; i < 4; i++) {
                double a = time * 4 + i * Math.PI / 2;
                rect(o, tx + Math.cos(a) * r - 3, ty + Math.sin(a) * r - 3, 6, 6, 0xFFFF3030);
            }
            text(o, aimed.name, CX, 70, 1.6, 0xFFFF6070);
            if (progress >= 0.6 && !fired) text(o, "...", CX, 90, 2, 0xFFFFFFFF);
            if (fired && progress < 0.95) {
                double mx = CX + Math.cos(angle) * 88, my = CY + Math.sin(angle) * 88;
                disc(o, mx, my, 20, 0xEEFF9020);
                disc(o, mx, my, 11, 0xFFFFF0A0);
                double k = Math.min(1, (progress - 0.82) * 14);
                for (int i = 0; i < 6; i++) {
                    double q = Math.max(0, k - i * 0.05);
                    disc(o, mx + (tx - mx) * q, my + (ty - my) * q, 6 - i, 0xFFFFE080);
                }
            }
        }
    }

    static final class Meteors extends Elimination {
        @Override
        protected String startSound() {
            return "entity.firework_rocket.launch";
        }

        @Override
        protected String impactSound() {
            return "entity.generic.explode";
        }

        @Override
        protected void knockOut(Actor v) {
            shake(9);
            burst(v.x, v.y - 14, 30, 0xFFFF9020, 190, 80);
            burst(v.x, v.y - 14, 14, 0xFF555555, 90, -40);
            fling(v);
        }

        Meteors(List<String> n, Random r) {
            super("METEORS", "Watch the sky", n, r);
            grid(40, 90, 560, 250);
        }

        @Override
        public void background(List<Shape> o) {
            if (!running()) return;
            for (Actor v : victims) disc(o, v.x, v.y, 6 + 10 * progress, 0x88000000);
        }

        @Override
        public void foreground(List<Shape> o) {
            if (!running()) return;
            for (Actor v : victims) {
                double k = progress * progress;
                double x = v.x + (1 - k) * 120, y = -30 + (v.y - 10 + 30) * k;
                disc(o, x + 14, y - 26, 6, 0x88FF9020);
                disc(o, x + 7, y - 13, 8, 0xCCFFB030);
                disc(o, x, y, 11, 0xFF6A3A28);
                if (progress > 0.92) disc(o, v.x, v.y - 14, 26, 0xCCFF8020);
            }
        }
    }

    static final class Lava extends Game {
        private static final double STEP = 60, TOP = STEP * 18, LEFT = 180, RIGHT = 460;
        private final double[] height, speed, column, stun;
        private double lava = -120, camera, change, push = 1.5, bubble;

        Lava(List<String> n, Random r) {
            super("RISING LAVA", "Climb the tower! First to the top wins", n, r);
            int count = actors.size();
            height = new double[count];
            speed = new double[count];
            column = new double[count];
            stun = new double[count];
            for (int i = 0; i < count; i++) {
                column[i] = LEFT + 14 + (RIGHT - LEFT - 28) * ((i + 0.5) / count);
                actors.get(i).place(column[i], screen(0));
            }
        }

        @Override
        public double actorScale() {
            int n = actors.size();
            return n <= 10 ? 1.3 : n <= 30 ? 1.0 : n <= 70 ? 0.75 : 0.55;
        }

        private double screen(double h) {
            return 326 - (h - camera);
        }

        /** Where a climber is drawn: standing on a floor, then hopping up to the next one. */
        private static double stand(double h) {
            double floor = Math.floor(h / STEP) * STEP, part = (h - floor) / STEP;
            if (part < 0.65) return floor;
            double jump = (part - 0.65) / 0.35;
            return floor + STEP * jump + Math.sin(jump * Math.PI) * 14;
        }

        @Override
        protected void tick(double dt) {
            lava += 29 * dt; // one steady speed for the whole climb
            change -= dt;
            if (change <= 0) {
                change = 0.6;
                for (int i = 0; i < speed.length; i++) {
                    speed[i] = 8 + random.nextDouble() * 82;
                    if (random.nextInt(4) == 0) column[i] = LEFT + 14 + random.nextDouble() * (RIGHT - LEFT - 28);
                }
            }
            push -= dt;
            if (push <= 0) {
                push = Math.max(0.06, 5.0 / alive().size());
                shove();
            }
            int left = alive().size();
            double highest = 0;
            for (int i = 0; i < height.length; i++) {
                Actor a = actors.get(i);
                if (!a.alive) continue;
                if (stun[i] > 0) stun[i] -= dt;
                else height[i] += speed[i] * dt;
                if (stand(height[i]) < lava) {
                    if (left > 1) {
                        left--;
                        burn(a);
                        continue;
                    }
                    height[i] = Math.ceil((lava + 4) / STEP) * STEP; // the last climber is never burned
                }
                highest = Math.max(highest, height[i]);
            }
            camera += (Math.max(0, Math.min(TOP - 210, highest - 190)) - camera) * Math.min(1, dt * 3);
            Actor first = null;
            double best = -1e9;
            for (int i = 0; i < height.length; i++) {
                Actor a = actors.get(i);
                if (!a.alive) continue;
                double x = a.x + (column[i] - a.x) * Math.min(1, dt * 4);
                a.place(x, screen(stand(height[i])));
                if (height[i] > best) {
                    best = height[i];
                    first = a;
                }
            }
            if (first == null) return;
            status = first.name + " is highest: " + (int) Math.min(100, best * 100 / TOP) + "%";
            if (best >= TOP) {
                burst(first.x, first.y - 20, 60, 0xFFFFD43C, 220, 100);
                win(first);
                return;
            }
            bubble -= dt;
            if (bubble <= 0) {
                bubble = 0.2;
                double x = LEFT - 100 + fx.nextInt(480), y = Math.min(H, screen(lava));
                burst(x, y, 4, 0xFFFFB020, 70, 240);
                if (fx.nextInt(4) == 0) sound("block.lava.pop", 0.8f + fx.nextFloat() * 0.6f, 0.5f);
            }
        }

        /** A random climber shoves whoever is closest, knocking them down a bit. */
        private void shove() {
            List<Actor> in = alive();
            if (in.size() < 2) return;
            Actor pusher = in.get(random.nextInt(in.size()));
            Actor target = null;
            double near = 130;
            for (Actor a : in) {
                double dist = Math.hypot(a.x - pusher.x, a.y - pusher.y);
                if (a != pusher && dist < near) {
                    near = dist;
                    target = a;
                }
            }
            if (target == null) return;
            int i = actors.indexOf(target);
            height[i] -= 35 + random.nextInt(35);
            stun[i] = 0.45;
            column[i] = Math.max(LEFT + 14, Math.min(RIGHT - 14, target.x + (target.x >= pusher.x ? 45 : -45)));
            pusher.x = target.x + (target.x >= pusher.x ? -12 : 12);
            ring(target.x, target.y - 16, 22, 0xFFFFFFFF);
            popup("PUSH!", target.x, target.y - 40, 0xFFFFE060);
            sound("entity.player.attack.knockback", 0.9f + fx.nextFloat() * 0.3f, 0.6f);
        }

        private void burn(Actor a) {
            a.alive = false;
            double y = Math.min(H - 6, screen(lava));
            burst(a.x, y, 30, 0xFFFF7010, 170, 300);
            burst(a.x, y, 10, 0xFF666666, 50, -90);
            popup("\u2716 " + a.name, a.x, y - 30, 0xFFFF6070);
            shake(3);
            sound("block.lava.extinguish", 1f, 0.7f);
        }

        @Override
        public void background(List<Shape> o) {
            rect(o, LEFT - 14, 0, RIGHT - LEFT + 28, H, 0xFF2A2026);
            rect(o, LEFT, 0, RIGHT - LEFT, H, 0xFF55464C);
            double scroll = camera % 24;
            for (int row = -1; row < 16; row++) {
                double y = 336 - row * 24 + scroll;
                rect(o, LEFT, y, RIGHT - LEFT, 2, 0xFF3A2E34);
                int shift = Math.floorMod(row + (int) (camera / 24), 2) * 20;
                for (double x = LEFT + shift; x < RIGHT; x += 40) rect(o, x, y - 22, 2, 22, 0xFF3A2E34);
            }
            for (int k = 0; k <= TOP / STEP; k++) { // the floors everyone stands on
                double y = screen(k * STEP);
                if (y < -10 || y > H) continue;
                rect(o, LEFT, y, RIGHT - LEFT, 7, 0xFFB09070);
                rect(o, LEFT, y + 7, RIGHT - LEFT, 3, 0xFF6A5040);
                if (k % 3 == 0) text(o, (int) (k * STEP * 100 / TOP) + "%", RIGHT + 34, y, 1, 0xFFFFFFFF);
            }
            double goal = screen(TOP);
            if (goal > -60) {
                for (double x = LEFT; x < RIGHT; x += 20) rect(o, x, goal, 10, 10, 0xFFFFD43C);
                rect(o, W / 2.0 - 1, goal - 46, 3, 46, 0xFFDDDDDD);
                rect(o, W / 2.0 + 2, goal - 46 + Math.sin(time * 6) * 2, 34, 18, 0xFFFF4050);
                text(o, "FINISH", W / 2.0, goal - 58, 1.4, 0xFFFFD43C);
            }
        }

        @Override
        public void foreground(List<Shape> o) {
            double level = Math.min(H + 6, screen(lava));
            for (int x = -16; x < W + 16; x += 16) {
                double wave = Math.sin(x / 34.0 + time * 3) * 5;
                rect(o, x, level + wave, 16, Math.max(0, H - level - wave + 10), 0xE8E84808);
                rect(o, x, level + wave, 16, 4, 0xFFFFC028);
                rect(o, x, level + wave + 4, 16, 6, 0xFFFF7A10);
            }
            // height map: where everyone is on the whole tower
            rect(o, 586, 70, 10, 250, 0xAA101018);
            rect(o, 586, 320 - Math.max(0, lava) / TOP * 250, 10, Math.max(0, lava) / TOP * 250, 0xFFFF7010);
            for (int i = 0; i < height.length; i++) {
                if (actors.get(i).alive) rect(o, 588, 318 - Math.max(0, Math.min(TOP, height[i])) / TOP * 250, 6, 3, 0xFFFFFFFF);
            }
            text(o, "TOP", 591, 60, 1, 0xFFFFD43C);
        }
    }

    static final class Sumo extends Elimination {
        private Actor hero, loser;
        private boolean clashed;
        private int side = 1;

        Sumo(List<String> n, Random r) {
            super("SUMO", "Two enter the ring, one flies out", n, r);
            ring(262, 118, 0);
        }

        @Override
        protected String startSound() {
            return "block.note_block.basedrum";
        }

        @Override
        protected String impactSound() {
            return "entity.firework_rocket.large_blast";
        }

        @Override
        protected void begin() {
            loser = victims.get(0);
            List<Actor> others = alive();
            others.removeAll(victims);
            hero = others.get(random.nextInt(others.size()));
            side = random.nextBoolean() ? 1 : -1;
            clashed = false;
            double[] home = {hero.x, hero.y};
            heroHome = home;
            hero.size = loser.size = 2.2 / Math.max(1, actorScale());
            hero.speed = loser.speed = 900;
            hero.walkTo(320 - side * 105, 232);
            loser.walkTo(320 + side * 105, 232);
        }

        private double[] heroHome;

        @Override
        protected void animate(double dt) {
            if (progress < 0.3) return;
            if (progress < 0.82) {
                // charge, collide and struggle back and forth
                double sway = progress < 0.45 ? 0 : Math.sin((progress - 0.45) * 28) * 34;
                hero.walkTo(320 - side * 22 + sway, 232);
                loser.walkTo(320 + side * 22 + sway, 232);
                if (!clashed && progress >= 0.45) {
                    clashed = true;
                    shake(8);
                    flash(0xFFFFFF, 0.6);
                    ring(320, 200, 90, 0xFFFFE060);
                    ring(320, 200, 55, 0xFFFFFFFF);
                    popup("CLASH!", 320, 130, 0xFFFFE060);
                    sound("block.anvil.land", 1.2f, 0.9f);
                }
                if (clashed) burst(320 + sway, 236, 1, 0xFFE8D8A0, 70, 120);
            } else {
                hero.walkTo(320 + side * 40, 232);
                loser.walkTo(320 + side * 150, 215);
            }
        }

        @Override
        protected void knockOut(Actor v) {
            shake(9);
            burst(v.x, v.y - 20, 24, 0xFFFFE070, 220, 120);
            burst(v.x, v.y, 20, 0xFFE8D8A0, 130, 200);
            popup("RING OUT!", 320, 115, 0xFFFF8040);
            fling(v);
        }

        @Override
        protected void end() {
            hero.size = 1;
            hero.speed = 500;
            hero.walkTo(heroHome[0], heroHome[1]);
        }

        @Override
        public void background(List<Shape> o) {
            disc(o, 320, 218, 122, 0xFF7A4A28);
            disc(o, 320, 212, 122, 0xFFF0DCA8);
            disc(o, 320, 212, 108, 0xFFD0A868);
            rect(o, 296, 224, 6, 30, 0xFFFFFFFF);
            rect(o, 338, 224, 6, 30, 0xFFFFFFFF);
            for (int i = 0; i < 32; i++) {
                double a = i * Math.PI / 16;
                disc(o, 320 + Math.cos(a) * 115, 212 + Math.sin(a) * 115, 5, 0xFFB08848);
            }
        }

        @Override
        public void foreground(List<Shape> o) {
            if (!running()) return;
            rect(o, 150, 62, 340, 26, 0xD0101018);
            text(o, hero.name, 232, 75, 1.3, 0xFF55DDFF);
            text(o, "VS", 320, 75, 2, 0xFFFFD43C);
            text(o, loser.name, 408, 75, 1.3, 0xFFFF6070);
            if (progress < 0.3) text(o, "HAKKEYOI!", 320, 160, 2.5, 0xFFFFFFFF);
        }
    }

    static final class Chairs extends Elimination {
        private final List<double[]> seats = new ArrayList<>();
        private double turn;

        @Override
        protected String startSound() {
            return "block.note_block.pling";
        }

        @Override
        protected String impactSound() {
            return "block.note_block.bass";
        }

        @Override
        protected void knockOut(Actor v) {
            burst(v.x, v.y - 30, 12, 0xFF60C0FF, 60, 90);
        }

        Chairs(List<String> n, Random r) {
            super("MUSICAL CHAIRS", "Find a seat when the music stops", n, r);
            ring(260, 112, 0);
        }

        @Override
        protected void begin() {
            seats.clear();
            int count = alive().size() - victims.size();
            for (int i = 0; i < count; i++) {
                double a = i * Math.PI * 2 / count;
                double spread = count == 1 ? 0 : 1;
                seats.add(new double[] {320 + Math.cos(a) * 160 * spread, 210 + Math.sin(a) * 70 * spread});
            }
        }

        @Override
        protected void animate(double dt) {
            List<Actor> in = alive();
            if (progress < 0.6) {
                turn += dt * 1.6;
                if ((int) (time * 5) != (int) ((time - dt) * 5)) {
                    float[] tune = {1f, 1.26f, 1.5f, 1.26f, 1.12f, 1.41f, 1.68f, 1.41f};
                    sound("block.note_block.pling", tune[(int) (time * 5) % tune.length], 0.5f);
                }
                for (int i = 0; i < in.size(); i++) {
                    double a = turn + i * Math.PI * 2 / in.size();
                    in.get(i).speed = 600;
                    in.get(i).walkTo(320 + Math.cos(a) * 260, 210 + Math.sin(a) * 112);
                }
                return;
            }
            in.removeAll(victims);
            for (int i = 0; i < in.size() && i < seats.size(); i++) {
                in.get(i).walkTo(seats.get(i)[0], seats.get(i)[1]);
            }
        }

        @Override
        public void background(List<Shape> o) {
            for (double[] c : seats) {
                rect(o, c[0] - 9, c[1] - 24, 4, 24, 0xFF7A4A20);
                rect(o, c[0] - 9, c[1] - 8, 18, 5, 0xFFB07030);
                rect(o, c[0] + 5, c[1] - 3, 3, 8, 0xFF7A4A20);
            }
            if (running() && progress < 0.6) text(o, "~ music ~", 320, 205, 1.5, 0xFFFFE060);
        }
    }

    static final class Boxes extends Elimination {
        @Override
        protected String startSound() {
            return "block.wooden_trapdoor.open";
        }

        @Override
        protected String impactSound() {
            return "entity.generic.explode";
        }

        @Override
        protected void knockOut(Actor v) {
            shake(7);
            burst(v.x, v.y - 14, 30, 0xFFFF9020, 190, 80);
            burst(v.x, v.y - 14, 14, 0xFF555555, 90, -40);
            fling(v);
        }

        Boxes(List<String> n, Random r) {
            super("BOMB BOXES", "Some boxes are not empty", n, r);
            grid(50, 80, 540, 250);
        }

        @Override
        public void background(List<Shape> o) {
            double s = actorScale();
            for (Actor a : actors) {
                if (!a.alive) continue;
                boolean open = running() && progress > 0.65 && victims.contains(a);
                rect(o, a.x - 11 * s, a.y - 2, 22 * s, 14 * s, open ? 0xFFD03830 : 0xFF9A6A30);
                rect(o, a.x - 11 * s, a.y - 2, 22 * s, 3, open ? 0xFFFF7060 : 0xFFC89050);
            }
        }

        @Override
        public void foreground(List<Shape> o) {
            if (!running() || progress <= 0.65) return;
            for (Actor v : victims) disc(o, v.x, v.y - 8, (progress - 0.65) * 90, 0xAAFF9020);
        }
    }

    static final class Swords extends Elimination {
        private Actor attacker;
        private double wander;

        @Override
        protected String startSound() {
            return "entity.player.attack.sweep";
        }

        @Override
        protected String impactSound() {
            return "entity.player.hurt";
        }

        @Override
        protected void knockOut(Actor v) {
            shake(3);
            burst(v.x, v.y - 16, 18, 0xFFD02030, 110, 300);
            fling(v);
        }

        Swords(List<String> n, Random r) {
            super("SWORD FIGHT", "Everyone for themselves", n, r);
            grid(40, 90, 560, 240);
        }

        @Override
        protected void begin() {
            List<Actor> others = alive();
            others.removeAll(victims);
            attacker = others.get(random.nextInt(others.size()));
            attacker.speed = 500;
        }

        @Override
        protected void animate(double dt) {
            wander -= dt;
            if (wander <= 0) {
                wander = 0.5;
                for (Actor a : alive()) {
                    if (a == attacker || victims.contains(a)) continue;
                    a.speed = 60;
                    a.walkTo(Math.max(40, Math.min(600, a.x + random.nextInt(61) - 30)),
                             Math.max(110, Math.min(335, a.y + random.nextInt(41) - 20)));
                }
            }
            attacker.walkTo(victims.get(0).x - 14, victims.get(0).y);
        }

        @Override
        public void foreground(List<Shape> o) {
            if (!running()) return;
            double s = actorScale(), x = attacker.x + 9 * s, y = attacker.y - 14 * s;
            for (int i = 0; i < 6; i++) rect(o, x + i * 2.5, y - i * 2.5, 4, 4, 0xFF80F0F0);
            rect(o, x - 3, y, 6, 6, 0xFF7A4A20);
            if (progress > 0.75) for (Actor v : victims) disc(o, v.x, v.y - 16 * s, 12, 0xAAFF3030);
        }
    }
}
