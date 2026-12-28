package com.starfix.giveaway.core;

import java.util.List;
import java.util.Random;

/** Games 13 to 22. */
final class MoreGames {
    private MoreGames() {}

    static Game create(int id, List<String> n, Random r) {
        return switch (id) {
            case 13 -> new BoatRace(n, r);
            case 14 -> new Shark(n, r);
            case 15 -> new Tornado(n, r);
            case 16 -> new Anvils(n, r);
            case 17 -> new Ufo(n, r);
            case 18 -> new Cannons(n, r);
            case 19 -> new Lightning(n, r);
            case 20 -> new Snowballs(n, r);
            case 21 -> new Balloons(n, r);
            default -> new Rockets(n, r);
        };
    }

    static final class BoatRace extends Game {
        private final double[] pace;
        private double change, wake;

        BoatRace(List<String> n, Random r) {
            super("BOAT RACE", "Row to the finish line", n, r);
            pace = new double[actors.size()];
            double step = 255.0 / actors.size();
            for (int i = 0; i < actors.size(); i++) actors.get(i).place(40, 80 + step * (i + 0.8));
        }

        @Override
        public double actorScale() {
            return Math.max(0.55, Math.min(1.3, 255.0 / actors.size() / 24));
        }

        @Override
        protected void tick(double dt) {
            change -= dt;
            if (change <= 0) {
                change = 0.6;
                for (int i = 0; i < pace.length; i++) pace[i] = 15 + random.nextDouble() * 80;
                sound("entity.boat.paddle_water", 0.9f + fx.nextFloat() * 0.3f, 1f);
            }
            wake -= dt;
            Actor first = null;
            for (int i = 0; i < pace.length; i++) {
                Actor a = actors.get(i);
                a.place(a.x + pace[i] * dt, a.y);
                if (wake <= 0) burst(a.x - 18 * actorScale(), a.y, 2, 0xFFE8F8FF, 30, 60);
                if (first == null || a.x > first.x) first = a;
            }
            if (wake <= 0) wake = 0.12;
            status = first.name + " is in the lead";
            if (first.x >= 590) {
                ring(first.x, first.y, 80, 0xFFFFFFFF);
                burst(first.x, first.y, 40, 0xFFB0E8FF, 200, 250);
                sound("entity.generic.splash", 1f, 1f);
                win(first);
            }
        }

        @Override
        public void background(List<Shape> o) {
            for (int i = 0; i <= pace.length && pace.length <= 16; i++) { // lane ropes
                double y = 80 + 255.0 / pace.length * (i + 0.3);
                for (double x = 20; x < 590; x += 26) disc(o, x, y, 2, 0xFFFF8040);
            }
            for (int y = 72; y < 350; y += 14) {
                rect(o, 600, y, 7, 7, 0xFFFFFFFF);
                rect(o, 607, y + 7, 7, 7, 0xFF202020);
            }
        }

        @Override
        public void foreground(List<Shape> o) {
            double s = actorScale();
            for (int i = 0; i < actors.size(); i++) {
                Actor a = actors.get(i);
                double bob = Math.sin(time * 6 + i) * 1.5, y = a.y - 9 * s + bob;
                rect(o, a.x - 18 * s, y, 36 * s, 6 * s, 0xFFA8702C);
                rect(o, a.x - 14 * s, y + 6 * s, 28 * s, 4 * s, 0xFF7A4C1C);
                rect(o, a.x + 18 * s, y + s, 5 * s, 3 * s, 0xFFA8702C);
                double oar = Math.sin(time * 9 + i) * 8 * s;
                for (int k = 0; k < 4; k++) rect(o, a.x - 2 + oar * k / 4, y + k * 3 * s, 3, 3, 0xFFE0C080);
            }
        }
    }

    static final class Shark extends Elimination {
        Shark(List<String> n, Random r) {
            super("SHARK ATTACK", "Stay on your raft", n, r);
            grid(50, 80, 540, 255);
        }

