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
            case 11 -> warehouse(t, o);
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
        disc(o, 560, 62, 15, 0xFFFFE45C);
        clouds(t, o);
        for (int x = 0; x < W; x += 8) {
            double h = 16 + Math.sin(x / 70.0) * 8 + Math.sin(x / 23.0) * 3;
            rect(o, x, 80 - h, 8, h, 0xFF6FBE5A);
        }
        for (int y = 78; y < H; y += 24) rect(o, 0, y, W, 24, y / 24 % 2 == 0 ? 0xFF4E9A3C : 0xFF478F37);
        for (int x = 0; x < W; x += 28) {
            rect(o, x, 70, 5, 16, 0xFFC89858);
            rect(o, x, 75, 28, 3, 0xFFB08040);
        }
        for (int i = 0; i < 2; i++) {
            int x = 22 + i * 596;
            rect(o, x - 5, 70, 10, 30, 0xFF6A4424);
            disc(o, x, 62, 24, 0xFF2F7A2C);
        }
        for (int i = 0; i < 45; i++) {
            int x = noise(i, W), y = 92 + noise(i + 99, 255);
            rect(o, x, y, 2, 6, 0xFF2F6E26);
            rect(o, x - 2 + Math.sin(t * 2 + i) * 1.5, y - 4, 6, 5, i % 3 == 0 ? 0xFFFF6090 : i % 3 == 1 ? 0xFFFFE050 : 0xFFFFFFFF);
        }
        for (int i = 0; i < 6; i++) {
            double x = (noise(i, W) + t * 22) % W, y = 100 + noise(i + 8, 200) + Math.sin(t * 3 + i) * 14;
            double flap = 2 + Math.abs(Math.sin(t * 14 + i)) * 3;
            rect(o, x - flap, y, flap, 4, 0xFFFFA0E0);
            rect(o, x + 1, y, flap, 4, 0xFFFFA0E0);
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
        for (int y = 74; y < 347; y += 26) rect(o, 20, y, 570, 1, 0x55FFFFFF);
        for (int x = 40; x < W; x += 120) { // waving flags
            rect(o, x, 2, 2, 56, 0xFFDDDDDD);
            for (int k = 0; k < 6; k++) rect(o, x + 2 + k * 4, 4 + Math.sin(t * 6 + k + x) * 2, 4, 12, k % 2 == 0 ? 0xFFFF4050 : 0xFFFFE050);
        }
        for (int i = 0; i < 12; i++) if (((int) (t * 8) + noise(i, 30)) % 17 == 0) disc(o, noise(i + 3, W), 12 + noise(i, 36), 5, 0xEEFFFFFF);
    }

    private static void casino(double t, List<Shape> o) {
        for (int i = 0; i < 64; i++) disc(o, i * 10 + 5, 66, 3, (i + (int) (t * 4)) % 2 == 0 ? 0xFFFFE060 : 0xFF6A4A20);
        rect(o, 0, 78, W, H - 78, 0xFF6A1030); // red carpet floor
        rect(o, 0, 78, W, 4, 0xFFFFC93C);
        for (int row = 0; row < 7; row++) {
            for (int col = 0; col < 17; col++) {
                int x = col * 40 + (row % 2) * 20, y = 96 + row * 38;
                rect(o, x - 3, y - 8, 6, 16, 0xFF80183C);
                rect(o, x - 8, y - 3, 16, 6, 0xFF80183C);
            }
        }
        for (int i = 0; i < 4; i++) disc(o, 80 + i * 160 + Math.sin(t * 0.8 + i * 1.7) * 60, 200, 60, 0x0EFFFFFF);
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
        for (int i = 0; i < 4; i++) disc(o, 480 + i * 24, 110 + Math.sin(i * 2.0) * 18, 46 - i * 6, 0x14B060FF);
        disc(o, 560, 280, 20, 0xFF3AA0C0);
        rect(o, 530, 279, 60, 3, 0xCCE0D0A0);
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
        for (int i = 0; i < 60; i++) {
            double jump = Math.max(0, Math.sin(t * 5 + noise(i, 50))) * 4;
            rect(o, i * 11, 58 - jump, 7, 9, 0xFF000000 | noise(i + 5, 0xFFFFFF) | 0x303030);
        }
    }

    private static void saloon(double t, List<Shape> o) {
        for (int x = 0; x < W; x += 40) rect(o, x, 0, 38, 80, x / 40 % 2 == 0 ? 0xFF4A2C1A : 0xFF432817);
        for (int i = 0; i < 38; i++) { // bottles along the back wall
            if (i > 14 && i < 23) continue;
            int x = 8 + i * 17;
            int c = new int[] {0xFF2A8A50, 0xFFB86820, 0xFF3A70B0, 0xFF9A2A3A}[noise(i, 4)];
            rect(o, x, 60, 9, 18, c);
            rect(o, x + 3, 52, 3, 8, c);
        }
        for (int y = 78; y < H; y += 20) { // plank floor
            rect(o, 0, y, W, 19, y / 20 % 2 == 0 ? 0xFF7A4C28 : 0xFF6E4424);
            rect(o, 0, y + 19, W, 1, 0xFF3A2010);
            rect(o, noise(y, W), y, 2, 19, 0xFF3A2010);
        }
        double x = 320 + Math.sin(t * 1.4) * 22;
        disc(o, x, 215, 140, 0x14FFD890);
        disc(o, x, 215, 95, 0x18FFD890);
    }

    private static void night(double t, List<Shape> o) {
        stars(t, o, 60, 70);
        disc(o, 70, 62, 15, 0xFFE8EEFF);
        disc(o, 64, 58, 4, 0xFFC0C8E0);
        for (int x = 0; x < W; x += 8) {
            double h = 8 + Math.abs((x % 220) - 110) * 0.22;
            rect(o, x, 80 - h, 8, h, 0xFF1C1838);
        }
        rect(o, 0, 80, W, H - 80, 0xFF3A2E46);
        for (int i = 0; i < 34; i++) {
            int x = noise(i, W), y = 90 + noise(i + 31, 260), r = 5 + noise(i + 9, 8);
            disc(o, x, y, r, 0xFF4C3E5A);
            disc(o, x, y + 1, r - 2, 0xFF2A2034);
        }
        for (int i = 0; i < 3; i++) {
            double x = W - (t * 190 + i * 350) % 1100, y = 20 + i * 14 + (W - x) * 0.05;
            for (int k = 0; k < 7; k++) rect(o, x + k * 6, y - k, 5, 2, (210 - k * 28) << 24 | 0xFFC060);
        }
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
        for (int i = 0; i < 2; i++) { // lava falls
            int x = i == 0 ? 8 : W - 24;
            rect(o, x, 0, 16, H, 0xCCE85010);
            for (int k = 0; k < 9; k++) rect(o, x + 3 + noise(k + i, 8), (k * 44 + t * 90) % H, 4, 16, 0xFFFFC030);
        }
        for (int i = 0; i < 10; i++) { // glowing crystals
            int x = 40 + noise(i + 60, W - 80), y = 55 + noise(i + 61, 150);
            int c = i % 2 == 0 ? 0x50E0FF : 0xC070FF;
            disc(o, x + 3, y + 7, 12 + Math.sin(t * 3 + i) * 2, 0x22000000 | c);
            rect(o, x, y, 5, 14, 0xFF000000 | c);
            rect(o, x + 5, y + 5, 4, 9, 0xCC000000 | c);
        }
    }

    private static void sakura(double t, List<Shape> o) {
        disc(o, 520, 62, 17, 0xFFFF8070);
        for (int y = 0; y < 32; y += 4) rect(o, 320 - y * 4, 52 + y, y * 8, 4, y < 12 ? 0xFFFFFFFF : 0xFF8878A8);
        rect(o, 0, 80, W, H - 80, 0xFF8FBF6A);
        for (int i = 0; i < 60; i++) rect(o, noise(i + 70, W), 90 + noise(i + 71, 260), 3, 5, 0xFF7AAC58);
        for (int i = 0; i < 2; i++) {
            int x = i == 0 ? 30 : 610;
            rect(o, x - 6, 80, 12, 70, 0xFF5A3428);
            disc(o, x, 70, 30, 0xFFFF9EC0);
            disc(o, x + (i == 0 ? 22 : -22), 86, 18, 0xFFFFB4D0);
        }
        for (int i = 0; i < 4; i++) {
            double x = 130 + i * 126 + Math.sin(t * 2 + i) * 4;
            disc(o, x, 68, 9, 0xFFE84830);
        }
        for (int i = 0; i < 40; i++) {
            double y = (t * (18 + noise(i, 18)) + noise(i + 2, H)) % H;
            rect(o, (noise(i, W) + y * 0.4 + Math.sin(t * 2 + i) * 9) % W, y, 4, 3, 0xFFFFC0DA);
        }
    }

    private static void disco(double t, List<Shape> o) {
        int[] colors = {0xFF8A2A60, 0xFF2A5A8A, 0xFF7A6A20, 0xFF2A7A4A, 0xFF5A2A8A};
        int beat = (int) (t * 2.5);
        for (int i = 0; i < 40; i++) {
            double h = 4 + Math.abs(Math.sin(t * 7 + i * 1.3)) * 22;
            rect(o, i * 16 + 2, 80 - h, 12, h, i % 2 == 0 ? 0xAAFF50C0 : 0xAA50D0FF);
        }
        for (int row = 0; row < 7; row++) {
            for (int col = 0; col < 16; col++) {
                rect(o, col * 40 + 1, 80 + row * 40 + 1, 38, 38, colors[noise(row * 16 + col + beat * 101, 5)]);
            }
        }
        disc(o, 320, 66, 11, 0xFFB8C0D0);
        for (int i = 0; i < 8; i++) rect(o, 312 + noise(i + beat, 15), 58 + noise(i + 40 + beat, 15), 3, 3, 0xFFFFFFFF);
        for (int i = 0; i < 24; i++) {
            double a = t * 0.7 + i * 0.262;
            disc(o, 320 + Math.cos(a) * (120 + noise(i, 190)), 200 + Math.sin(a) * 100, 3, 0x88FFFFFF);
        }
    }

    private static void warehouse(double t, List<Shape> o) {
        for (int row = 0; row < 5; row++) {
            for (int x = -(row % 2) * 16; x < W; x += 32) rect(o, x + 1, row * 16 + 1, 30, 14, 0xFF54342C);
        }
        rect(o, 0, 80, W, H - 80, 0xFF5C5C64);
        for (int x = 0; x < W; x += 40) rect(o, x, 80, 20, 7, 0xFFE8C030);
        for (int x = 0; x < W; x += 80) rect(o, x, 87, 2, H - 87, 0xFF50505A);
        for (int y = 150; y < H; y += 70) rect(o, 0, y, W, 2, 0xFF50505A);
        for (int i = 0; i < 3; i++) {
            double x = 160 + i * 160 + Math.sin(t * 1.5 + i) * 14;
            disc(o, x, 190, 62, 0x14FFE8A0);
            rect(o, x - 1, 0, 2, 58, 0xFF18181C);
            rect(o, x - 12, 58, 24, 7, 0xFF2A7A5A);
            disc(o, x, 69, 4, 0xFFFFF0B0);
        }
    }

    private static void castle(double t, List<Shape> o) {
        disc(o, 320, 62, 24, 0xFFFFC060);
        rect(o, 0, 62, W, 20, 0xFF3A2440);
        for (int x = 0; x < W; x += 26) rect(o, x, 55, 14, 8, 0xFF3A2440);
        for (int x : new int[] {30, 180, 430, 570}) {
            rect(o, x, 46, 36, 36, 0xFF2E1C36);
            rect(o, x + 14, 58, 8, 12, 0xFFFFD060);
        }
        rect(o, 0, 80, W, H - 80, 0xFF76685C);
        for (int i = 0; i < 110; i++) rect(o, noise(i, W), 86 + noise(i + 13, 270), 16, 6, 0xFF655A50);
        for (int i = 0; i < 7; i++) {
            double x = (noise(i, W) + t * 30) % (W + 40) - 20, y = 20 + noise(i + 2, 34);
            double flap = Math.sin(t * 9 + i) * 3;
            rect(o, x - 6, y - flap, 6, 2, 0xFF201428);
            rect(o, x + 3, y - flap, 6, 2, 0xFF201428);
            rect(o, x, y, 3, 2, 0xFF201428);
        }
    }
}
