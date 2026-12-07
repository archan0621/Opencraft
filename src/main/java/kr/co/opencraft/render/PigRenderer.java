package kr.co.opencraft.render;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.VertexAttributes.Usage;
import com.badlogic.gdx.graphics.g3d.Environment;
import com.badlogic.gdx.graphics.g3d.Material;
import com.badlogic.gdx.graphics.g3d.Model;
import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.attributes.TextureAttribute;
import com.badlogic.gdx.graphics.g3d.environment.DirectionalLight;
import com.badlogic.gdx.graphics.g3d.model.Node;
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder;
import com.badlogic.gdx.graphics.g3d.utils.shapebuilders.BoxShapeBuilder;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Quaternion;
import com.badlogic.gdx.math.Vector3;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import kr.co.opencraft.entity.Pig;
import kr.co.voxelient.camera.FPSCamera;

public class PigRenderer {
    private static final float MODEL_SCALE = 1.2f;
    private static final float WALK_CYCLE_DISTANCE = 0.9f * MODEL_SCALE;
    private static final float LEG_SWING = 30f;
    private static final String HEAD_ID = "head";
    private static final String[] LEG_IDS = {"front-left", "front-right", "rear-left", "rear-right"};
    private final Texture skin = new Texture(Gdx.files.internal("texture/entity/pig-skin.png"));
    private final ModelBatch batch = new ModelBatch();
    private final Environment lighting = new Environment();
    private final Model model;
    private final Map<Pig, PigPose> instances = new IdentityHashMap<>();

    public PigRenderer() {
        skin.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        model = buildModel();
        lighting.set(new ColorAttribute(ColorAttribute.AmbientLight, 0.72f, 0.69f, 0.72f, 1f));
        lighting.add(new DirectionalLight().set(0.62f, 0.59f, 0.55f, -1f, -2f, -1f));
    }

    public void render(FPSCamera camera, List<Pig> pigs) {
        instances.keySet().retainAll(pigs);
        if (pigs.isEmpty()) {
            return;
        }

        batch.begin(camera.getCamera());
        for (Pig pig : pigs) {
            PigPose pose = instances.computeIfAbsent(pig, key -> new PigPose(model, key.getPosition()));
            pose.update(pig);
            batch.render(pose.instance, lighting);
        }
        batch.end();
    }

    private Model buildModel() {
        ModelBuilder builder = new ModelBuilder();
        long attributes = Usage.Position | Usage.Normal | Usage.TextureCoordinates;
        Material coat = new Material(TextureAttribute.createDiffuse(skin));
        Material snout = new Material(TextureAttribute.createDiffuse(skin),
            ColorAttribute.createDiffuse(new Color(0.96f, 0.80f, 0.83f, 1f)));
        Material hooves = new Material(ColorAttribute.createDiffuse(Color.valueOf("644350")));
        Material face = new Material(ColorAttribute.createDiffuse(Color.valueOf("40303C")));

        builder.begin();
        var skinParts = builder.part("skin", GL20.GL_TRIANGLES, attributes, coat);
        BoxShapeBuilder.build(skinParts, -0.11f, 0.43f, 0f, 0.66f, 0.40f, 0.46f); // torso
        BoxShapeBuilder.build(skinParts, -0.436f, 0.52f, 0f, 0.13f, 0.065f, 0.069f); // tail

        addHead(builder, attributes, coat, snout, face);
        addLeg(builder, attributes, coat, hooves, LEG_IDS[0], 0.10f, -0.155f);
        addLeg(builder, attributes, coat, hooves, LEG_IDS[1], 0.10f, 0.155f);
        addLeg(builder, attributes, coat, hooves, LEG_IDS[2], -0.30f, -0.155f);
        addLeg(builder, attributes, coat, hooves, LEG_IDS[3], -0.30f, 0.155f);
        return builder.end();
    }

