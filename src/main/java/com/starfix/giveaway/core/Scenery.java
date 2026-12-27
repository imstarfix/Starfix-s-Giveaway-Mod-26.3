package com.starfix.giveaway.core;

import com.starfix.giveaway.core.Game.Kind;
import com.starfix.giveaway.core.Game.Shape;
import java.util.List;

/** An animated background for each game. Theme numbers match Games.NAMES. */
public final class Scenery {
    private Scenery() {}

    private static final int W = Game.W, H = Game.H;

    /** Colour at the top of the screen. */
    public static int top(int theme) {
        return new int[] {0, 0xFF4FA8F0, 0xFF6EC6FF, 0xFF1A0836, 0xFF05051A, 0xFF7A5A44, 0xFF24140E,
            0xFF070B22, 0xFF120808, 0xFFFFB7D0, 0xFF160826, 0xFF3A2A22, 0xFF3B2060}[theme];
    }

    /** Colour at the bottom of the screen. */
    public static int bottom(int theme) {
        return new int[] {0, 0xFFBDE6FF, 0xFFCDEBFF, 0xFF4A1466, 0xFF241048, 0xFF3C2A20, 0xFF120A08,
            0xFF2A2050, 0xFF3C1008, 0xFFFFE8D0, 0xFF3A0E52, 0xFF1E1410, 0xFFFF8A50}[theme];
    }

    public static void draw(int theme, double t, List<Shape> o) {
        switch (theme) {
            case 1 -> meadow(t, o);
            case 2 -> stadium(t, o);
            case 3 -> casino(t, o);
            case 4 -> space(t, o);
            case 5 -> colosseum(t, o);
            case 6 -> saloon(t, o);
            case 7 -> night(t, o);
            case 8 -> cave(t, o);
            case 9 -> sakura(t, o);
            case 10 -> disco(t, o);
            case 11 -> warehouse(o);
            default -> castle(t, o);
        }
    }

    private static void rect(List<Shape> o, double x, double y, double w, double h, int c) {
        o.add(new Shape(Kind.RECT, x, y, w, h, c, null));
    }

    private static void disc(List<Shape> o, double x, double y, double r, int c) {
        o.add(new Shape(Kind.DISC, x, y, r, r, c, null));
    }

    /** Stable pseudo random number in [0, n) for decoration number i. */
    private static int noise(int i, int n) {
        int h = i * 0x9E3779B1;
        h ^= h >>> 15;
        h *= 0x85EBCA6B;
        h ^= h >>> 13;
        return Math.floorMod(h, n);
    }

    private static void clouds(double t, List<Shape> o) {
        for (int i = 0; i < 5; i++) {
            double x = (noise(i, W) + t * (6 + i * 2)) % (W + 120) - 60, y = 55 + noise(i + 20, 50);
            rect(o, x, y, 60, 14, 0xCCFFFFFF);
            rect(o, x + 12, y - 9, 34, 9, 0xCCFFFFFF);
        }
    }

    private static void meadow(double t, List<Shape> o) {
        disc(o, 575, 75, 26, 0x55FFF0A0);
        disc(o, 575, 75, 18, 0xFFFFE45C);
        clouds(t, o);
        for (int x = 0; x < W; x += 8) {
            double h = 30 + Math.sin(x / 70.0) * 14 + Math.sin(x / 23.0) * 4;
            rect(o, x, 130 - h, 8, h, 0xFF6FBE5A);
        }
        for (int y = 130; y < H; y += 23) rect(o, 0, y, W, 23, y / 23 % 2 == 0 ? 0xFF4E9A3C : 0xFF478F37);
        for (int i = 0; i < 45; i++) {
            int x = noise(i, W), y = 140 + noise(i + 99, 210);
            double sway = Math.sin(t * 2 + i) * 1.5;
            rect(o, x, y, 2, 6, 0xFF2F6E26);
            rect(o, x - 2 + sway, y - 4, 6, 5, i % 3 == 0 ? 0xFFFF6090 : i % 3 == 1 ? 0xFFFFE050 : 0xFFFFFFFF);
        }
    }

    private static void stadium(double t, List<Shape> o) {
        rect(o, 0, 50, W, 300, 0xFF3F8A3A);
        rect(o, 0, 4, W, 54, 0xFF555C6E);
        for (int i = 0; i < 260; i++) {
            int x = (i % 65) * 10 + noise(i, 4), row = i / 65;
            double jump = Math.max(0, Math.sin(t * 6 + noise(i, 60))) * 3;
            int c = 0xFF000000 | noise(i + 7, 0xFFFFFF) | 0x404040;
            rect(o, x, 14 + row * 11 - jump, 6, 8, c);
            rect(o, x + 1, 10 + row * 11 - jump, 4, 4, 0xFFE0B090);
        }
        rect(o, 0, 56, W, 4, 0xFFFFFFFF);
    }

