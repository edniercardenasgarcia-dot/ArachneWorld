package com.ednier.arachneworld;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.VertexAttributes.Usage;
import com.badlogic.gdx.graphics.g3d.Material;
import com.badlogic.gdx.graphics.g3d.Model;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.model.Node;
import com.badlogic.gdx.graphics.g3d.utils.MeshPartBuilder;
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder;
import com.badlogic.gdx.math.Vector3;

public class ArachneModelBuilder {
    private static final long ATTRS = Usage.Position | Usage.Normal;

    private static Material mat(float r, float g, float b) {
        return new Material(ColorAttribute.createDiffuse(new Color(r, g, b, 1f)));
    }

    public static Model createShiraoriModel(boolean isMale, boolean isBaby) {
        ModelBuilder mb = new ModelBuilder();
        mb.begin();
        float s = isBaby ? 0.52f : 1.0f;

        Color skin = isMale ? new Color(0.86f, 0.76f, 0.72f, 1f) : new Color(0.98f, 0.90f, 0.88f, 1f);
        Color hair = isMale ? new Color(0.16f, 0.14f, 0.22f, 1f) : new Color(0.93f, 0.86f, 0.99f, 1f);
        Color armor = isMale ? new Color(0.22f, 0.10f, 0.16f, 1f) : new Color(0.96f, 0.94f, 0.99f, 1f);
        Color spiderCol = isMale ? new Color(0.14f, 0.12f, 0.16f, 1f) : new Color(0.95f, 0.93f, 0.98f, 1f);
        Color eyeCol = isMale ? new Color(0.95f, 0.15f, 0.25f, 1f) : new Color(0.98f, 0.30f, 0.65f, 1f);

        // Abdomen y cefalotorax aracnido
        Node body = mb.node();
        body.id = "spider_body";
        body.translation.set(0, 0.65f * s, 0);
        MeshPartBuilder b = mb.part("ceph", GL20.GL_TRIANGLES, ATTRS, new Material(ColorAttribute.createDiffuse(spiderCol)));
        b.box(0, 0, 0.20f * s, 0.56f * s, 0.38f * s, 0.65f * s);
        b.box(0, 0.08f * s, -0.45f * s, 0.78f * s, 0.55f * s, 0.82f * s);
        // Ojos aracnidos frontales
        MeshPartBuilder eyes = mb.part("sp_eyes", GL20.GL_TRIANGLES, ATTRS, new Material(ColorAttribute.createDiffuse(eyeCol)));
        eyes.box(-0.16f * s, 0.05f * s, 0.53f * s, 0.10f * s, 0.08f * s, 0.04f * s);
        eyes.box(0.16f * s, 0.05f * s, 0.53f * s, 0.10f * s, 0.08f * s, 0.04f * s);

        // Torso humano superior
        Node torso = mb.node();
        torso.id = "torso";
        torso.translation.set(0, 0.85f * s, 0.32f * s);
        MeshPartBuilder tb = mb.part("torso_m", GL20.GL_TRIANGLES, ATTRS, new Material(ColorAttribute.createDiffuse(armor)));
        tb.box(0, 0.30f * s, 0, 0.42f * s, 0.56f * s, 0.24f * s);
        if (!isMale && !isBaby) {
            MeshPartBuilder bust = mb.part("bust", GL20.GL_TRIANGLES, ATTRS, new Material(ColorAttribute.createDiffuse(armor)));
            bust.box(-0.10f * s, 0.36f * s, 0.14f * s, 0.17f * s, 0.17f * s, 0.14f * s);
            bust.box(0.10f * s, 0.36f * s, 0.14f * s, 0.17f * s, 0.17f * s, 0.14f * s);
        }

        // Cabeza y cabello en capas
        Node head = mb.node();
        head.id = "head";
        head.translation.set(0, 1.44f * s, 0.32f * s);
        MeshPartBuilder hb = mb.part("head_m", GL20.GL_TRIANGLES, ATTRS, new Material(ColorAttribute.createDiffuse(skin)));
        hb.box(0, 0.20f * s, 0, 0.38f * s, 0.38f * s, 0.38f * s);
        MeshPartBuilder he = mb.part("h_eyes", GL20.GL_TRIANGLES, ATTRS, new Material(ColorAttribute.createDiffuse(eyeCol)));
        he.box(-0.09f * s, 0.20f * s, 0.195f * s, 0.07f * s, 0.06f * s, 0.02f * s);
        he.box(0.09f * s, 0.20f * s, 0.195f * s, 0.07f * s, 0.06f * s, 0.02f * s);

        Node hairNode = mb.node();
        hairNode.id = "hair";
        hairNode.translation.set(0, 1.44f * s, 0.30f * s);
        MeshPartBuilder hr = mb.part("hair_m", GL20.GL_TRIANGLES, ATTRS, new Material(ColorAttribute.createDiffuse(hair)));
        hr.box(0, 0.39f * s, 0, 0.42f * s, 0.08f * s, 0.42f * s);
        hr.box(0, -0.08f * s, -0.20f * s, 0.44f * s, 0.85f * s, 0.10f * s);
        hr.box(-0.20f * s, 0.05f * s, 0.02f * s, 0.08f * s, 0.55f * s, 0.36f * s);
        hr.box(0.20f * s, 0.05f * s, 0.02f * s, 0.08f * s, 0.55f * s, 0.36f * s);

        // Brazo izquierdo
        Node armL = mb.node();
        armL.id = "armL";
        armL.translation.set(-0.28f * s, 1.35f * s, 0.32f * s);
        mb.part("armL_m", GL20.GL_TRIANGLES, ATTRS, new Material(ColorAttribute.createDiffuse(skin)))
          .box(0, -0.24f * s, 0, 0.12f * s, 0.48f * s, 0.12f * s);

        // Brazo derecho + Guadana
        Node armR = mb.node();
        armR.id = "armR";
        armR.translation.set(0.28f * s, 1.35f * s, 0.32f * s);
        mb.part("armR_m", GL20.GL_TRIANGLES, ATTRS, new Material(ColorAttribute.createDiffuse(skin)))
          .box(0, -0.24f * s, 0, 0.12f * s, 0.48f * s, 0.12f * s);
        if (!isMale && !isBaby) {
            mb.part("scythe_shaft", GL20.GL_TRIANGLES, ATTRS, mat(0.18f, 0.12f, 0.22f))
              .box(0, -0.45f * s, 0.25f * s, 0.05f * s, 0.05f * s, 1.55f * s);
            mb.part("scythe_blade", GL20.GL_TRIANGLES, ATTRS, mat(0.92f, 0.85f, 0.99f))
              .box(-0.22f * s, -0.45f * s, 0.95f * s, 0.55f * s, 0.04f * s, 0.18f * s);
        }

        // 8 patas articuladas en abanico
        float[] zOff = {0.32f, 0.10f, -0.14f, -0.38f};
        float[] yawSpread = {32f, 10f, -12f, -35f};
        for (int i = 0; i < 4; i++) {
            for (int side = -1; side <= 1; side += 2) {
                Node leg = mb.node();
                leg.id = (side < 0 ? "legL_" : "legR_") + i;
                leg.translation.set(side * 0.28f * s, 0.65f * s, zOff[i] * s);
                leg.rotation.setEulerAngles(side * yawSpread[i], 0, 0);
                MeshPartBuilder lp = mb.part("lp_" + i + "_" + side, GL20.GL_TRIANGLES, ATTRS, new Material(ColorAttribute.createDiffuse(spiderCol)));
                lp.box(side * 0.35f * s, 0.12f * s, 0, 0.70f * s, 0.09f * s, 0.09f * s);
                lp.box(side * 0.68f * s, -0.28f * s, 0, 0.08f * s, 0.76f * s, 0.08f * s);
            }
        }
        return mb.end();
    }