        @Override
        protected String startSound() {
            return "block.note_block.basedrum";
        }

        @Override
        protected String impactSound() {
            return "entity.generic.splash";
        }

        @Override
        protected void knockOut(Actor v) {
            shake(7);
            burst(v.x, v.y, 30, 0xFFC0ECFF, 180, 300);
            burst(v.x, v.y - 10, 8, 0xFFD02030, 80, 200);
            ring(v.x, v.y, 45, 0xFFFFFFFF);
            fling(v);
        }

        @Override
        public void background(List<Shape> o) {
            double s = actorScale();
            for (Actor a : actors) {
                if (!a.alive) continue;
                for (int k = -1; k <= 1; k++) rect(o, a.x + k * 8 * s - 4 * s, a.y - 2, 7 * s, 9 * s, 0xFFB0803C);
                rect(o, a.x - 13 * s, a.y + 2 * s, 26 * s, 2, 0xFF604018);
            }
        }

        @Override
        public void foreground(List<Shape> o) {
            if (!running()) return;
            for (Actor v : victims) {
                if (progress < 0.7) { // the fin circles closer and closer
                    double a = time * 7, r = 55 * (1 - progress);
                    double x = v.x + Math.cos(a) * r, y = v.y + 6 + Math.sin(a) * r * 0.4;
                    for (int k = 0; k < 6; k++) rect(o, x - 6 + k, y - k * 3, 14 - k * 2, 3, 0xFF556878);
                    rect(o, x - 10, y + 1, 22, 2, 0xAAFFFFFF);
                } else {
                    double jump = (progress - 0.7) / 0.3 * 22;
                    disc(o, v.x, v.y + 14 - jump, 15, 0xFF607888);
                    disc(o, v.x, v.y + 18 - jump, 10, 0xFFD8E0E8);
                    for (int k = -2; k <= 2; k++) rect(o, v.x + k * 5 - 2, v.y + 2 - jump, 4, 6, 0xFFFFFFFF);
                    disc(o, v.x - 8, v.y + 8 - jump, 2, 0xFF101010);
                    disc(o, v.x + 8, v.y + 8 - jump, 2, 0xFF101010);
                }
            }
        }
    }

    static final class Tornado extends Elimination {
        private double x = 320, y = 200;

        Tornado(List<String> n, Random r) {
            super("TORNADO", "Hold on tight", n, r);
            grid(50, 90, 540, 245);
        }

        @Override
        protected String startSound() {
            return "item.elytra.flying";
        }

        @Override
        protected String impactSound() {
            return "entity.breeze.wind_burst";
        }

        @Override
        protected void knockOut(Actor v) {
            shake(6);
            burst(v.x, v.y - 10, 26, 0xFFC8B890, 190, -60);
            fling(v);
        }

        @Override
        protected void always(double dt) {
            Actor v = running() ? victims.get(0) : null;
            double tx = v != null ? v.x : 320 + Math.sin(time) * 220, ty = v != null ? v.y : 215 + Math.cos(time * 1.3) * 90;
            x += (tx - x) * Math.min(1, dt * 4);
            y += (ty - y) * Math.min(1, dt * 4);
        }

        @Override
        public void foreground(List<Shape> o) {
            for (int k = 0; k < 14; k++) {
                double w = 8 + k * 4.5, sway = Math.sin(time * 9 + k * 0.6) * (2 + k);
                rect(o, x - w / 2 + sway, y - k * 9, w, 7, k % 2 == 0 ? 0x99C8C8D0 : 0x99989AA8);
            }
            for (int i = 0; i < 14; i++) {
                double a = time * 8 + i, h = (i * 9 + time * 40) % 120;
                rect(o, x + Math.cos(a) * (8 + h * 0.3), y - h + Math.sin(a) * 6, 4, 4, 0xFF7A6040);
            }
        }
    }