    private static void casino(double t, List<Shape> o) {
        for (int i = 0; i < 4; i++) {
            double x = 80 + i * 160 + Math.sin(t * 0.8 + i * 1.7) * 60;
            for (int k = 0; k < 12; k++) rect(o, x - 4 - k * 5 + (x - 320) * -k / 40.0, k * 30, 8 + k * 10, 30, 0x0CFFFFFF);
        }
        for (int i = 0; i < 64; i++) {
            boolean on = (i + (int) (t * 4)) % 2 == 0;
            disc(o, i * 10 + 5, 58, 3, on ? 0xFFFFE060 : 0xFF6A4A20);
            disc(o, i * 10 + 5, 344, 3, on ? 0xFF6A4A20 : 0xFFFFE060);
        }
    }

    private static void stars(double t, List<Shape> o, int count, int height) {
        for (int i = 0; i < count; i++) {
            int size = Math.sin(t * 2 + i) > 0.6 ? 3 : 2;
            rect(o, noise(i, W), noise(i + 500, height), size, size, i % 5 == 0 ? 0xFFAAD0FF : 0xFFFFFFFF);
        }
    }

    private static void space(double t, List<Shape> o) {
        stars(t, o, 110, H);
        disc(o, 80, 300, 34, 0xFF6A4AB0);
        disc(o, 72, 290, 24, 0xFF8260C8);
        double x = (t * 130) % 1400;
        for (int k = 0; k < 8; k++) rect(o, x - k * 7, 60 + x * 0.15 - k, 6, 2, (200 - k * 22) << 24 | 0xFFFFFF);
    }

    private static void colosseum(double t, List<Shape> o) {
        rect(o, 0, 55, W, 100, 0xFFB09878);
        for (int x = 12; x < W; x += 52) {
            disc(o, x + 17, 90, 17, 0xFF4A382C);
            rect(o, x, 90, 34, 45, 0xFF4A382C);
        }
        rect(o, 0, 140, W, 10, 0xFF8A7458);
        rect(o, 0, 150, W, H - 150, 0xFFD6B878);
        for (int i = 0; i < 90; i++) rect(o, noise(i, W), 155 + noise(i + 50, 200), 4, 2, 0xFFB89858);
        for (int i = 0; i < 2; i++) {
            int x = 90 + i * 460;
            rect(o, x - 14, 55, 28, 55, 0xFFB02030);
            rect(o, x - 4, 68, 8, 20, 0xFFFFD040);
            rect(o, x + (i == 0 ? 80 : -80), 110, 5, 45, 0xFF5A3A20);
            disc(o, x + (i == 0 ? 82 : -78), 104 + Math.sin(t * 13 + i) * 2, 9, 0xCCFF8020);
            disc(o, x + (i == 0 ? 82 : -78), 106, 5, 0xFFFFE060);
        }
    }

    private static void saloon(double t, List<Shape> o) {
        for (int x = 0; x < W; x += 40) {
            rect(o, x, 0, 38, H, x / 40 % 2 == 0 ? 0xFF4A2C1A : 0xFF432817);
            rect(o, x + 6, noise(x, H), 26, 2, 0xFF2E1A0E);
        }
        double x = 320 + Math.sin(t * 1.4) * 22;
        disc(o, x, 215, 140, 0x14FFD890);
        disc(o, x, 215, 95, 0x18FFD890);
        rect(o, x - 1, 0, 2, 56, 0xFF111111);
        rect(o, x - 12, 56, 24, 7, 0xFF222222);
        disc(o, x, 66, 5, 0xFFFFF0B0);
    }

    private static void night(double t, List<Shape> o) {
        stars(t, o, 90, 210);
        disc(o, 90, 85, 26, 0x33C8D8FF);
        disc(o, 90, 85, 20, 0xFFE8EEFF);
        disc(o, 82, 80, 5, 0xFFC0C8E0);
        for (int x = 0; x < W; x += 8) {
            double h = 45 + Math.abs((x % 220) - 110) * 0.6;
            rect(o, x, 250 - h, 8, h + 10, 0xFF1C1838);
        }
        rect(o, 0, 255, W, H - 255, 0xFF33283C);
        for (int i = 0; i < 16; i++) disc(o, noise(i, W), 270 + noise(i + 31, 85), 5 + noise(i + 9, 7), 0xFF251C2E);
    }