    public static Model createMobModel(String type) {
        ModelBuilder mb = new ModelBuilder();
        mb.begin();
        if ("Creeper".equals(type)) {
            Material green = mat(0.18f, 0.72f, 0.18f);
            Material dark = mat(0.05f, 0.05f, 0.05f);
            mb.part("body", GL20.GL_TRIANGLES, ATTRS, green).box(0, 0.9f, 0, 0.5f, 0.9f, 0.3f);
            Node head = mb.node(); head.id = "head"; head.translation.set(0, 1.55f, 0);
            mb.part("head_m", GL20.GL_TRIANGLES, ATTRS, green).box(0, 0, 0, 0.5f, 0.5f, 0.5f);
            mb.part("face", GL20.GL_TRIANGLES, ATTRS, dark).box(-0.11f, 0.06f, 0.26f, 0.10f, 0.10f, 0.02f);
            mb.part("face2", GL20.GL_TRIANGLES, ATTRS, dark).box(0.11f, 0.06f, 0.26f, 0.10f, 0.10f, 0.02f);
            mb.part("mouth", GL20.GL_TRIANGLES, ATTRS, dark).box(0, -0.10f, 0.26f, 0.18f, 0.14f, 0.02f);
            addBipedLimbs(mb, green, green, 0.45f, false);
        } else if ("Golem".equals(type)) {
            Material iron = mat(0.82f, 0.80f, 0.78f);
            Material vine = mat(0.25f, 0.60f, 0.22f);
            mb.part("body", GL20.GL_TRIANGLES, ATTRS, iron).box(0, 1.55f, 0, 1.15f, 1.10f, 0.65f);
            mb.part("vine", GL20.GL_TRIANGLES, ATTRS, vine).box(0.2f, 1.6f, 0.34f, 0.35f, 0.7f, 0.04f);
            Node head = mb.node(); head.id = "head"; head.translation.set(0, 2.35f, 0.1f);
            mb.part("head_m", GL20.GL_TRIANGLES, ATTRS, iron).box(0, 0, 0, 0.52f, 0.62f, 0.52f);
            mb.part("nose", GL20.GL_TRIANGLES, ATTRS, iron).box(0, -0.08f, 0.30f, 0.14f, 0.24f, 0.14f);
            addBipedLimbs(mb, iron, iron, 1.0f, true);
        } else if ("Wolf".equals(type)) {
            Material fur = mat(0.82f, 0.82f, 0.84f);
            Material collar = mat(0.90f, 0.15f, 0.15f);
            mb.part("body", GL20.GL_TRIANGLES, ATTRS, fur).box(0, 0.55f, -0.05f, 0.42f, 0.42f, 0.85f);
            mb.part("collar", GL20.GL_TRIANGLES, ATTRS, collar).box(0, 0.62f, 0.38f, 0.45f, 0.45f, 0.10f);
            Node head = mb.node(); head.id = "head"; head.translation.set(0, 0.68f, 0.52f);
            mb.part("head_m", GL20.GL_TRIANGLES, ATTRS, fur).box(0, 0, 0, 0.40f, 0.40f, 0.40f);
            mb.part("snout", GL20.GL_TRIANGLES, ATTRS, fur).box(0, -0.08f, 0.26f, 0.22f, 0.18f, 0.22f);
            addBipedLimbs(mb, fur, fur, 0.38f, false);
        } else if ("Enderman".equals(type)) {
            Material blk = mat(0.08f, 0.08f, 0.10f);
            Material purp = mat(0.85f, 0.20f, 0.95f);
            mb.part("body", GL20.GL_TRIANGLES, ATTRS, blk).box(0, 1.75f, 0, 0.52f, 0.95f, 0.28f);
            Node head = mb.node(); head.id = "head"; head.translation.set(0, 2.48f, 0);
            mb.part("head_m", GL20.GL_TRIANGLES, ATTRS, blk).box(0, 0, 0, 0.50f, 0.50f, 0.50f);
            mb.part("eyes", GL20.GL_TRIANGLES, ATTRS, purp).box(0, 0, 0.26f, 0.42f, 0.07f, 0.02f);
            addBipedLimbs(mb, blk, blk, 1.25f, false);
        } else {
            // Zombie / Skeleton
            boolean isSkel = "Skeleton".equals(type);
            Material headM = isSkel ? mat(0.88f, 0.88f, 0.85f) : mat(0.28f, 0.62f, 0.28f);
            Material shirtM = isSkel ? mat(0.85f, 0.85f, 0.82f) : mat(0.15f, 0.65f, 0.72f);
            Material pantsM = isSkel ? mat(0.82f, 0.82f, 0.80f) : mat(0.25f, 0.22f, 0.65f);
            mb.part("body", GL20.GL_TRIANGLES, ATTRS, shirtM).box(0, 1.15f, 0, 0.52f, 0.75f, 0.28f);
            Node head = mb.node(); head.id = "head"; head.translation.set(0, 1.78f, 0);
            mb.part("head_m", GL20.GL_TRIANGLES, ATTRS, headM).box(0, 0, 0, 0.50f, 0.50f, 0.50f);
            addBipedLimbs(mb, headM, pantsM, 0.75f, true);
        }
        return mb.end();
    }