    static final class Anvils extends Elimination {
        Anvils(List<String> n, Random r) {
            super("ANVIL DROP", "Look up!", n, r);
            grid(50, 90, 540, 245);
        }

        @Override
        protected String startSound() {
            return "block.chain.break";
        }

        @Override
        protected String impactSound() {
            return "block.anvil.land";
        }

        @Override
        protected void knockOut(Actor v) {
            shake(9);
            ring(v.x, v.y, 50, 0xFFE0E0E0);
            burst(v.x, v.y, 26, 0xFFB0B0B8, 170, 200);
        }

        @Override
        public void background(List<Shape> o) {
            if (!running()) return;
            for (Actor v : victims) disc(o, v.x, v.y, 4 + 12 * progress, 0x77000000);
        }

        @Override
        public void foreground(List<Shape> o) {
            if (!running()) return;
            double s = actorScale(), k = progress * progress * progress;
            for (Actor v : victims) {
                double top = -40 + (v.y - 24 * s + 40) * k, x = v.x + (progress < 0.6 ? Math.sin(time * 30) * 2 : 0);
                rect(o, x - 1, 0, 2, Math.max(0, top), progress < 0.6 ? 0xFF707078 : 0x00000000);
                rect(o, x - 14 * s, top, 28 * s, 7 * s, 0xFF484850);
                rect(o, x - 14 * s, top, 28 * s, 2, 0xFF9098A0);
                rect(o, x - 6 * s, top + 7 * s, 12 * s, 6 * s, 0xFF34343C);
                rect(o, x - 11 * s, top + 13 * s, 22 * s, 6 * s, 0xFF484850);
            }
        }
    }

    static final class Ufo extends Elimination {
        private double x = 320, y = 70;
        private double[] ground;

        Ufo(List<String> n, Random r) {
            super("UFO ABDUCTION", "Don't get beamed up", n, r);
            grid(50, 110, 540, 225);
        }

        @Override
        protected String startSound() {
            return "block.beacon.activate";
        }

        @Override
        protected String impactSound() {
            return "entity.enderman.teleport";
        }

        @Override
        protected void begin() {
            ground = new double[victims.size()];
            for (int i = 0; i < ground.length; i++) ground[i] = victims.get(i).y;
        }

        @Override
        protected void animate(double dt) {
            if (progress < 0.45) return;
            double lift = (progress - 0.45) / 0.55;
            for (int i = 0; i < victims.size(); i++) {
                Actor v = victims.get(i);
                v.place(v.x, ground[i] + (78 - ground[i]) * lift * lift);
            }
        }

        @Override
        protected void always(double dt) {
            double tx = running() ? victims.get(0).x : 320 + Math.sin(time * 1.1) * 200;
            x += (tx - x) * Math.min(1, dt * 7);
            y = 66 + Math.sin(time * 4) * 4;
        }

        @Override
        protected void knockOut(Actor v) {
            flash(0x60FF80, 0.5);
            burst(v.x, 74, 30, 0xFF80FF90, 160, 0);
            ring(v.x, 74, 55, 0xFF80FF90);
        }

        private void saucer(List<Shape> o, double cx, double cy) {
            disc(o, cx, cy - 8, 11, 0xCC80E8FF);
            for (int k = 0; k < 6; k++) rect(o, cx - 16 - k * 4, cy - 6 + k * 2, 32 + k * 8, 2, 0xFF9098B0);
            rect(o, cx - 40, cy + 6, 80, 4, 0xFF606880);
            for (int i = 0; i < 7; i++) disc(o, cx - 33 + i * 11, cy + 8, 2, ((int) (time * 8) + i) % 2 == 0 ? 0xFFFFE040 : 0xFFFF4080);
        }