    private void addHead(ModelBuilder builder, long attributes, Material coat, Material snout, Material face) {
        Node head = builder.node();
        head.id = HEAD_ID;
        head.translation.set(0.15f, 0.50f, 0f);

        var skinParts = builder.part("head-skin", GL20.GL_TRIANGLES, attributes, coat);
        BoxShapeBuilder.build(skinParts, 0.12f, 0.03f, 0f, 0.32f, 0.33f, 0.34f); // head
        BoxShapeBuilder.build(skinParts, 0.06f, 0.24f, -0.104f, 0.13f, 0.17f, 0.085f);
        BoxShapeBuilder.build(skinParts, 0.06f, 0.24f, 0.104f, 0.13f, 0.17f, 0.085f);
        var muzzle = builder.part("muzzle", GL20.GL_TRIANGLES, attributes, snout);
        BoxShapeBuilder.build(muzzle, 0.294f, -0.02f, 0f, 0.14f, 0.14f, 0.225f);
        var features = builder.part("features", GL20.GL_TRIANGLES, attributes, face);
        for (float side : new float[] {-1f, 1f}) {
            BoxShapeBuilder.build(features, 0.20f, 0.09f, side * 0.172f, 0.055f, 0.048f, 0.018f); // eyes
            BoxShapeBuilder.build(features, 0.365f, -0.017f, side * 0.05f, 0.012f, 0.034f, 0.030f); // nostrils
        }
    }

    private void addLeg(ModelBuilder builder, long attributes, Material coat, Material hooves,
                        String id, float x, float z) {
        Node leg = builder.node();
        leg.id = id;
        leg.translation.set(x, 0.27f, z);
        var skinPart = builder.part(id + "-skin", GL20.GL_TRIANGLES, attributes, coat);
        BoxShapeBuilder.build(skinPart, 0f, -0.12f, 0f, 0.13f, 0.24f, 0.13f);
        var foot = builder.part(id + "-hoof", GL20.GL_TRIANGLES, attributes, hooves);
        BoxShapeBuilder.build(foot, 0f, -0.2325f, 0f, 0.135f, 0.075f, 0.135f);
    }

    private static final class PigPose {
        private final ModelInstance instance;
        private final Node head;
        private final Quaternion pitch = new Quaternion();
        private final Node[] legs = new Node[LEG_IDS.length];
        private final Vector3 lastFeet;
        private float cycleDistance;

        PigPose(Model model, Vector3 feet) {
            instance = new ModelInstance(model);
            head = instance.getNode(HEAD_ID);
            lastFeet = new Vector3(feet);
            for (int i = 0; i < legs.length; i++) {
                legs[i] = instance.getNode(LEG_IDS[i]);
            }
        }

        void update(Pig pig) {
            Vector3 feet = pig.getPosition();
            Vector3 velocity = pig.getVelocity();
            boolean walking = pig.isOnGround() && (velocity.x != 0f || velocity.z != 0f);
            if (walking) {
                float dx = feet.x - lastFeet.x;
                float dz = feet.z - lastFeet.z;
                cycleDistance = (cycleDistance + (float) Math.sqrt(dx * dx + dz * dz)) % WALK_CYCLE_DISTANCE;
            }
            lastFeet.set(feet);

            float swing = walking ? MathUtils.sin(cycleDistance / WALK_CYCLE_DISTANCE * MathUtils.PI2) * LEG_SWING : 0f;
            legs[0].rotation.setFromAxis(Vector3.Z, swing);
            legs[1].rotation.setFromAxis(Vector3.Z, -swing);
            legs[2].rotation.setFromAxis(Vector3.Z, -swing);
            legs[3].rotation.setFromAxis(Vector3.Z, swing);
            head.rotation.setFromAxis(Vector3.Y, pig.getHeadYaw())
                .mul(pitch.setFromAxis(Vector3.Z, pig.getHeadPitch()));
            instance.calculateTransforms();
            instance.transform.setToRotation(Vector3.Y, pig.getFacingYaw())
                .scale(MODEL_SCALE, MODEL_SCALE, MODEL_SCALE)
                .setTranslation(feet);
        }
    }

    public void dispose() {
        instances.clear();
        model.dispose();
        batch.dispose();
        skin.dispose();
    }
}