    private static void cave(double t, List<Shape> o) {
        for (int i = 0; i < 70; i++) rect(o, noise(i, W), noise(i + 77, H), 28, 16, 0xFF261410);
        for (int i = 0; i < 16; i++) {
            int x = i * 42 + noise(i, 20), len = 20 + noise(i + 3, 45);
            for (int k = 0; k < 5; k++) rect(o, x + k * 2, k * len / 5.0, 20 - k * 4, len / 5.0 + 1, 0xFF3A2A28);
        }
        for (int k = 0; k < 6; k++) rect(o, 0, 240 + k * 20, W, 20, (18 + k * 16) << 24 | 0xFF5008);
        for (int i = 0; i < 30; i++) {
            double y = H - (t * (20 + noise(i, 30)) + noise(i + 5, H)) % 260;
            rect(o, noise(i + 11, W) + Math.sin(t + i) * 8, y, 3, 3, 0xFFFFA030);
        }
    }

    private static void sakura(double t, List<Shape> o) {
        disc(o, 500, 95, 30, 0xFFFF8070);
        for (int y = 0; y < 100; y += 4) rect(o, 320 - y * 2.2, 90 + y, y * 4.4, 4, y < 26 ? 0xFFFFFFFF : 0xFF8878A8);
        rect(o, 0, 188, W, H - 188, 0xFF8FBF6A);
        for (int i = 0; i < 2; i++) {
            int x = i == 0 ? 55 : 585;
            rect(o, x - 7, 140, 14, 120, 0xFF5A3428);
            disc(o, x, 120, 44, 0xFFFF9EC0);
            disc(o, x - 32, 142, 26, 0xFFFFB4D0);
            disc(o, x + 32, 140, 28, 0xFFF888B0);
        }
        for (int i = 0; i < 40; i++) {
            double y = (t * (18 + noise(i, 18)) + noise(i + 2, H)) % H;
            rect(o, (noise(i, W) + y * 0.4 + Math.sin(t * 2 + i) * 9) % W, y, 4, 3, 0xFFFFC0DA);
        }
    }

    private static void disco(double t, List<Shape> o) {
        int[] colors = {0xFF8A2A60, 0xFF2A5A8A, 0xFF7A6A20, 0xFF2A7A4A, 0xFF5A2A8A};
        int beat = (int) (t * 2.5);
        for (int row = 0; row < 6; row++) {
            for (int col = 0; col < 16; col++) {
                rect(o, col * 40 + 1, 120 + row * 40 + 1, 38, 38, colors[noise(row * 16 + col + beat * 101, 5)]);
            }
        }
        rect(o, 319, 0, 2, 62, 0xFF888888);
        disc(o, 320, 76, 17, 0xFFB8C0D0);
        for (int i = 0; i < 12; i++) rect(o, 308 + noise(i + beat, 22), 64 + noise(i + 40 + beat, 22), 3, 3, 0xFFFFFFFF);
        for (int i = 0; i < 24; i++) {
            double a = t * 0.7 + i * 0.262;
            disc(o, 320 + Math.cos(a) * (120 + noise(i, 190)), 120 + Math.sin(a) * 60, 3, 0x88FFFFFF);
        }
    }

    private static void warehouse(List<Shape> o) {
        for (int row = 0; row * 16 < 230; row++) {
            for (int x = -(row % 2) * 16; x < W; x += 32) {
                rect(o, x + 1, row * 16 + 1, 30, 14, noise(row * 40 + x, 3) == 0 ? 0xFF5E3A30 : 0xFF54342C);
            }
        }
        for (int x = 0; x < W; x += 80) {
            rect(o, x + 8, 100, 64, 5, 0xFF33251C);
            rect(o, x + 16, 80, 20, 20, 0xFF8A6030);
            rect(o, x + 42, 86, 16, 14, 0xFF7A5428);
        }
        rect(o, 0, 228, W, H - 228, 0xFF5C5C64);
        for (int x = 0; x < W; x += 40) rect(o, x, 228, 20, 8, 0xFFE8C030);
    }

    private static void castle(double t, List<Shape> o) {
        disc(o, 320, 185, 55, 0xFFFFC060);
        clouds(t, o);
        rect(o, 60, 130, 520, 80, 0xFF3A2440);
        for (int x = 60; x < 580; x += 26) rect(o, x, 120, 14, 12, 0xFF3A2440);
        for (int x : new int[] {45, 180, 430, 555}) {
            rect(o, x, 85, 42, 125, 0xFF2E1C36);
            for (int k = 0; k < 3; k++) rect(o, x + k * 16, 76, 10, 10, 0xFF2E1C36);
            rect(o, x + 16, 105, 9, 16, 0xFFFFD060);
        }
        disc(o, 320, 180, 24, 0xFF160C1C);
        rect(o, 296, 180, 48, 30, 0xFF160C1C);
        rect(o, 0, 210, W, H - 210, 0xFF76685C);
        for (int i = 0; i < 70; i++) rect(o, noise(i, W), 215 + noise(i + 13, 140), 16, 6, 0xFF655A50);
    }
}