        @Override
        public void foreground(List<Shape> o) {
            if (running()) {
                for (Actor v : victims) {
                    double top = 74, bottom = ground == null ? v.y : ground[victims.indexOf(v)];
                    for (double row = top; row < bottom + 4; row += 6) {
                        double w = 10 + (row - top) * 0.09;
                        rect(o, v.x - w, row, w * 2, 6, ((int) (row / 6 - time * 12)) % 2 == 0 ? 0x5560FF80 : 0x3360FF80);
                    }
                    if (v != victims.get(0)) saucer(o, v.x, 66);
                }
            }
            saucer(o, x, y);
        }
    }

    static final class Cannons extends Elimination {
        Cannons(List<String> n, Random r) {
            super("CANNON BLAST", "Incoming!", n, r);
            grid(110, 90, 480, 245);
        }

        @Override
        protected String startSound() {
            return "entity.tnt.primed";
        }

        @Override
        protected String impactSound() {
            return "entity.generic.explode";
        }

        @Override
        protected void begin() {
            sound("entity.firework_rocket.large_blast", 0.6f, 1f);
        }

        @Override
        protected void knockOut(Actor v) {
            shake(8);
            burst(v.x, v.y - 14, 30, 0xFFFF9020, 190, 100);
            burst(v.x, v.y, 18, 0xFFE8D090, 150, 250);
            ring(v.x, v.y - 14, 45, 0xFFFFD040);
            fling(v);
        }

        @Override
        public void foreground(List<Shape> o) {
            double kick = running() && progress < 0.15 ? -8 : 0;
            for (int i = 0; i < 3; i++) {
                double cy = 130 + i * 85;
                for (int k = 0; k < 5; k++) disc(o, 34 + kick + k * 8, cy - k * 4, 11 - k * 0.6, 0xFF303038);
                disc(o, 34 + kick, cy + 10, 11, 0xFF6A4020);
                disc(o, 34 + kick, cy + 10, 4, 0xFF301808);
                if (running() && progress < 0.2) disc(o, 76, cy - 18, 12, 0xCCFFB030);
            }
            if (!running()) return;
            for (Actor v : victims) {
                double fromY = 112 + Math.floorMod(v.name.hashCode(), 3) * 85;
                for (int t = 4; t >= 0; t--) {
                    double k = Math.max(0, progress - t * 0.03);
                    double bx = 70 + (v.x - 70) * k, by = fromY + (v.y - 16 - fromY) * k - Math.sin(k * Math.PI) * 90;
                    disc(o, bx, by, t == 0 ? 8 : 6 - t, t == 0 ? 0xFF18181C : 0x77888888);
                }
            }
        }
    }

    static final class Lightning extends Elimination {
        private double strike;

        Lightning(List<String> n, Random r) {
            super("LIGHTNING STORM", "Don't be the tallest thing around", n, r);
            grid(50, 110, 540, 225);
        }

        @Override
        protected String startSound() {
            return "item.trident.thunder";
        }

        @Override
        protected String impactSound() {
            return "entity.lightning_bolt.thunder";
        }

        @Override
        protected void knockOut(Actor v) {
            strike = 0.35;
            struck.add(new double[] {v.x, v.y});
            flash(0xFFFFFF, 1);
            shake(9);
            burst(v.x, v.y - 14, 30, 0xFFFFF080, 200, 150);
            burst(v.x, v.y - 14, 10, 0xFF505050, 50, -80);
            ring(v.x, v.y, 50, 0xFFB0E0FF);
            fling(v);
        }

        private final java.util.List<double[]> struck = new java.util.ArrayList<>();

        @Override
        protected void always(double dt) {
            if (strike > 0) {
                strike -= dt;
                if (strike <= 0) struck.clear();
            }
        }

