package com.starfix.giveaway.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** The twelve minigames. */
public final class Games {
    private Games() {}

    public static final String[] NAMES = {
        "Random Game", "Hot Potato", "Race", "Wheel of Fortune", "Disappearing Floor", "Tournament",
        "Russian Roulette", "Meteors", "Rising Lava", "Sumo", "Musical Chairs", "Bomb Boxes", "Sword Fight"
    };

    /** id 0 picks a random game. */
    public static Game create(int id, List<String> names, Random r) {
        if (id <= 0 || id >= NAMES.length) id = 1 + r.nextInt(NAMES.length - 1);
        Game game = switch (id) {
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
        private final int pick;
        private final double total;

        Wheel(List<String> n, Random r) {
            super("WHEEL OF FORTUNE", "Where will it stop?", n, r);
            pick = r.nextInt(actors.size());
            total = Math.PI * 2 * (6 - (double) pick / actors.size());
            ring(250, 112, 0);
        }

        @Override
        protected void tick(double dt) {
            double k = Math.max(0, Math.min(1, (time - 1.5) / 9));
            ring(250, 112, total * (1 - Math.pow(1 - k, 3)));
            int n = actors.size();
            int top = 0;
            for (int i = 1; i < n; i++) if (actors.get(i).y < actors.get(top).y) top = i;
            if (!actors.get(top).name.equals(status) && k > 0 && k < 1) sound("block.note_block.hat", 1.4f, 0.5f);
            status = actors.get(top).name;
            if (k >= 1) win(actors.get(pick));
        }

        @Override
        public void background(List<Shape> o) {
            disc(o, W / 2.0, H / 2.0 + 30, 75, 0xFFFFC93C);
            disc(o, W / 2.0, H / 2.0 + 30, 68, 0xFF5B2A9D);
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
        private Actor aimed;
        private double next;

        @Override
        protected String startSound() {
            return "block.note_block.hat";
        }

        @Override
        protected String impactSound() {
            return "entity.generic.explode";
        }

        @Override
        protected void knockOut(Actor v) {
            shake(5);
            burst(v.x, v.y - 30, 20, 0xFFD02030, 120, 250);
            fling(v);
        }

        Roulette(List<String> n, Random r) {
            super("RUSSIAN ROULETTE", "Click... click... BANG", n, r);
            ring(260, 112, 0);
        }

        @Override
        protected void begin() {
            aimed = alive().get(0);
            next = 0;
        }

        @Override
        protected void animate(double dt) {
            next -= dt;
            if (progress > 0.75) aimed = victims.get(0);
            else if (next <= 0) {
                List<Actor> in = alive();
                aimed = in.get(random.nextInt(in.size()));
                next = 0.3;
                sound("block.note_block.hat", 0.7f, 0.8f);
            }
        }

        @Override
        public void foreground(List<Shape> o) {
            if (!running()) return;
            double up = 42 * actorScale();
            rect(o, aimed.x - 9, aimed.y - up, 18, 6, 0xFF404048);
            rect(o, aimed.x - 9, aimed.y - up + 6, 7, 8, 0xFF5A3A20);
            boolean bang = progress > 0.9;
            text(o, bang ? "BANG!" : "click", W / 2.0, H / 2.0 + 30, bang ? 3 : 1.5, bang ? 0xFFFF4040 : 0xFFFFFFFF);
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

    static final class Lava extends Elimination {
        private double level = 352;

        @Override
        protected String startSound() {
            return "block.lava.pop";
        }

        @Override
        protected String impactSound() {
            return "entity.player.hurt";
        }

        @Override
        protected void knockOut(Actor v) {
            burst(v.x, 270, 26, 0xFFFF7010, 140, 260);
            burst(v.x, 260, 8, 0xFF666666, 40, -90);
        }

        Lava(List<String> n, Random r) {
            super("RISING LAVA", "Stay above the lava", n, r);
            grid(40, 70, 560, 240);
        }

        @Override
        protected void begin() {
            for (Actor v : victims) v.speed = 300;
        }

        @Override
        protected void animate(double dt) {
            level = Math.max(250, level - 6 * dt);
            if (progress > 0.45) for (Actor v : victims) v.walkTo(v.x, H + 30);
        }

        @Override
        public void background(List<Shape> o) {
            double s = actorScale();
            for (Actor a : actors) {
                if (!a.alive || (running() && progress > 0.45 && victims.contains(a))) continue;
                boolean doomed = running() && victims.contains(a);
                rect(o, a.x - 11 * s, a.y, 22 * s, 6, doomed ? 0xFFC06030 : 0xFF707888);
            }
        }

        @Override
        public void foreground(List<Shape> o) {
            rect(o, 0, level, W, H - level, 0xB0F05810);
            for (int x = 0; x < W; x += 32) rect(o, x + (time * 20) % 32, level - 3, 16, 3, 0xFFFFB020);
        }
    }

    static final class Sumo extends Elimination {
        private Actor pusher;

        @Override
        protected String startSound() {
            return "entity.player.attack.sweep";
        }

        @Override
        protected String impactSound() {
            return "entity.slime.squish";
        }

        @Override
        protected void knockOut(Actor v) {
            shake(4);
            burst(v.x, v.y, 14, 0xFFE8D8A0, 90, 120);
            fling(v);
        }

        Sumo(List<String> n, Random r) {
            super("SUMO", "Don't get pushed out of the ring", n, r);
            grid(170, 110, 300, 190);
        }

        @Override
        protected void begin() {
            List<Actor> others = alive();
            others.removeAll(victims);
            pusher = others.get(random.nextInt(others.size()));
            pusher.speed = 420;
        }

        @Override
        protected void animate(double dt) {
            Actor v = victims.get(0);
            if (progress < 0.5) {
                pusher.walkTo(v.x - 8, v.y);
                return;
            }
            for (Actor a : victims) {
                double angle = Math.atan2(a.y - 210, a.x - 320);
                a.speed = 380;
                a.walkTo(320 + Math.cos(angle) * 260, 210 + Math.sin(angle) * 190);
            }
            pusher.walkTo(320 + (v.x - 320) * 0.6, 210 + (v.y - 210) * 0.6);
        }

        @Override
        protected void end() {
            pusher.walkTo(220 + random.nextInt(200), 150 + random.nextInt(130));
        }

        @Override
        public void background(List<Shape> o) {
            disc(o, 320, 210, 145, 0xFFE8D8A0);
            disc(o, 320, 210, 135, 0xFFC8A060);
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
