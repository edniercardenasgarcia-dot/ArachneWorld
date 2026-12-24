package com.ednier.arachneworld;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.VertexAttributes.Usage;
import com.badlogic.gdx.graphics.g3d.Material;
import com.badlogic.gdx.graphics.g3d.Model;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.utils.MeshPartBuilder;
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder;

public class ArachneModelBuilder {

    public static Model buildAracne(boolean isMale, float scale) {
        ModelBuilder mb = new ModelBuilder();
        mb.begin();
        long attr = Usage.Position | Usage.Normal;

        Material skin = new Material(ColorAttribute.createDiffuse(isMale ? new Color(0.95f, 0.84f, 0.76f, 1f) : new Color(1.0f, 0.89f, 0.82f, 1f)));
        Material hair = new Material(ColorAttribute.createDiffuse(isMale ? new Color(0.75f, 0.78f, 0.88f, 1f) : new Color(0.93f, 0.86f, 0.96f, 1f)));
        Material eyeRed = new Material(ColorAttribute.createDiffuse(isMale ? new Color(0.3f, 0.5f, 0.95f, 1f) : new Color(0.88f, 0.1f, 0.28f, 1f)));
        Material topCloth = new Material(ColorAttribute.createDiffuse(isMale ? new Color(0.18f, 0.18f, 0.24f, 1f) : new Color(0.98f, 0.98f, 1.0f, 1f)));
        Material darkTrim = new Material(ColorAttribute.createDiffuse(new Color(0.14f, 0.14f, 0.18f, 1f)));
        Material shellWhite = new Material(ColorAttribute.createDiffuse(isMale ? new Color(0.25f, 0.24f, 0.32f, 1f) : new Color(0.96f, 0.96f, 0.99f, 1f)));
        Material spiderEye = new Material(ColorAttribute.createDiffuse(isMale ? new Color(0.2f, 0.7f, 1.0f, 1f) : new Color(0.95f, 0.12f, 0.48f, 1f)));
        MeshPartBuilder p = mb.part("head", GL20.GL_TRIANGLES, attr, skin);
        p.box(0, 1.48f * scale, 0.35f * scale, 0.42f * scale, 0.42f * scale, 0.42f * scale);

        p = mb.part("eyes", GL20.GL_TRIANGLES, attr, eyeRed);
        p.box(-0.10f * scale, 1.48f * scale, 0.565f * scale, 0.06f * scale, 0.07f * scale, 0.02f * scale);
        p.box(0.10f * scale, 1.48f * scale, 0.565f * scale, 0.06f * scale, 0.07f * scale, 0.02f * scale);

        p = mb.part("hair", GL20.GL_TRIANGLES, attr, hair);
        p.box(0, 1.70f * scale, 0.33f * scale, 0.46f * scale, 0.08f * scale, 0.46f * scale);
        p.box(0, 1.25f * scale, 0.12f * scale, 0.48f * scale, 0.88f * scale, 0.10f * scale);
        p.box(-0.23f * scale, 1.42f * scale, 0.35f * scale, 0.06f * scale, 0.48f * scale, 0.44f * scale);
        p.box(0.23f * scale, 1.42f * scale, 0.35f * scale, 0.06f * scale, 0.48f * scale, 0.44f * scale);
        if (!isMale) {
            p.box(0.18f * scale, 1.18f * scale, 0.54f * scale, 0.08f * scale, 0.58f * scale, 0.08f * scale);
        }

        p = mb.part("torso", GL20.GL_TRIANGLES, attr, skin);
        p.box(0, 1.02f * scale, 0.35f * scale, 0.36f * scale, 0.50f * scale, 0.22f * scale);

        p = mb.part("choker", GL20.GL_TRIANGLES, attr, darkTrim);
        p.box(0, 1.26f * scale, 0.35f * scale, 0.22f * scale, 0.04f * scale, 0.22f * scale);

        p = mb.part("top", GL20.GL_TRIANGLES, attr, topCloth);
        p.box(0, 1.12f * scale, 0.35f * scale, 0.38f * scale, 0.26f * scale, 0.24f * scale);
        if (!isMale) {
            p.box(-0.09f * scale, 1.11f * scale, 0.48f * scale, 0.15f * scale, 0.15f * scale, 0.12f * scale);
            p.box(0.09f * scale, 1.11f * scale, 0.48f * scale, 0.15f * scale, 0.15f * scale, 0.12f * scale);
        }

        p = mb.part("arms", GL20.GL_TRIANGLES, attr, skin);
        p.box(-0.27f * scale, 0.98f * scale, 0.35f * scale, 0.13f * scale, 0.52f * scale, 0.13f * scale);
        p.box(0.27f * scale, 0.98f * scale, 0.35f * scale, 0.13f * scale, 0.52f * scale, 0.13f * scale);
        p = mb.part("petals", GL20.GL_TRIANGLES, attr, shellWhite);
        p.box(0, 0.80f * scale, 0.14f * scale, 0.54f * scale, 0.22f * scale, 0.10f * scale);
        p.box(-0.25f * scale, 0.78f * scale, 0.34f * scale, 0.10f * scale, 0.18f * scale, 0.34f * scale);
        p.box(0.25f * scale, 0.78f * scale, 0.34f * scale, 0.10f * scale, 0.18f * scale, 0.34f * scale);

        p = mb.part("spiderHead", GL20.GL_TRIANGLES, attr, shellWhite);
        p.box(0, 0.62f * scale, 0.42f * scale, 0.48f * scale, 0.28f * scale, 0.40f * scale);

        p = mb.part("spiderEyes", GL20.GL_TRIANGLES, attr, spiderEye);
        p.box(-0.11f * scale, 0.62f * scale, 0.625f * scale, 0.08f * scale, 0.08f * scale, 0.02f * scale);
        p.box(0.11f * scale, 0.62f * scale, 0.625f * scale, 0.08f * scale, 0.08f * scale, 0.02f * scale);
        p.box(-0.20f * scale, 0.66f * scale, 0.625f * scale, 0.05f * scale, 0.05f * scale, 0.02f * scale);
        p.box(0.20f * scale, 0.66f * scale, 0.625f * scale, 0.05f * scale, 0.05f * scale, 0.02f * scale);

        p = mb.part("abdomen", GL20.GL_TRIANGLES, attr, shellWhite);
        p.box(0, 0.58f * scale, 0.0f, 0.56f * scale, 0.34f * scale, 0.52f * scale);
        p.box(0, 0.72f * scale, -0.62f * scale, 0.82f * scale, 0.60f * scale, 0.86f * scale);
        p.box(-0.46f * scale, 0.86f * scale, -0.45f * scale, 0.16f * scale, 0.26f * scale, 0.22f * scale);
        p.box(0.46f * scale, 0.86f * scale, -0.45f * scale, 0.16f * scale, 0.26f * scale, 0.22f * scale);

        p = mb.part("abdomenStripe", GL20.GL_TRIANGLES, attr, darkTrim);
        p.box(0, 0.72f * scale, -0.62f * scale, 0.84f * scale, 0.10f * scale, 0.88f * scale);
        float[] zOffsets = {0.24f, 0.08f, -0.08f, -0.24f};
        float[] spreadZ = {0.35f, 0.12f, -0.12f, -0.35f};
        for (int i = 0; i < 4; i++) {
            float z0 = zOffsets[i] * scale;
            float z1 = (zOffsets[i] + spreadZ[i]) * scale;

            p = mb.part("legL" + i, GL20.GL_TRIANGLES, attr, shellWhite);
            p.box(-0.55f * scale, 0.42f * scale, (z0 + z1) * 0.5f, 0.58f * scale, 0.09f * scale, 0.09f * scale);
            p = mb.part("tipL" + i, GL20.GL_TRIANGLES, attr, darkTrim);
            p.box(-0.84f * scale, 0.18f * scale, z1, 0.08f * scale, 0.42f * scale, 0.08f * scale);

            p = mb.part("legR" + i, GL20.GL_TRIANGLES, attr, shellWhite);
            p.box(0.55f * scale, 0.42f * scale, (z0 + z1) * 0.5f, 0.58f * scale, 0.09f * scale, 0.09f * scale);
            p = mb.part("tipR" + i, GL20.GL_TRIANGLES, attr, darkTrim);
            p.box(0.84f * scale, 0.18f * scale, z1, 0.08f * scale, 0.42f * scale, 0.08f * scale);
        }

        return mb.end();
    }

    public static Model buildScythe() {
        ModelBuilder mb = new ModelBuilder();
        mb.begin();
        long attr = Usage.Position | Usage.Normal;
        Material shaft = new Material(ColorAttribute.createDiffuse(new Color(0.15f, 0.12f, 0.22f, 1f)));
        Material blade = new Material(ColorAttribute.createDiffuse(new Color(0.92f, 0.88f, 0.98f, 1f)));
        Material edge = new Material(ColorAttribute.createDiffuse(new Color(0.95f, 0.15f, 0.55f, 1f)));

        MeshPartBuilder p = mb.part("shaft", GL20.GL_TRIANGLES, attr, shaft);
        p.box(0, 0.65f, 0, 0.05f, 1.65f, 0.05f);
        p = mb.part("blade", GL20.GL_TRIANGLES, attr, blade);
        p.box(0.28f, 1.42f, 0, 0.62f, 0.14f, 0.03f);
        p.box(0.55f, 1.30f, 0, 0.16f, 0.24f, 0.03f);
        p = mb.part("edge", GL20.GL_TRIANGLES, attr, edge);
        p.box(0.30f, 1.34f, 0, 0.60f, 0.04f, 0.035f);
        return mb.end();
    }
}
