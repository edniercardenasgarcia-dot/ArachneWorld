package com.ednier.arachneworld;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class TextureGenerator {
    public static final Map<String, Texture> textures = new HashMap<>();
    private static final Random rng = new Random(42);

    public static void init() {
        textures.put("grass_top", makeNoiseTex(new Color(0.22f, 0.65f, 0.20f, 1f), 0.14f, true));
        textures.put("dirt", makeNoiseTex(new Color(0.48f, 0.32f, 0.18f, 1f), 0.15f, true));
        textures.put("stone", makeNoiseTex(new Color(0.50f, 0.50f, 0.52f, 1f), 0.16f, true));
        textures.put("wood", makeWoodTex());
        textures.put("leaves", makeNoiseTex(new Color(0.15f, 0.52f, 0.14f, 1f), 0.20f, true));
        textures.put("planks", makePlanksTex());
        textures.put("cobble", makeNoiseTex(new Color(0.38f, 0.38f, 0.40f, 1f), 0.22f, true));
        textures.put("diamond_ore", makeOreTex(new Color(0.20f, 0.90f, 0.95f, 1f)));
        textures.put("iron_ore", makeOreTex(new Color(0.85f, 0.68f, 0.55f, 1f)));
        textures.put("obsidian", makeNoiseTex(new Color(0.12f, 0.06f, 0.20f, 1f), 0.12f, true));
        textures.put("craft_table", makeCraftTableTex());
    }

    private static Texture makeNoiseTex(Color base, float var, boolean border) {
        Pixmap pm = new Pixmap(16, 16, Pixmap.Format.RGBA8888);
        for (int x = 0; x < 16; x++) {
            for (int y = 0; y < 16; y++) {
                float d = (rng.nextFloat() - 0.5f) * var;
                boolean edge = border && (x == 0 || y == 0 || x == 15 || y == 15);
                float mult = edge ? 0.78f : 1f;
                pm.setColor(clamp(base.r * mult + d), clamp(base.g * mult + d), clamp(base.b * mult + d), 1f);
                pm.drawPixel(x, y);
            }
        }
        Texture t = new Texture(pm);
        t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        pm.dispose();
        return t;
    }

    private static Texture makeWoodTex() {
        Pixmap pm = new Pixmap(16, 16, Pixmap.Format.RGBA8888);
        for (int x = 0; x < 16; x++) {
            float stripe = (x % 3 == 0) ? -0.08f : 0.04f;
            for (int y = 0; y < 16; y++) {
                float d = (rng.nextFloat() - 0.5f) * 0.06f + stripe;
                pm.setColor(clamp(0.36f + d), clamp(0.22f + d), clamp(0.11f + d), 1f);
                pm.drawPixel(x, y);
            }
        }
        Texture t = new Texture(pm);
        t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        pm.dispose();
        return t;
    }

    private static Texture makePlanksTex() {
        Pixmap pm = new Pixmap(16, 16, Pixmap.Format.RGBA8888);
        for (int x = 0; x < 16; x++) {
            for (int y = 0; y < 16; y++) {
                boolean line = (y % 4 == 0) || (x == 8 && (y / 4) % 2 == 0);
                float m = line ? 0.72f : 1f;
                float d = (rng.nextFloat() - 0.5f) * 0.08f;
                pm.setColor(clamp(0.68f * m + d), clamp(0.50f * m + d), clamp(0.28f * m + d), 1f);
                pm.drawPixel(x, y);
            }
        }
        Texture t = new Texture(pm);
        t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        pm.dispose();
        return t;
    }

    private static Texture makeOreTex(Color mineral) {
        Pixmap pm = new Pixmap(16, 16, Pixmap.Format.RGBA8888);
        for (int x = 0; x < 16; x++) {
            for (int y = 0; y < 16; y++) {
                float d = (rng.nextFloat() - 0.5f) * 0.14f;
                pm.setColor(clamp(0.48f + d), clamp(0.48f + d), clamp(0.50f + d), 1f);
                pm.drawPixel(x, y);
            }
        }
        int[][] spots = {{4,4},{5,4},{4,5},{10,6},{11,6},{6,11},{7,11},{7,12}};
        pm.setColor(mineral);
        for (int[] s : spots) pm.drawPixel(s[0], s[1]);
        Texture t = new Texture(pm);
        t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        pm.dispose();
        return t;
    }

    private static Texture makeCraftTableTex() {
        Pixmap pm = new Pixmap(16, 16, Pixmap.Format.RGBA8888);
        for (int x = 0; x < 16; x++) {
            for (int y = 0; y < 16; y++) {
                boolean grid = (x == 0 || x == 5 || x == 10 || x == 15 || y == 0 || y == 5 || y == 10 || y == 15);
                if (grid) pm.setColor(0.25f, 0.14f, 0.06f, 1f);
                else pm.setColor(0.74f, 0.55f, 0.32f, 1f);
                pm.drawPixel(x, y);
            }
        }
        Texture t = new Texture(pm);
        t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        pm.dispose();
        return t;
    }

    private static float clamp(float v) {
        return Math.max(0f, Math.min(1f, v));
    }

    public static void dispose() {
        for (Texture t : textures.values()) t.dispose();
        textures.clear();
    }
}
