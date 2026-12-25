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
            @Override
            public boolean touchDragged(int sx, int sy, int ptr) {
                float y = Gdx.graphics.getHeight() - sy;
                if (ptr == joyPtr) joyKnob.set(sx, y);
                else if (ptr == camPtr) {
                    camYaw -= (sx - lastCamTouch.x) * 0.35f;
                    camPitch = MathUtils.clamp(camPitch - (y - lastCamTouch.y) * 0.25f, -15f, 70f);
                    lastCamTouch.set(sx, y);
                }
                return true;
            }
            @Override
            public boolean touchUp(int sx, int sy, int ptr, int btn) {
                if (ptr == joyPtr) { joyPtr = -1; joyKnob.set(joyCenter); }
                if (ptr == camPtr) camPtr = -1;
                return true;
            }
        });
    }

    private boolean isNearCraftingTable() {
        int px = Math.round(playerPos.x), py = Math.round(playerPos.y), pz = Math.round(playerPos.z);
        for (int x = px - 3; x <= px + 3; x++)
            for (int y = py - 2; y <= py + 3; y++)
                for (int z = pz - 3; z <= pz + 3; z++)
                    if ("craft_table".equals(worldBlocks.get(key(x, y, z)))) return true;
        return false;
    }

    private Vector3 getTargetCoord(boolean adjacent) {
        float rad = camYaw * MathUtils.degreesToRadians;
        int dx = Math.round(-MathUtils.sin(rad)), dz = Math.round(-MathUtils.cos(rad));
        int bx = Math.round(playerPos.x) + dx, by = Math.round(playerPos.y), bz = Math.round(playerPos.z) + dz;
        if (!adjacent && !worldBlocks.containsKey(key(bx, by, bz))) by -= 1;
        return new Vector3(bx, by, bz);
    }

    private void mineBlock() {
        attackAnim = 1f;
        Vector3 c = getTargetCoord(false);
        String k = key((int)c.x, (int)c.y, (int)c.z);
        String b = worldBlocks.remove(k);
        if (b != null) {
            worldDirty = true;
            if ("grass_top".equals(b) || "dirt".equals(b)) craft.addItem("Tierra", 1);
            else if ("stone".equals(b) || "cobble".equals(b)) craft.addItem("Piedra", 1);
            else if ("wood".equals(b) || "planks".equals(b)) craft.addItem("Madera", 1);
            else if ("leaves".equals(b)) craft.addItem("Seda", 1);
            else if ("iron_ore".equals(b)) craft.addItem("Hierro", 1);
            else if ("diamond_ore".equals(b)) craft.addItem("Diamante", 1);
            else if ("craft_table".equals(b)) craft.addItem("MesaCrafteo", 1);
            statusMsg = "Picaste bloque: " + b;
        }
    }

    private void placeBlock() {
        String item = hotbar[selectedSlot];
        if ("GolemCore".equals(item) && craft.getCount(item) > 0) {
            craft.addItem(item, -1);
            entities.add(new Entity("Golem", true, false, new Vector3(playerPos.x + 1.5f, playerPos.y + 1, playerPos.z), mobModels.get("Golem"), 200));
            statusMsg = "Invocaste un Golem de Hierro aliado!";
            return;
        }
        String bType = null;
        if ("Tierra".equals(item)) bType = "dirt";
        else if ("Piedra".equals(item)) bType = "cobble";
        else if ("Tablones".equals(item)) bType = "planks";
        else if ("MesaCrafteo".equals(item)) bType = "craft_table";
        else if ("Antorcha".equals(item)) bType = "diamond_ore";
        if (bType != null && craft.getCount(item) > 0) {
            Vector3 c = getTargetCoord(true);
            String k = key((int)c.x, (int)c.y, (int)c.z);
            if (!worldBlocks.containsKey(k)) {
                worldBlocks.put(k, bType);
                craft.addItem(item, -1);
                worldDirty = true;
                statusMsg = "Colocaste: " + item;
            }
        }
    }

    private void doAttackOrUse() {
        attackAnim = 1f;
        String item = hotbar[selectedSlot];
        if ("OrbeEvo".equals(item) && craft.getCount(item) > 0) {
            craft.addItem(item, -1);
            evoStage++; maxHp += 50; hp = maxHp;
            statusMsg = "Evolucionaste a Fase " + evoStage + " (Vida Max: " + maxHp + ")!";
            return;
        }
        for (int i = entities.size() - 1; i >= 0; i--) {
            Entity e = entities.get(i);
            if (e.pos.dst(playerPos) < 3.2f) {
                if ("Corazon".equals(item) && "AracneMacho".equals(e.type) && craft.getCount(item) > 0) {
                    craft.addItem(item, -1);
                    entities.add(new Entity("CriaAracne", true, true, new Vector3(e.pos.x, e.pos.y + 0.5f, e.pos.z + 1), babyModel, 80));
                    statusMsg = "Nacio una Cria de Shiraori y Aracne Macho!";
                    return;
                }
                if (!e.ally) {
                    int dmg = "Guadana".equals(item) ? 35 : ("PicoPiedra".equals(item) ? 18 : 12);
                    e.hp -= dmg;
                    statusMsg = "Golpe a " + e.type + " (-" + dmg + " HP)";
                    if (e.hp <= 0) {
                        craft.addItem("Seda", 2);
                        if ("Enderman".equals(e.type)) craft.addItem("Diamante", 1);
                        entities.remove(i);
                        hp = Math.min(maxHp, hp + 10);
                        statusMsg = "Derrotaste a " + e.type + " (+Seda y +10 Vida Gula)";
                    }
                    return;
                }
            }
        }
    }

    @Override
    public void render() {
        float dt = Math.min(Gdx.graphics.getDeltaTime(), 0.05f);
        updateGame(dt);

        dayTime = (dayTime + dt * 0.006f) % 1f;
        float sun = 0.35f + 0.65f * Math.max(0f, MathUtils.sin(dayTime * MathUtils.PI2));
        Gdx.gl.glClearColor(0.45f * sun, 0.72f * sun, 0.98f * sun, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT | GL20.GL_DEPTH_BUFFER_BIT);

        if (worldDirty) rebuildVisibleBlocks();

        modelBatch.begin(cam);
        for (ModelInstance b : visibleBlocks) modelBatch.render(b, env);
        if (!firstPerson) modelBatch.render(playerInst, env);
        for (Entity e : entities) modelBatch.render(e.inst, env);
        modelBatch.end();

        renderHUD();
    }

    private void updateGame(float dt) {
        if (attackAnim > 0) attackAnim = Math.max(0, attackAnim - dt * 3.5f);

        float moveX = 0, moveZ = 0;
        if (joyPtr != -1) {
            float dx = MathUtils.clamp((joyKnob.x - joyCenter.x) / 60f, -1f, 1f);
            float dy = MathUtils.clamp((joyKnob.y - joyCenter.y) / 60f, -1f, 1f);
            float rad = camYaw * MathUtils.degreesToRadians;
            moveX = dx * MathUtils.cos(rad) - dy * MathUtils.sin(rad);
            moveZ = -dx * MathUtils.sin(rad) - dy * MathUtils.cos(rad);
            if (Math.abs(dx) > 0.1f || Math.abs(dy) > 0.1f) {
                playerYaw = MathUtils.atan2(moveX, moveZ) * MathUtils.radiansToDegrees;
                walkTime += dt;
            }
        }

        float speed = 5.2f + evoStage * 0.4f;
        float nx = MathUtils.clamp(playerPos.x + moveX * speed * dt, 1f, 30f);
        float nz = MathUtils.clamp(playerPos.z + moveZ * speed * dt, 1f, 30f);
        if (!isSolid(nx, playerPos.y + 0.2f, playerPos.z)) {
            if (Math.round(nx) != Math.round(playerPos.x)) worldDirty = true;
            playerPos.x = nx;
        }
        if (!isSolid(playerPos.x, playerPos.y + 0.2f, nz)) {
            if (Math.round(nz) != Math.round(playerPos.z)) worldDirty = true;
            playerPos.z = nz;
        }

        playerVel.y -= 20f * dt;
        float ny = playerPos.y + playerVel.y * dt;
        if (isSolid(playerPos.x, ny - 0.05f, playerPos.z) && playerVel.y <= 0) {
            playerPos.y = (float)Math.floor(ny - 0.05f) + 1.0f;
            playerVel.y = 0; onGround = true;
        } else {
            playerPos.y = Math.max(1f, ny);
            onGround = false;
        }

        playerInst.transform.setToTranslation(playerPos).rotate(Vector3.Y, playerYaw);
        ArachneModelBuilder.animateEntity(playerInst, walkTime, attackAnim, true);

        updateEntities(dt);
        updateCamera();
    }

    private boolean isSolid(float x, float y, float z) {
        return worldBlocks.containsKey(key(Math.round(x), Math.round(y), Math.round(z)));
    }

    private void updateEntities(float dt) {
        for (int i = entities.size() - 1; i >= 0; i--) {
            Entity e = entities.get(i);
            e.atkCd = Math.max(0, e.atkCd - dt);
            Vector3 target = null;
            if (e.ally) {
                for (Entity f : entities) if (!f.ally && f.pos.dst(e.pos) < 9f) { target = f.pos; break; }
                if (target == null && e.pos.dst(playerPos) > 3.2f) target = playerPos;
            } else {
                target = playerPos;
            }

            float yaw = 0;
            if (target != null && e.pos.dst(target) > 1.4f && e.pos.dst(target) < 16f) {
                float dx = target.x - e.pos.x, dz = target.z - e.pos.z;
                float len = (float)Math.sqrt(dx * dx + dz * dz);
                e.pos.x += (dx / len) * 2.6f * dt;
                e.pos.z += (dz / len) * 2.6f * dt;
                yaw = MathUtils.atan2(dx, dz) * MathUtils.radiansToDegrees;
                e.walkT += dt;
            }
            int gy = 1;
            for (int y = 12; y >= 0; y--) if (worldBlocks.containsKey(key(Math.round(e.pos.x), y, Math.round(e.pos.z)))) { gy = y + 1; break; }
            e.pos.y = gy;

            if (!e.ally && e.pos.dst(playerPos) < 1.8f && e.atkCd <= 0) {
                e.atkCd = 1.4f;
                if ("Creeper".equals(e.type)) {
                    hp = Math.max(10, hp - 25);
                    statusMsg = "Un Creeper exploto cerca (-25 HP)!";
                
                    entities.remove(i);
                    continue;
                } else {
                    hp = Math.max(10, hp - 8);
                    statusMsg = e.type + " te ataco (-8 HP)!";
                }
            }
            boolean isSp = e.type.contains("Aracne");
            e.inst.transform.setToTranslation(e.pos).rotate(Vector3.Y, yaw);
                        ArachneModelBuilder.animateEntity(e.inst, e.walkT, 0f, isSp);
        }
    }

    private void updateCamera() {
        float radY = (playerYaw + camYaw) * MathUtils.degreesToRadians;
        float radP = camPitch * MathUtils.degreesToRadians;
        float fx = MathUtils.sin(radY), fz = MathUtils.cos(radY);
        if (firstPerson) {
            cam.position.set(playerPos.x + fx * 0.4f, playerPos.y + 1.45f, playerPos.z + fz * 0.4f);
            cam.direction.set(fx * MathUtils.cos(radP), -MathUtils.sin(radP), fz * MathUtils.cos(radP)).nor();
        } else {
            float dist = 5.5f * MathUtils.cos(radP);
            cam.position.set(playerPos.x - fx * dist, playerPos.y + 1.2f + 5.5f * MathUtils.sin(radP), playerPos.z - fz * dist);
            cam.lookAt(playerPos.x, playerPos.y + 1.1f, playerPos.z);
        }
        cam.up.set(Vector3.Y);
        cam.update();
    }
    @Override
    public void dispose() {
        if (modelBatch != null) modelBatch.dispose();
        if (uiBatch != null) uiBatch.dispose();
        if (font != null) font.dispose();
        if (shapes != null) shapes.dispose();
        if (shiraoriModel != null) shiraoriModel.dispose();
        if (maleModel != null) maleModel.dispose();
        if (babyModel != null) babyModel.dispose();
        for (Model m : blockModels.values()) if (m != null) m.dispose();
        for (Model m : mobModels.values()) if (m != null) m.dispose();
    }
}
