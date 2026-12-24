                 package com.ednier.arachneworld;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.PerspectiveCamera;
import com.badlogic.gdx.graphics.VertexAttributes.Usage;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g3d.Environment;
import com.badlogic.gdx.graphics.g3d.Material;
import com.badlogic.gdx.graphics.g3d.Model;
import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.attributes.TextureAttribute;
import com.badlogic.gdx.graphics.g3d.environment.DirectionalLight;
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class ArachneGame extends ApplicationAdapter {
    private PerspectiveCamera cam;
    private ModelBatch modelBatch;
    private Environment env;
    private SpriteBatch uiBatch;
    private ShapeRenderer shapes;
    private BitmapFont font;

    private final Map<String, Model> blockModels = new HashMap<>();
    private final Map<String, String> worldBlocks = new HashMap<>();
    private final List<ModelInstance> visibleBlocks = new ArrayList<>();
    private boolean worldDirty = true;

    private Model shiraoriModel, maleModel, babyModel;
    private final Map<String, Model> mobModels = new HashMap<>();
    private ModelInstance playerInst;

    private final Vector3 playerPos = new Vector3(16, 8, 16);
    private final Vector3 playerVel = new Vector3();
    private float playerYaw = 0f, camYaw = 180f, camPitch = 22f;
    private boolean firstPerson = false, onGround = false;
    private float walkTime = 0f, attackAnim = 0f, dayTime = 0.25f;
    private int hp = 100, maxHp = 100, evoStage = 1;
    private String statusMsg = "Desliza pantalla para girar camara | PICAR / PONER / CRAFTEO";

    private CraftingSystem craft;
    private boolean craftOpen = false;
    private int selectedSlot = 0;
    private final String[] hotbar = {"Guadana", "PicoPiedra", "Tierra", "Piedra", "Tablones", "MesaCrafteo", "Antorcha", "Corazon", "OrbeEvo", "GolemCore"};

    private static class Entity {
        String type;
        boolean ally, isBaby;
        Vector3 pos = new Vector3();
        ModelInstance inst;
        int hp, maxHp;
        float walkT, atkCd, babyTimer;
        Entity(String t, boolean a, boolean b, Vector3 p, Model m, int h) {
            type = t; ally = a; isBaby = b; pos.set(p); inst = new ModelInstance(m); hp = maxHp = h;
        }
    }
    private final List<Entity> entities = new ArrayList<>();
    private final Random rng = new Random(123);

    private int joyPtr = -1, camPtr = -1;
    private final Vector2 joyCenter = new Vector2(), joyKnob = new Vector2(), lastCamTouch = new Vector2();

    private String key(int x, int y, int z) { return x + "," + y + "," + z; }

    @Override
    public void create() {
        TextureGenerator.init();
        craft = new CraftingSystem();

        cam = new PerspectiveCamera(67, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        cam.near = 0.2f; cam.far = 75f;

        modelBatch = new ModelBatch();
        uiBatch = new SpriteBatch();
        shapes = new ShapeRenderer();
        font = new BitmapFont();
        font.getData().setScale(1.8f);

        env = new Environment();
        env.set(new ColorAttribute(ColorAttribute.AmbientLight, 0.62f, 0.62f, 0.66f, 1f));
        env.add(new DirectionalLight().set(0.95f, 0.92f, 0.85f, -0.5f, -1f, -0.4f));

        ModelBuilder mb = new ModelBuilder();
        String[] bTypes = {"grass_top", "dirt", "stone", "wood", "leaves", "planks", "cobble", "diamond_ore", "iron_ore", "obsidian", "craft_table"};
        for (String bt : bTypes) {
            Material m = new Material(TextureAttribute.createDiffuse(TextureGenerator.textures.get(bt)));
            blockModels.put(bt, mb.createBox(1f, 1f, 1f, m, Usage.Position | Usage.Normal | Usage.TextureCoordinates));
        }

        shiraoriModel = ArachneModelBuilder.createShiraoriModel(false, false);
        maleModel = ArachneModelBuilder.createShiraoriModel(true, false);
        babyModel = ArachneModelBuilder.createShiraoriModel(false, true);
        playerInst = new ModelInstance(shiraoriModel);

        for (String mt : new String[]{"Zombie", "Skeleton", "Creeper", "Enderman", "Golem", "Wolf"}) {
            mobModels.put(mt, ArachneModelBuilder.createMobModel(mt));
        }

        generateWorld();
        spawnInitialEntities();
        setupInput();
    }

    private void generateWorld() {
        for (int x = 0; x < 32; x++) {
            for (int z = 0; z < 32; z++) {
                int h = 3 + (int)(Math.sin(x * 0.25) * 2 + Math.cos(z * 0.25) * 2);
                for (int y = 0; y <= h; y++) {
                    String b = (y == h) ? "grass_top" : (y >= h - 1 ? "dirt" : "stone");
                    if (y == 1 && rng.nextFloat() < 0.12f) b = "diamond_ore";
                    else if (y == 2 && rng.nextFloat() < 0.18f) b = "iron_ore";
                    worldBlocks.put(key(x, y, z), b);
                }
                if (x > 3 && x < 28 && z > 3 && z < 28 && rng.nextFloat() < 0.035f) {
                    for (int ty = 1; ty <= 4; ty++) worldBlocks.put(key(x, h + ty, z), "wood");
                    for (int lx = -1; lx <= 1; lx++)
                        for (int lz = -1; lz <= 1; lz++)
                            for (int ly = 4; ly <= 5; ly++)
                                worldBlocks.put(key(x + lx, h + ly, z + lz), "leaves");
                }
            }
        }
        worldBlocks.put(key(17, 6, 16), "craft_table");
    }

    private void spawnInitialEntities() {
        entities.add(new Entity("AracneMacho", true, false, new Vector3(18, 8, 18), maleModel, 150));
        entities.add(new Entity("Wolf", true, false, new Vector3(14, 8, 15), mobModels.get("Wolf"), 60));
        String[] foes = {"Zombie", "Skeleton", "Creeper", "Enderman"};
        for (int i = 0; i < 6; i++) {
            String f = foes[i % foes.length];
            entities.add(new Entity(f, false, false, new Vector3(6 + rng.nextInt(20), 8, 6 + rng.nextInt(20)), mobModels.get(f), 50));
        }
    }

    private void rebuildVisibleBlocks() {
        visibleBlocks.clear();
        int px = Math.round(playerPos.x), pz = Math.round(playerPos.z);
        for (int x = px - 12; x <= px + 12; x++) {
            for (int z = pz - 12; z <= pz + 12; z++) {
                for (int y = 0; y <= 14; y++) {
                    String b = worldBlocks.get(key(x, y, z));
                    if (b == null) continue;
                    boolean exposed = !worldBlocks.containsKey(key(x, y + 1, z)) || !worldBlocks.containsKey(key(x + 1, y, z))
                            || !worldBlocks.containsKey(key(x - 1, y, z)) || !worldBlocks.containsKey(key(x, y, z + 1))
                            || !worldBlocks.containsKey(key(x, y, z - 1));
                    if (exposed) {
                        ModelInstance mi = new ModelInstance(blockModels.get(b));
                        mi.transform.setToTranslation(x, y, z);
                        visibleBlocks.add(mi);
                    }
                }
            }
        }
        worldDirty = false;
    }

    private void setupInput() {
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean touchDown(int sx, int sy, int ptr, int btn) {
                float w = Gdx.graphics.getWidth(), h = Gdx.graphics.getHeight();
                float y = h - sy;
                if (craftOpen) {
                    if (sx > w * 0.78f && y > h * 0.78f) { craftOpen = false; return true; }
                    int idx = (int)((h * 0.80f - y) / (h * 0.052f));
                    if (idx >= 0 && idx < craft.recipes.size()) {
                        CraftingSystem.Recipe r = craft.recipes.get(idx);
                        boolean near = isNearCraftingTable();
                        if (craft.craft(r, near)) statusMsg = "Fabricado: " + r.name;
                        else statusMsg = r.needsTable && !near ? "Necesitas estar cerca de una Mesa de Crafteo!" : "Faltan materiales!";
                    }
                    return true;
                }
                if (y < h * 0.14f) {
                    selectedSlot = Math.min(9, (int)(sx / (w / 10f)));
                    statusMsg = "Equipado: " + hotbar[selectedSlot] + " (" + craft.getCount(hotbar[selectedSlot]) + ")";
                    return true;
                }
                if (sx > w * 0.82f && y > h * 0.80f) { firstPerson = !firstPerson; return true; }
                if (sx > w * 0.66f && sx <= w * 0.82f && y > h * 0.80f) { craftOpen = true; return true; }
                if (sx > w * 0.83f && y > h * 0.52f && y <= h * 0.68f) { if (onGround) { playerVel.y = 8.2f; onGround = false; } return true; }
                if (sx > w * 0.83f && y > h * 0.34f && y <= h * 0.50f) { doAttackOrUse(); return true; }
                if (sx > w * 0.83f && y > h * 0.16f && y <= h * 0.32f) { mineBlock(); return true; }
                if (sx > w * 0.68f && sx <= w * 0.82f && y > h * 0.16f && y <= h * 0.32f) { placeBlock(); return true; }

                if (sx < w * 0.35f && joyPtr == -1) {
                    joyPtr = ptr; joyCenter.set(sx, y); joyKnob.set(sx, y);
                } else if (camPtr == -1) {
                    camPtr = ptr; lastCamTouch.set(sx, y);
                }
                return true;
            }
