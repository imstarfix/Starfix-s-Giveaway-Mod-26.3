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
            0xFF070B22, 0xFF120808, 0xFFFFB7D0, 0xFF160826, 0xFF3A2A22, 0xFF3B2060, 0xFF5EC0FF, 0xFF3A8AD0, 0xFF4A5060, 0xFF708090, 0xFF03031A, 0xFF58B8F0, 0xFF141824, 0xFF8AA8D0, 0xFFFF8AC0, 0xFF101848}[theme];
    }

    /** Colour at the bottom of the screen. */
    public static int bottom(int theme) {
        return new int[] {0, 0xFFBDE6FF, 0xFFCDEBFF, 0xFF4A1466, 0xFF241048, 0xFF3C2A20, 0xFF120A08,
            0xFF2A2050, 0xFF3C1008, 0xFFFFE8D0, 0xFF3A0E52, 0xFF1E1410, 0xFFFF8A50, 0xFFBDEBFF, 0xFF0E3A6A, 0xFF8A8A70, 0xFFB0B8C0, 0xFF10284A, 0xFFFFE8B0, 0xFF2A3040, 0xFFE0ECFF, 0xFFFFD0A0, 0xFF3A4A90}[theme];
    }

    /** Depth and lighting, drawn over the map but behind the players. */
    public static void light(int theme, double t, List<Shape> o) {
        if (theme != 2 && theme != 4 && theme != 8) {
            for (int i = 0; i < 9; i++) rect(o, 0, 80 + i * 3, W, 3, (70 - i * 7) << 24); // shade under the horizon
            rect(o, 0, 78, W, 2, 0x55FFFFFF);
        }
        double breathe = Math.sin(t * 1.2) * 6;
        soft(o, W / 2.0, 215, 190 + breathe, 0xFFF4D0, 34);
        boolean outdoor = theme == 1 || theme == 9 || theme == 13 || theme == 15 || theme == 18 || theme == 20 || theme == 21;
        if (outdoor) {
            for (int i = 0; i < 3; i++) { // cloud shadows sliding over the ground
                double x = (noise(i + 300, W) + t * (14 + i * 5)) % (W + 300) - 150;
                soft(o, x, 140 + i * 80, 90, 0x001830, 30);
            }
        }
        if (theme == 2 || theme == 3 || theme == 10 || theme == 11) {
            int[] beams = {0xFF60A0, 0x60C0FF, 0xFFE060};
            for (int i = 0; i < 3; i++) { // sweeping spotlights
                double x = 320 + Math.sin(t * (0.7 + i * 0.23) + i * 2.1) * 250;
                double y = 210 + Math.cos(t * 0.9 + i) * 80;
                soft(o, x, y, 70, beams[i], 60);
                for (int k = 1; k < 9; k++) {
                    double px = 100 + i * 220 + (x - 100 - i * 220) * k / 9, py = 60 + (y - 60) * k / 9;
                    disc(o, px, py, 4 + k * 4, 0x07000000 | beams[i]);
                }
            }
        }
        if (theme == 13 || theme == 14 || theme == 18) { // sparkles on the water
            int top = theme == 18 ? 60 : 90, height = theme == 18 ? 18 : 250;
            for (int i = 0; i < 26; i++) {
                double glint = Math.sin(t * 3 + i * 1.9);
                if (glint < 0.55) continue;
                double x = noise(i + 610, W), y = top + noise(i + 640, height), r = (glint - 0.55) * 11;
                rect(o, x - r, y, r * 2 + 1, 1, 0xEEFFFFFF);
                rect(o, x, y - r, 1, r * 2 + 1, 0xEEFFFFFF);
            }
        }
        if (theme == 1 || theme == 9 || theme == 21) { // grass swaying in the wind
            for (int i = 0; i < 130; i++) {
                double x = noise(i + 700, W), y = 92 + noise(i + 800, 260);
                double lean = Math.sin(t * 2.2 + x * 0.03) * 2;
                rect(o, x, y, 1, 4, 0x66205018);
                rect(o, x + lean, y - 3, 1, 3, 0x99B8F080);
                rect(o, x + 3, y + 1, 1, 3, 0x66205018);
            }
        }
    }

    /** Floating particles and a soft vignette, drawn over everything on the map. */
    public static void overlay(int theme, double t, List<Shape> o) {
        int[] colors = {0, 0xFFFFF6A0, 0xFFFFFFFF, 0xFFFFD43C, 0xFF9AD0FF, 0xFFFFE0A0, 0xFFFFC870, 0xFFFFA040,
            0xFFFF8020, 0xFFFFC0DA, 0xFFFF70E0, 0xFFD0C0A0, 0xFFFFB070, 0xFFE0F8FF, 0xFF80D0FF, 0xFFC8B060,
            0xFFCCCCCC, 0xFF80FF90, 0xFFFFE8B0, 0xFFB0D0FF, 0xFFFFFFFF, 0xFFFF80C0, 0xFFFFB040};
        boolean rising = theme == 3 || theme == 8 || theme == 10 || theme == 14 || theme == 17 || theme == 21 || theme == 22;
        for (int i = 0; i < 28; i++) {
            double speed = 8 + noise(i + 900, 22);
            double y = (noise(i + 901, H) + (rising ? -t * speed : t * speed)) % H;
            if (y < 0) y += H;
            double x = (noise(i + 902, W) + Math.sin(t * 1.3 + i) * 14 + W) % W;
            int alpha = (int) (90 + 80 * Math.sin(t * 3 + i));
            int c = alpha << 24 | (colors[theme] & 0xFFFFFF);
            disc(o, x + 1, y + 1, 4, (alpha / 5) << 24 | (c & 0xFFFFFF));
            rect(o, x, y, 2, 2, c);
            if (i % 5 == 0) {
                rect(o, x - 2, y, 6, 1, c);
                rect(o, x, y - 2, 1, 6, c);
            }
        }
        for (int i = 0; i < 24; i++) {
            int a = (int) (70 * Math.pow(1 - i / 24.0, 2)) << 24;
            rect(o, i * 3, 0, 3, H, a);
            rect(o, W - 3 - i * 3, 0, 3, H, a);
            if (i < 12) rect(o, 72, H - 3 - i * 3, W - 144, 3, a);
        }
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
            case 12 -> castle(t, o);
            case 13 -> river(t, o);
            case 14 -> ocean(t, o);
            case 15 -> farm(t, o);
            case 16 -> quarry(o);
            case 17 -> field(t, o);
            case 18 -> beach(t, o);
            case 19 -> storm(t, o);
            case 20 -> snow(t, o);
            case 21 -> carnival(t, o);
            default -> launchpad(t, o);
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

    /** A smooth round glow made of stacked see-through discs. */
    private static void soft(List<Shape> o, double x, double y, double r, int rgb, int alpha) {
        int layers = 9;
        for (int i = 0; i < layers; i++) {
            disc(o, x, y, r * (layers - i) / layers, Math.max(1, alpha / layers) << 24 | rgb);
        }
    }

    private static void clouds(double t, List<Shape> o) {
        for (int i = 0; i < 6; i++) {
            double x = (noise(i, W) + t * (5 + i * 2)) % (W + 140) - 70, y = 58 + noise(i + 20, 14);
            double k = 0.7 + noise(i + 40, 60) / 100.0;
            double[][] puffs = {{-22, 2, 11}, {-7, -5, 16}, {12, -2, 13}, {27, 3, 9}};
            for (double[] p : puffs) disc(o, x + p[0] * k, y + p[1] * k + 3, p[2] * k, 0x66A8C8F0);
            for (double[] p : puffs) disc(o, x + p[0] * k, y + p[1] * k, p[2] * k, 0xEEFFFFFF);
            rect(o, x - 24 * k, y + 2 * k, 50 * k, 9 * k, 0xEEFFFFFF);
        }
    }

    private static void meadow(double t, List<Shape> o) {
        soft(o, 560, 62, 46 + Math.sin(t * 2) * 3, 0xFFF080, 150);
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
        soft(o, 70, 62, 40, 0xB0C0FF, 110);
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
        soft(o, 520, 62, 50, 0xFF9080, 140);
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
        for (int i = 0; i < 8; i++) { // stacked crates along the sides
            int x = i < 4 ? 6 : 604, y = 110 + (i % 4) * 58;
            rect(o, x, y, 30, 30, 0xFF9A6A30);
            rect(o, x + 3, y + 3, 24, 24, 0xFFB88440);
            for (int k = 0; k < 6; k++) rect(o, x + 3 + k * 4, y + 3 + k * 4, 5, 5, 0xFF9A6A30);
        }
    }

    private static void castle(double t, List<Shape> o) {
        soft(o, 320, 62, 80, 0xFFA050, 150);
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

    private static void river(double t, List<Shape> o) {
        clouds(t, o);
        rect(o, 0, 64, W, 16, 0xFF4E9A3C);
        for (int x = 10; x < W; x += 42) disc(o, x, 64, 11 + noise(x, 6), 0xFF2F7A2C);
        rect(o, 0, 78, W, H - 78, 0xFF2878C8);
        rect(o, 0, 78, W, 4, 0xFFE8D090);
        rect(o, 0, H - 12, W, 12, 0xFF4E9A3C);
        for (int i = 0; i < 70; i++) rect(o, (noise(i, W) + t * 25) % W, 88 + noise(i + 5, 255), 16, 2, 0x66FFFFFF);
    }

    private static void ocean(double t, List<Shape> o) {
        soft(o, 560, 62, 46 + Math.sin(t * 2) * 3, 0xFFF080, 150);
        disc(o, 560, 62, 15, 0xFFFFE45C);
        clouds(t, o);
        rect(o, 0, 78, W, H - 78, 0xFF14548C);
        for (int row = 0; row < 12; row++) {
            for (int i = -1; i < 9; i++) {
                double x = i * 80 + (row % 2) * 40 + Math.sin(t * 1.5 + row) * 14;
                rect(o, x, 84 + row * 23, 34, 3, 0x5590D8FF);
            }
        }
    }

    private static void farm(double t, List<Shape> o) {
        for (int i = 0; i < 8; i++) disc(o, (i * 97 + t * 30) % (W + 100) - 50, 30 + noise(i, 26), 26, 0xAA505868);
        rect(o, 0, 80, W, H - 80, 0xFF9A8A40);
        for (int y = 92; y < H; y += 16) rect(o, 0, y, W, 5, 0xFF7E6E30);
        rect(o, 40, 52, 48, 30, 0xFFA83828);
        rect(o, 36, 46, 56, 8, 0xFF5A2018);
        for (int x = 200; x < W; x += 26) rect(o, x, 68, 5, 16, 0xFF8A6030);
        for (int i = 0; i < 40; i++) {
            double x = (noise(i, W) + t * (60 + noise(i, 80))) % W;
            rect(o, x, 90 + noise(i + 3, 260) + Math.sin(t * 6 + i) * 4, 5, 2, 0xFFD8C878);
        }
        for (int i = 0; i < 150; i++) { // wheat, hay bales and a windmill
            double x = noise(i + 120, W), y = 96 + noise(i + 130, 255), lean = Math.sin(t * 2.5 + x * 0.04) * 3;
            rect(o, x, y - 5, 1, 6, 0xFF6E5E20);
            rect(o, x - 1 + lean, y - 10, 3, 5, 0xFFF0D060);
        }
        for (int i = 0; i < 4; i++) {
            int x = i < 2 ? 26 + i * 34 : 556 + (i - 2) * 34, y = 300 + (i % 2) * 20;
            disc(o, x, y, 16, 0xFFD8B048);
            disc(o, x, y, 10, 0xFFB88C30);
            disc(o, x, y, 4, 0xFFD8B048);
        }
        rect(o, 566, 40, 8, 42, 0xFF6A5040);
        for (int i = 0; i < 4; i++) {
            double a = t * 1.8 + i * Math.PI / 2;
            for (int k = 1; k < 8; k++) disc(o, 570 + Math.cos(a) * k * 4, 40 + Math.sin(a) * k * 4, 3, 0xFFE8E0D0);
        }
    }

    private static void quarry(List<Shape> o) {
        for (int x = 0; x < W; x += 36) rect(o, x, 40 + noise(x, 22), 36, 44, 0xFF5A5A62);
        rect(o, 0, 80, W, H - 80, 0xFF8A8A8A);
        for (int i = 0; i < 160; i++) rect(o, noise(i, W), 84 + noise(i + 9, 270), 12, 9, i % 2 == 0 ? 0xFF7A7A7A : 0xFF9A9A9A);
        for (int x = 0; x < W; x += 40) rect(o, x, 80, 20, 7, 0xFFE8C030);
        for (int i = 0; i < 26; i++) { // ore veins
            int x = noise(i + 210, W - 20), y = 96 + noise(i + 220, 245);
            int c = new int[] {0xFF50E8E0, 0xFFFFD040, 0xFF50E870, 0xFFE05050}[i % 4];
            rect(o, x, y, 18, 14, 0xFF6E6E74);
            rect(o, x + 3, y + 3, 4, 4, c);
            rect(o, x + 10, y + 6, 4, 4, c);
            rect(o, x + 5, y + 9, 3, 3, c);
        }
        for (int i = 0; i < 9; i++) { // cracks
            int x = noise(i + 240, W), y = 100 + noise(i + 250, 230);
            for (int k = 0; k < 10; k++) rect(o, x + k * 4, y + noise(i * 10 + k, 8), 5, 2, 0xAA404048);
        }
    }

    private static void field(double t, List<Shape> o) {
        stars(t, o, 70, 70);
        soft(o, 70, 60, 40, 0xB0FFD0, 100);
        disc(o, 70, 60, 14, 0xFFE8EEFF);
        rect(o, 0, 80, W, H - 80, 0xFF1E4A30);
        for (int x = 0; x < W; x += 22) rect(o, x, 80, 6, H - 80, 0xFF22563A);
        for (int i = 0; i < 3; i++) { // crop circles
            double cx = 130 + i * 190, cy = 150 + (i % 2) * 110;
            disc(o, cx, cy, 46, 0x2290E090);
            disc(o, cx, cy, 30, 0x22000000);
        }
        for (int i = 0; i < 24; i++) { // fireflies
            double x = noise(i + 410, W) + Math.sin(t * 0.8 + i) * 24, y = 100 + noise(i + 420, 240) + Math.cos(t + i) * 14;
            double glow = 0.5 + 0.5 * Math.sin(t * 3 + i * 2);
            soft(o, x, y, 9, 0xC0FF60, (int) (30 + 100 * glow));
            rect(o, x - 1, y - 1, 2, 2, 0xFFF0FFB0);
        }
    }

    private static void beach(double t, List<Shape> o) {
        clouds(t, o);
        rect(o, 0, 58, W, 24, 0xFF2090D0);
        for (int i = 0; i < 20; i++) rect(o, (noise(i, W) + t * 18) % W, 62 + noise(i, 14), 18, 2, 0xAAFFFFFF);
        rect(o, 430, 52, 46, 9, 0xFF4A2810); // pirate ship
        rect(o, 452, 20, 3, 32, 0xFF4A2810);
        rect(o, 440, 24, 28, 20, 0xFF202020);
        rect(o, 0, 80, W, H - 80, 0xFFE8CC88);
        for (int i = 0; i < 90; i++) rect(o, noise(i, W), 88 + noise(i + 2, 265), 4, 3, 0xFFD0B068);
        for (int i = 0; i < 8; i++) disc(o, noise(i + 30, W), 92 + noise(i + 31, 250), 3, 0xFFF89880);
    }

    private static void storm(double t, List<Shape> o) {
        for (int i = 0; i < 12; i++) disc(o, (i * 61 + t * 14) % (W + 80) - 40, 30 + noise(i, 24), 30, 0xCC303848);
        rect(o, 0, 80, W, H - 80, 0xFF2E4434);
        for (int i = 0; i < 14; i++) rect(o, noise(i, W), 95 + noise(i + 1, 250), 40, 5, 0x665080B0);
        for (int i = 0; i < 90; i++) {
            double y = (t * 420 + noise(i, H)) % H;
            rect(o, (noise(i + 7, W) + y * 0.25) % W, y, 1, 9, 0x88B0D0FF);
        }
        for (int i = 0; i < 16; i++) { // raindrop ripples
            double age = (t * 1.6 + noise(i + 330, 100) / 100.0) % 1;
            double x = noise(i + 340, W), y = 100 + noise(i + 350, 245), r = 2 + age * 14;
            int c = (int) (150 * (1 - age)) << 24 | 0xC0E0FF;
            for (int k = 0; k < 12; k++) rect(o, x + Math.cos(k * 0.524) * r, y + Math.sin(k * 0.524) * r * 0.4, 2, 1, c);
        }
    }

    private static void snow(double t, List<Shape> o) {
        rect(o, 0, 78, W, H - 78, 0xFFD8E8F8);
        for (int i = 0; i < 60; i++) rect(o, noise(i, W), 88 + noise(i + 4, 265), 14, 3, 0xFFC0D4EC);
        for (int x = 20; x < W; x += 75) {
            rect(o, x - 2, 70, 5, 12, 0xFF5A3A28);
            for (int k = 0; k < 4; k++) rect(o, x - 14 + k * 3, 64 - k * 8, 28 - k * 6, 8, 0xFF2A6A50);
            rect(o, x - 4, 38, 9, 4, 0xFFFFFFFF);
        }
        for (int i = 0; i < 70; i++) {
            double y = (t * (20 + noise(i, 30)) + noise(i + 2, H)) % H;
            rect(o, noise(i + 6, W) + Math.sin(t * 2 + i) * 8, y, 3, 3, 0xFFFFFFFF);
        }
        for (int i = 0; i < 34; i++) { // footprints
            double x = 40 + i * 17, y = 250 + Math.sin(i * 0.35) * 60 + (i % 2) * 8;
            rect(o, x, y, 5, 3, 0xFFA8C0E0);
        }
        for (int i = 0; i < 8; i++) { // snow drifts
            int x = noise(i + 360, W), y = 110 + noise(i + 370, 230);
            disc(o, x, y, 9, 0xFFEAF4FF);
            disc(o, x + 11, y + 2, 7, 0xFFEAF4FF);
        }
    }

    private static void carnival(double t, List<Shape> o) {
        for (int x = 0; x < W; x += 64) { // striped tents
            for (int k = 0; k < 8; k++) rect(o, x + 32 - (k + 1) * 3.5, 36 + k * 6, (k + 1) * 7, 6, k % 2 == 0 ? 0xFFE83848 : 0xFFFFFFFF);
        }
        rect(o, 0, 80, W, H - 80, 0xFF5AA048);
        for (int i = 0; i < 100; i++) rect(o, noise(i, W), 90 + noise(i + 8, 265), 4, 4, 0xFF000000 | noise(i + 9, 0xFFFFFF) | 0x808080);
        for (int i = 0; i < 40; i++) {
            disc(o, i * 16 + 8, 82 + Math.sin(i * 0.8) * 4, 3, (i + (int) (t * 4)) % 2 == 0 ? 0xFFFFE040 : 0xFF40D0FF);
        }
    }

    private static void launchpad(double t, List<Shape> o) {
        stars(t, o, 70, 75);
        for (int i = 0; i < 2; i++) { // towers
            int x = 14 + i * 600;
            rect(o, x, 20, 4, 66, 0xFFD04030);
            rect(o, x + 12, 20, 4, 66, 0xFFD04030);
            for (int y = 24; y < 86; y += 10) rect(o, x, y, 16, 2, 0xFFD04030);
            disc(o, x + 8, 17, 4, (int) (t * 3) % 2 == 0 ? 0xFFFF3030 : 0xFF601010);
        }
        rect(o, 0, 80, W, H - 80, 0xFF4A4E5C);
        for (int x = 0; x < W; x += 64) rect(o, x, 80, 2, H - 80, 0xFF3A3E4A);
        for (int y = 130; y < H; y += 56) rect(o, 0, y, W, 2, 0xFF3A3E4A);
        for (int x = 0; x < W; x += 36) rect(o, x, 80, 18, 6, 0xFFE8C030);
        for (int k = 0; k < 48; k++) { // painted landing circle with blinking lamps
            double a = k * Math.PI / 24;
            disc(o, 320 + Math.cos(a) * 250, 215 + Math.sin(a) * 120, 3, 0xFFE8E8F0);
            if (k % 4 == 0) {
                double x = 320 + Math.cos(a) * 278, y = 215 + Math.sin(a) * 135;
                boolean lit = (k / 4 + (int) (t * 5)) % 3 == 0;
                if (lit) soft(o, x, y, 16, 0x40FF90, 150);
                disc(o, x, y, 3, lit ? 0xFF80FFB0 : 0xFF206040);
            }
        }
    }
}
