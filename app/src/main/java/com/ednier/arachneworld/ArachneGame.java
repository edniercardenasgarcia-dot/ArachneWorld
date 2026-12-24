package com.ednier.arachneworld;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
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
import com.badlogic.gdx.graphics.g3d.environment.DirectionalLight;
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
public class ArachneGame extends ApplicationAdapter {
    private PerspectiveCamera cam;
    private ModelBatch modelBatch;
    private Environment env;
    private SpriteBatch batch;
    private ShapeRenderer shape;
    private BitmapFont font;

    private Model playerModel, maleModel, babyModel, scytheModel;
    private Model blockStone, blockCrystal, blockWeb, enemyModel;
    private ModelInstance playerInst, scytheInst;

    private final List<ModelInstance> worldBlocks = new ArrayList<>();
    private final List<Creature> entities = new ArrayList<>();

    private final Vector3 playerPos = new Vector3(0, 1, 0);
    private float playerYaw = 0f, velY = 0f, walkAnim = 0f, swingAnim = 0f;
    private float hp = 100f, maxHp = 100f, breedTimer = 0f;
    private boolean grounded = true, mated = false;
    private int selectedSlot = 0;

    private final String[] items = {
        "1.Guadana", "2.Telarana", "3.OjoEsp", "4.OrbeEvo", "5.Corazon",
        "6.PicoObs", "7.Espada", "8.Fruta", "9.Cristal", "10.Aliado"
    };

