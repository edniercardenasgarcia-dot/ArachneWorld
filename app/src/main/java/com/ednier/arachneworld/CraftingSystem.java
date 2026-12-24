package com.ednier.arachneworld;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CraftingSystem {
    public static class Recipe {
        public final String name;
        public final String resultItem;
        public final int resultCount;
        public final String[] reqItems;
        public final int[] reqCounts;
        public final boolean needsTable;

        public Recipe(String name, String resultItem, int resultCount, boolean needsTable, String[] reqItems, int[] reqCounts) {
            this.name = name;
            this.resultItem = resultItem;
            this.resultCount = resultCount;
            this.needsTable = needsTable;
            this.reqItems = reqItems;
            this.reqCounts = reqCounts;
        }
    }

    public final Map<String, Integer> inv = new LinkedHashMap<>();
    public final List<Recipe> recipes = new ArrayList<>();

    public CraftingSystem() {
        inv.put("Madera", 4);
        inv.put("Tierra", 8);
        inv.put("Piedra", 4);
        inv.put("Seda", 2);

        recipes.add(new Recipe("Tablones (x4)", "Tablones", 4, false, new String[]{"Madera"}, new int[]{1}));
        recipes.add(new Recipe("Palos (x4)", "Palos", 4, false, new String[]{"Tablones"}, new int[]{2}));
        recipes.add(new Recipe("Mesa Crafteo", "MesaCrafteo", 1, false, new String[]{"Tablones"}, new int[]{4}));
        recipes.add(new Recipe("Antorchas (x4)", "Antorcha", 4, false, new String[]{"Palos", "Seda"}, new int[]{1, 1}));
        recipes.add(new Recipe("Pico Madera", "PicoMadera", 1, true, new String[]{"Tablones", "Palos"}, new int[]{3, 2}));
        recipes.add(new Recipe("Espada Madera", "EspadaMadera", 1, true, new String[]{"Tablones", "Palos"}, new int[]{2, 1}));
        recipes.add(new Recipe("Pico Piedra", "PicoPiedra", 1, true, new String[]{"Piedra", "Palos"}, new int[]{3, 2}));
        recipes.add(new Recipe("Espada Piedra", "EspadaPiedra", 1, true, new String[]{"Piedra", "Palos"}, new int[]{2, 1}));
        recipes.add(new Recipe("Pico Hierro", "PicoHierro", 1, true, new String[]{"Hierro", "Palos"}, new int[]{3, 2}));
        recipes.add(new Recipe("Espada Hierro", "EspadaHierro", 1, true, new String[]{"Hierro", "Palos"}, new int[]{2, 1}));
        recipes.add(new Recipe("Pico Diamante", "PicoDiamante", 1, true, new String[]{"Diamante", "Palos"}, new int[]{3, 2}));
        recipes.add(new Recipe("Guadana Shiraori", "Guadana", 1, true, new String[]{"Diamante", "Seda", "Palos"}, new int[]{2, 3, 2}));
        recipes.add(new Recipe("Corazon Vinculo", "Corazon", 1, true, new String[]{"Seda", "Hierro"}, new int[]{3, 1}));
        recipes.add(new Recipe("Orbe Evolucion", "OrbeEvo", 1, true, new String[]{"Diamante", "Seda"}, new int[]{2, 4}));
        recipes.add(new Recipe("Invocar Golem", "GolemCore", 1, true, new String[]{"Hierro", "Piedra"}, new int[]{4, 2}));
    }

    public void addItem(String item, int amount) {
        inv.put(item, inv.getOrDefault(item, 0) + amount);
    }

    public int getCount(String item) {
        return inv.getOrDefault(item, 0);
    }

    public boolean canCraft(Recipe r, boolean nearTable) {
        if (r.needsTable && !nearTable) return false;
        for (int i = 0; i < r.reqItems.length; i++) {
            if (getCount(r.reqItems[i]) < r.reqCounts[i]) return false;
        }
        return true;
    }

    public boolean craft(Recipe r, boolean nearTable) {
        if (!canCraft(r, nearTable)) return false;
        for (int i = 0; i < r.reqItems.length; i++) {
            String k = r.reqItems[i];
            inv.put(k, getCount(k) - r.reqCounts[i]);
        }
        addItem(r.resultItem, r.resultCount);
        return true;
    }
}