        @Override
        public void foreground(List<Shape> o) {
            if (running()) {
                for (Actor v : victims) { // warning sparks
                    double r = 24 * (1 - progress) + 6;
                    for (int i = 0; i < 6; i++) {
                        double a = time * 9 + i * Math.PI / 3;
                        rect(o, v.x + Math.cos(a) * r, v.y + Math.sin(a) * r * 0.4, 3, 3, 0xFFFFF060);
                    }
                }
            }
            for (double[] p : struck) {
                double x = p[0];
                for (double row = 54; row < p[1]; row += 12) {
                    double nx = p[0] + (row + 24 < p[1] ? ((int) (row * 7 + time * 30) % 21) - 10 : 0);
                    for (int k = 0; k < 4; k++) rect(o, x + (nx - x) * k / 4 - 3, row + k * 3, 7, 4, 0xFFFFF8A0);
                    x = nx;
                }
            }
        }
    }

    static final class Snowballs extends Elimination {
        private Actor thrower;
        private final java.util.List<double[]> snowmen = new java.util.ArrayList<>();

        Snowballs(List<String> n, Random r) {
            super("SNOWBALL FIGHT", "Get hit and you freeze", n, r);
            grid(50, 90, 540, 245);
        }

        @Override
        protected String startSound() {
            return "entity.snowball.throw";
        }

        @Override
        protected String impactSound() {
            return "block.powder_snow.break";
        }

        @Override
        protected void begin() {
            List<Actor> others = alive();
            others.removeAll(victims);
            thrower = others.get(random.nextInt(others.size()));
        }

        @Override
        protected void knockOut(Actor v) {
            snowmen.add(new double[] {v.x, v.y});
            shake(4);
            burst(v.x, v.y - 16, 30, 0xFFFFFFFF, 150, 200);
            ring(v.x, v.y - 16, 34, 0xFFB8E8FF);
            sound("block.glass.break", 1.2f, 0.7f);
        }

        @Override
        public void background(List<Shape> o) {
            double s = actorScale();
            for (double[] p : snowmen) {
                disc(o, p[0], p[1] - 7 * s, 9 * s, 0xFFF4FAFF);
                disc(o, p[0], p[1] - 19 * s, 7 * s, 0xFFF4FAFF);
                disc(o, p[0], p[1] - 29 * s, 5 * s, 0xFFF4FAFF);
                rect(o, p[0], p[1] - 29 * s, 6 * s, 2, 0xFFFF8020);
                rect(o, p[0] - 4, p[1] - 31 * s, 2, 2, 0xFF202020);
                rect(o, p[0] + 2, p[1] - 31 * s, 2, 2, 0xFF202020);
                rect(o, p[0] - 6 * s, p[1] - 25 * s, 12 * s, 2, 0xFFD03040);
            }
        }

        @Override
        public void foreground(List<Shape> o) {
            if (!running()) return;
            for (Actor v : victims) {
                for (int t = 3; t >= 0; t--) {
                    double k = Math.max(0, progress - t * 0.04);
                    double x = thrower.x + (v.x - thrower.x) * k;
                    double y = thrower.y - 20 + (v.y - thrower.y) * k - Math.sin(k * Math.PI) * 50;
                    disc(o, x, y, t == 0 ? 7 : 5 - t, t == 0 ? 0xFFFFFFFF : 0x99E0F0FF);
                }
            }
        }
    }

    static final class Balloons extends Elimination {
        Balloons(List<String> n, Random r) {
            super("BALLOON POP", "Lose your balloon and you're out", n, r);
            grid(50, 110, 540, 225);
        }

        @Override
        protected String startSound() {
            return "block.note_block.harp";
        }

        @Override
        protected String impactSound() {
            return "entity.firework_rocket.blast";
        }

        private int color(Actor a) {
            int[] c = {0xFFFF4060, 0xFF40A0FF, 0xFF50D060, 0xFFFFC030, 0xFFC060FF};
            return c[Math.floorMod(a.name.hashCode(), c.length)];
        }

        @Override
        protected void knockOut(Actor v) {
            double y = v.y - 46 * actorScale();
            burst(v.x, y, 36, color(v), 200, 160);
            ring(v.x, y, 40, 0xFFFFFFFF);
            popup("POP!", v.x, y - 10, 0xFFFFE060);
            shake(3);
            fling(v);
        }