        private static void addBipedLimbs(ModelBuilder mb, Material armMat, Material legMat, float legH, boolean armsForward) {
        float armW = 0.22f, armH = 0.72f;
        float legW = 0.24f;
        for (int s : new int[]{-1, 1}) {
            Node arm = mb.node();
            arm.id = s < 0 ? "armL" : "armR";
            arm.translation.set(s * 0.42f, legH + 0.65f, 0);
            if (armsForward) arm.rotation.setEulerAngles(0, 85f, 0);
            mb.part("arm", GL20.GL_TRIANGLES, ATTRS, armMat).box(0, -armH * 0.45f, 0, armW, armH, armW);

            Node leg = mb.node();
            leg.id = s < 0 ? "legL" : "legR";
            leg.translation.set(s * 0.16f, legH, 0);
            mb.part("leg", GL20.GL_TRIANGLES, ATTRS, legMat).box(0, -legH * 0.5f, 0, legW, legH, legW);
        }
    }
        public static void animateEntity(ModelInstance inst, float walkT, float atkT, boolean isSpider) {
        if (inst == null) return;
        float sw = (float)Math.sin(walkT * 8f) * 25f;
        if (isSpider) {
            for (int k = 0; k < 8; k++) {
                com.badlogic.gdx.graphics.g3d.model.Node leg = inst.getNode("leg" + k);
                if (leg != null) leg.rotation.setEulerAngles(0, (k % 2 == 0 ? sw : -sw), 0);
            }
        } else {
            com.badlogic.gdx.graphics.g3d.model.Node lL = inst.getNode("legL"), lR = inst.getNode("legR");
            if (lL != null) lL.rotation.setEulerAngles(0, sw, 0);
            if (lR != null) lR.rotation.setEulerAngles(0, -sw, 0);
        }
        com.badlogic.gdx.graphics.g3d.model.Node armR = inst.getNode("armR");
        if (armR != null && atkT > 0) armR.rotation.setEulerAngles(0, (float)Math.sin(atkT * 15f) * 65f, 0);
        inst.calculateTransforms();
    }

}