    private static class Creature {
        ModelInstance inst;
        Vector3 pos = new Vector3();
        float yaw, hp, maxHp, atkTimer, growTimer;
        int type; // 0=Macho, 1=Hijo, 2=Aliado, 3=Enemigo
    }
    @Override
    public void create() {
        modelBatch = new ModelBatch();
        batch = new SpriteBatch();
        shape = new ShapeRenderer();
        font = new BitmapFont();
        font.getData().setScale(1.8f);

        env = new Environment();
        env.set(new ColorAttribute(ColorAttribute.AmbientLight, 0.55f, 0.52f, 0.62f, 1f));
        env.add(new DirectionalLight().set(0.95f, 0.92f, 1f, -0.5f, -1f, -0.4f));

        cam = new PerspectiveCamera(65, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        cam.near = 0.2f;
        cam.far = 90f;

        playerModel = ArachneModelBuilder.buildAracne(false, 1.0f);
        maleModel = ArachneModelBuilder.buildAracne(true, 1.05f);
        babyModel = ArachneModelBuilder.buildAracne(false, 0.45f);
        scytheModel = ArachneModelBuilder.buildScythe();

        ModelBuilder mb = new ModelBuilder();
        long attr = Usage.Position | Usage.Normal;
        blockStone = mb.createBox(1f, 1f, 1f, new Material(ColorAttribute.createDiffuse(new Color(0.24f, 0.22f, 0.30f, 1f))), attr);
        blockCrystal = mb.createBox(1f, 1f, 1f, new Material(ColorAttribute.createDiffuse(new Color(0.75f, 0.25f, 0.90f, 1f))), attr);
        blockWeb = mb.createBox(0.9f, 0.9f, 0.9f, new Material(ColorAttribute.createDiffuse(new Color(0.95f, 0.95f, 0.98f, 1f))), attr);
        enemyModel = mb.createBox(0.9f, 1.1f, 0.9f, new Material(ColorAttribute.createDiffuse(new Color(0.18f, 0.72f, 0.25f, 1f))), attr);

        playerInst = new ModelInstance(playerModel);
        scytheInst = new ModelInstance(scytheModel);

        for (int x = -14; x <= 14; x++) {
            for (int z = -14; z <= 14; z++) {
                ModelInstance b = new ModelInstance((Math.abs(x) == 14 || Math.abs(z) == 14) ? blockCrystal : blockStone);
                b.transform.setToTranslation(x, 0.5f, z);
                worldBlocks.add(b);
            }
        }

        spawnCreature(0, 3f, 4f); // Aracne Macho pareja
        for (int i = 0; i < 4; i++) {
            spawnCreature(3, MathUtils.random(-10f, 10f), MathUtils.random(-10f, 10f));
        }
    }

    private void spawnCreature(int type, float x, float z) {
        Creature c = new Creature();
        c.type = type;
        c.pos.set(x, 1f, z);
        if (type == 0) { c.inst = new ModelInstance(maleModel); c.hp = c.maxHp = 180f; }
        else if (type == 1) { c.inst = new ModelInstance(babyModel); c.hp = c.maxHp = 80f; }
        else if (type == 2) { c.inst = new ModelInstance(maleModel); c.hp = c.maxHp = 120f; }
        else { c.inst = new ModelInstance(enemyModel); c.hp = c.maxHp = 70f; }
        entities.add(c);
    }
    @Override
    public void render() {
        float dt = Math.min(Gdx.graphics.getDeltaTime(), 0.05f);
        handleInput(dt);
        updateWorld(dt);

        Gdx.gl.glViewport(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        Gdx.gl.glClearColor(0.12f, 0.09f, 0.18f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT | GL20.GL_DEPTH_BUFFER_BIT);

        float rad = playerYaw * MathUtils.degreesToRadians;
        cam.position.set(playerPos.x - MathUtils.sin(rad) * 4.5f, playerPos.y + 2.6f, playerPos.z - MathUtils.cos(rad) * 4.5f);
        cam.lookAt(playerPos.x, playerPos.y + 1.2f, playerPos.z);
        cam.update();

        modelBatch.begin(cam);
        for (ModelInstance b : worldBlocks) modelBatch.render(b, env);

        float bob = MathUtils.sin(walkAnim) * 0.06f;
        playerInst.transform.setToTranslation(playerPos.x, playerPos.y + bob, playerPos.z);
        playerInst.transform.rotate(Vector3.Y, playerYaw);
        modelBatch.render(playerInst, env);

        if (selectedSlot == 0 || selectedSlot == 6) {
            scytheInst.transform.set(playerInst.transform);
            scytheInst.transform.translate(-0.34f, 0.85f, 0.42f);
            scytheInst.transform.rotate(Vector3.X, 25f + swingAnim * 75f);
            modelBatch.render(scytheInst, env);
        }

        for (Creature c : entities) {
            c.inst.transform.setToTranslation(c.pos.x, c.pos.y, c.pos.z);
            c.inst.transform.rotate(Vector3.Y, c.yaw);
            modelBatch.render(c.inst, env);
        }
        modelBatch.end();

        drawHUD();
    }
    private void handleInput(float dt) {
        float w = Gdx.graphics.getWidth(), h = Gdx.graphics.getHeight();
        boolean moving = false;

        for (int p = 0; p < 4; p++) {
            if (!Gdx.input.isTouched(p)) continue;
            float tx = Gdx.input.getX(p);
            float ty = h - Gdx.input.getY(p);

            if (ty < h * 0.14f) {
                selectedSlot = MathUtils.clamp((int) (tx / (w / 10f)), 0, 9);
            } else if (tx < w * 0.35f) {
                float dx = (tx - w * 0.16f) / (w * 0.12f);
                float dy = (ty - h * 0.32f) / (h * 0.18f);
                float rad = playerYaw * MathUtils.degreesToRadians;
                playerPos.x += (MathUtils.sin(rad) * dy - MathUtils.cos(rad) * dx) * 5.2f * dt;
                playerPos.z += (MathUtils.cos(rad) * dy + MathUtils.sin(rad) * dx) * 5.2f * dt;
                moving = true;
            } else if (tx > w * 0.78f && ty > h * 0.45f && grounded) {
                velY = 7.5f;
                grounded = false;
            } else if (tx > w * 0.78f && ty <= h * 0.45f) {
                if (swingAnim <= 0f) {
                    swingAnim = 1f;
                    useSelectedItem();
                }
            } else {
                playerYaw -= Gdx.input.getDeltaX(p) * 0.35f;
            }
        }

        if (moving) walkAnim += dt * 12f;
        if (swingAnim > 0f) swingAnim = Math.max(0f, swingAnim - dt * 3.5f);

        velY -= 18f * dt;
        playerPos.y += velY * dt;
        if (playerPos.y <= 1f) {
            playerPos.y = 1f;
            velY = 0f;
            grounded = true;
        }
        playerPos.x = MathUtils.clamp(playerPos.x, -13f, 13f);
        playerPos.z = MathUtils.clamp(playerPos.z, -13f, 13f);
    }

    private void useSelectedItem() {
        float rad = playerYaw * MathUtils.degreesToRadians;
        float fx = playerPos.x + MathUtils.sin(rad) * 2.2f;
        float fz = playerPos.z + MathUtils.cos(rad) * 2.2f;

        if (selectedSlot == 0 || selectedSlot == 6) {
            float dmg = (selectedSlot == 0) ? 45f : 28f;
            for (Creature c : entities) {
                if (c.type == 3 && c.pos.dst(playerPos) < 3.4f) c.hp -= dmg;
            }
        } else if (selectedSlot == 1 || selectedSlot == 8) {
            ModelInstance b = new ModelInstance(selectedSlot == 1 ? blockWeb : blockCrystal);
            b.transform.setToTranslation(Math.round(fx), 1.5f, Math.round(fz));
            worldBlocks.add(b);
        } else if (selectedSlot == 2) {
            playerPos.set(MathUtils.clamp(playerPos.x + MathUtils.sin(rad) * 6f, -13f, 13f), 1f, MathUtils.clamp(playerPos.z + MathUtils.cos(rad) * 6f, -13f, 13f));
        } else if (selectedSlot == 3 || selectedSlot == 7) {
            hp = Math.min(maxHp, hp + 40f);
        } else if (selectedSlot == 4) {
            for (Creature c : entities) {
                if (c.type == 0 && c.pos.dst(playerPos) < 3.5f) {
                    mated = true;
                    spawnCreature(1, c.pos.x + 1f, c.pos.z);
                }
            }
        } else if (selectedSlot == 5 && worldBlocks.size() > 841) {
            worldBlocks.remove(worldBlocks.size() - 1);
        } else if (selectedSlot == 9) {
            spawnCreature(2, fx, fz);
        }
    }
    private void updateWorld(float dt) {
        if (mated) {
            breedTimer += dt;
            if (breedTimer > 25f && entities.size() < 16) {
                breedTimer = 0f;
                spawnCreature(1, playerPos.x - 1.2f, playerPos.z - 1.2f);
            }
        }

        int enemies = 0;
        Iterator<Creature> it = entities.iterator();
        while (it.hasNext()) {
            Creature c = it.next();
            if (c.hp <= 0f) { it.remove(); continue; }
            if (c.type == 3) enemies++;

            if (c.type == 1) {
                c.growTimer += dt;
                if (c.growTimer > 30f) c.inst = new ModelInstance(playerModel);
            }

            Vector3 target = playerPos;
            if (c.type != 3) {
                for (Creature other : entities) {
                    if (other.type == 3 && other.pos.dst(c.pos) < 8f) { target = other.pos; break; }
                }
            }

            float dist = c.pos.dst(target);
            float stopDist = (target == playerPos && c.type != 3) ? 2.4f : 1.4f;
            if (dist > stopDist) {
                float dx = (target.x - c.pos.x) / dist;
                float dz = (target.z - c.pos.z) / dist;
                c.pos.x += dx * (c.type == 3 ? 2.4f : 3.4f) * dt;
                c.pos.z += dz * (c.type == 3 ? 2.4f : 3.4f) * dt;
                c.yaw = MathUtils.atan2(dx, dz) * MathUtils.radiansToDegrees;
            } else if (target != playerPos && c.type != 3) {
                c.atkTimer += dt;
                if (c.atkTimer > 1f) { c.atkTimer = 0f; for (Creature e : entities) if (e.pos == target) e.hp -= 18f; }
            } else if (c.type == 3 && dist <= 1.6f) {
                c.atkTimer += dt;
                if (c.atkTimer > 1.2f) { c.atkTimer = 0f; hp = Math.max(0f, hp - 8f); }
            }
        }
        if (enemies < 3) spawnCreature(3, MathUtils.random(-11f, 11f), MathUtils.random(-11f, 11f));
        if (hp <= 0f) { hp = maxHp; playerPos.set(0, 1, 0); }
    }

    private void drawHUD() {
        float w = Gdx.graphics.getWidth(), h = Gdx.graphics.getHeight();
        shape.begin(ShapeRenderer.ShapeType.Filled);
        shape.setColor(0.2f, 0.2f, 0.2f, 0.7f);
        shape.rect(20, h - 45, 260, 24);
        shape.setColor(0.92f, 0.15f, 0.45f, 1f);
        shape.rect(20, h - 45, 260 * (hp / maxHp), 24);

        shape.setColor(1f, 1f, 1f, 0.22f);
        shape.circle(w * 0.16f, h * 0.32f, h * 0.14f);
        shape.setColor(0.4f, 0.8f, 1f, 0.45f);
        shape.circle(w * 0.90f, h * 0.58f, h * 0.09f);
        shape.setColor(0.95f, 0.2f, 0.5f, 0.55f);
        shape.circle(w * 0.90f, h * 0.30f, h * 0.11f);

        float slotW = w / 10f;
        for (int i = 0; i < 10; i++) {
            shape.setColor(i == selectedSlot ? new Color(0.85f, 0.25f, 0.65f, 0.85f) : new Color(0.15f, 0.15f, 0.22f, 0.75f));
            shape.rect(i * slotW + 2, 4, slotW - 4, h * 0.12f);
        }
        shape.end();

        batch.begin();
        font.draw(batch, "Vida: " + (int) hp + (mated ? " | Pareja: SI" : " | Usa 5.Corazon en Macho"), 25, h - 55);
        font.draw(batch, "SALTAR", w * 0.85f, h * 0.60f);
        font.draw(batch, "USAR", w * 0.86f, h * 0.32f);
        for (int i = 0; i < 10; i++) {
            font.draw(batch, items[i], i * slotW + 6, h * 0.08f);
        }
        batch.end();
    }

    @Override
    public void dispose() {
        modelBatch.dispose(); batch.dispose(); shape.dispose(); font.dispose();
        playerModel.dispose(); maleModel.dispose(); babyModel.dispose(); scytheModel.dispose();
        blockStone.dispose(); blockCrystal.dispose(); blockWeb.dispose(); enemyModel.dispose();
    }
}
