package kr.co.opencraft.entity;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;

/**
 * Author archan, write by hand Hello world, My name is pig
 */
public class Pig extends Animal {
    public static final float BODY_HEIGHT = 0.9f;
    private static final float BODY_WIDTH = 0.9f;
    private static final float CAMERA_HEIGHT = 0.82f;
    private static final float WALK_SPEED = 1f;
    private static final float TURN_DEGREES_PER_BLOCK = 160f;
    private static final float TURN_SPEED = WALK_SPEED * TURN_DEGREES_PER_BLOCK;
    public Pig(Vector3 startPosition) {
        this(startPosition, null);
    }

    public Pig(Vector3 startPosition, MobPathfinder pathfinder) {
        super(startPosition, BODY_WIDTH, BODY_HEIGHT, WALK_SPEED, TURN_SPEED, 2f, pathfinder);
    }

    @Override
    protected float restAfterPath() {
        return MathUtils.random(0.65f, 1.5f);
    }
}