        @Override
        public void foreground(List<Shape> o) {
            double s = actorScale();
            for (int i = 0; i < actors.size(); i++) {
                Actor a = actors.get(i);
                if (!a.alive) continue;
                boolean doomed = running() && victims.contains(a);
                double x = a.x + Math.sin(time * 2 + i) * 3 + (doomed ? Math.sin(time * 40) * 2 : 0);
                double y = a.y - 46 * s + Math.sin(time * 3 + i) * 2;
                for (int k = 0; k < 4; k++) rect(o, a.x + 6 * s + (x - a.x - 6 * s) * k / 4, a.y - 16 * s + (y + 8 * s - a.y + 16 * s) * k / 4, 1, 5 * s, 0xFFEEEEEE);
                disc(o, x, y, (doomed ? 7 + progress * 5 : 7) * s, color(a));
                disc(o, x - 2 * s, y - 2 * s, 2 * s, 0xAAFFFFFF);
            }
        }
    }

    static final class Rockets extends Elimination {
        private double[] ground;
        private double puff;

        Rockets(List<String> n, Random r) {
            super("ROCKET RIDE", "Some seats have a rocket under them", n, r);
            grid(50, 100, 540, 235);
        }

        @Override
        protected String startSound() {
            return "item.flintandsteel.use";
        }

        @Override
        protected String impactSound() {
            return "entity.firework_rocket.large_blast";
        }

        @Override
        protected void begin() {
            ground = new double[victims.size()];
            for (int i = 0; i < ground.length; i++) ground[i] = victims.get(i).y;
        }

        @Override
        protected void animate(double dt) {
            puff -= dt;
            if (progress < 0.4) {
                shake(1.5);
                return;
            }
            double k = (progress - 0.4) / 0.6;
            for (int i = 0; i < victims.size(); i++) {
                Actor v = victims.get(i);
                v.place(v.x, ground[i] + (45 - ground[i]) * k * k);
                if (puff <= 0) {
                    burst(v.x, v.y + 8, 5, 0xFFFFA030, 70, 200);
                    burst(v.x, v.y + 14, 2, 0xFFBBBBBB, 30, -20);
                }
            }
            if (puff <= 0) {
                puff = 0.06;
                sound("entity.firework_rocket.launch", 1f, 0.4f);
            }
        }

        @Override
        protected void knockOut(Actor v) {
            flash(0xFFB040, 0.5);
            burst(v.x, 60, 50, 0xFFFFD43C, 220, 90);
            burst(v.x, 60, 30, 0xFFFF4F6D, 150, 90);
            ring(v.x, 60, 70, 0xFFFFFFFF);
        }

        @Override
        public void background(List<Shape> o) {
            double s = actorScale();
            for (Actor a : actors) {
                if (a.alive) rect(o, a.x - 11 * s, a.y - 1, 22 * s, 5, 0xFF8890A0);
            }
        }

        @Override
        public void foreground(List<Shape> o) {
            if (!running()) return;
            double s = actorScale();
            for (Actor v : victims) {
                rect(o, v.x - 13 * s, v.y - 16 * s, 6 * s, 18 * s, 0xFFE0E4F0);
                rect(o, v.x + 7 * s, v.y - 16 * s, 6 * s, 18 * s, 0xFFE0E4F0);
                rect(o, v.x - 12 * s, v.y - 20 * s, 4 * s, 4 * s, 0xFFFF4050);
                rect(o, v.x + 8 * s, v.y - 20 * s, 4 * s, 4 * s, 0xFFFF4050);
                if (progress > 0.4) {
                    double f = 8 + Math.sin(time * 50) * 4;
                    rect(o, v.x - 12 * s, v.y + 2 * s, 4 * s, f * s, 0xFFFFB020);
                    rect(o, v.x + 8 * s, v.y + 2 * s, 4 * s, f * s, 0xFFFFB020);
                }
            }
        }
    }
}
