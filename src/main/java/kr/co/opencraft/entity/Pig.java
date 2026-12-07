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
    private static final float LOOK_DISTANCE = 8f;
    private static final float MAX_HEAD_YAW = 70f;
    private static final float HEAD_CENTER_SECONDS = MAX_HEAD_YAW / TURN_SPEED;
    private float headYaw;
    private float headPitch;
    private float glanceYaw;
    private float glancePitch;
    private float glanceSeconds;
    private float nextGlanceSeconds = 0.35f;
    private boolean watchingPlayer;

    public Pig(Vector3 startPosition) {
        this(startPosition, null);
    }

    public Pig(Vector3 startPosition, MobPathfinder pathfinder) {
        super(startPosition, BODY_WIDTH, BODY_HEIGHT, WALK_SPEED, TURN_SPEED, 2f, pathfinder);
    }

    @Override
    protected boolean canStartMoving() {
        return !(watchingPlayer && glanceSeconds > 0f) && headYaw == 0f && headPitch == 0f;
    }

    @Override
    protected float restAfterPath() {
        return MathUtils.random(0.65f, 1.5f);
    }

    public float getHeadYaw() {
        return headYaw;
    }

    public float getHeadPitch() {
        return headPitch;
    }

    public void updateLook(float delta, Vector3 playerEyes) {
        float waitSeconds = getWaitSeconds();
        boolean resting = waitSeconds >= 0f && isOnGround()
            && getVelocity().x == 0f && getVelocity().z == 0f;
        if (resting && watchingPlayer && glanceSeconds > 0f) {
            glanceSeconds -= delta;
            if (!aimAtPlayer(playerEyes)) {
                glanceSeconds = 0f;
            }
        } else if (resting && waitSeconds > HEAD_CENTER_SECONDS) {
            updateGlance(delta, playerEyes);
        } else {
            glanceSeconds = 0f;
        }

        float turn = TURN_SPEED * delta;
        float targetYaw = glanceSeconds > 0f ? glanceYaw : 0f;
        float targetPitch = glanceSeconds > 0f ? glancePitch : 0f;
        headYaw += MathUtils.clamp(targetYaw - headYaw, -turn, turn);
        headPitch += MathUtils.clamp(targetPitch - headPitch, -turn, turn);
    }

    private void updateGlance(float delta, Vector3 playerEyes) {
        if (glanceSeconds > 0f) {
            glanceSeconds -= delta;
            return;
        }
        nextGlanceSeconds -= delta;
        if (nextGlanceSeconds > 0f) {
            return;
        }

        nextGlanceSeconds = MathUtils.random(0.2f, 0.75f);
        watchingPlayer = MathUtils.randomBoolean() && aimAtPlayer(playerEyes);
        if (watchingPlayer) {
            glanceSeconds = MathUtils.random(0.5f, 1.5f);
        } else {
            glanceSeconds = MathUtils.random(0.45f, 1f);
            glanceYaw = MathUtils.random(-30f, 30f);
            glancePitch = MathUtils.random(-18f, 8f);
        }
    }

    private boolean aimAtPlayer(Vector3 playerEyes) {
        Vector3 feet = getPosition();
        float dx = playerEyes.x - feet.x;
        float dy = playerEyes.y - (feet.y + BODY_HEIGHT * 0.65f);
        float dz = playerEyes.z - feet.z;
        float horizontalDistanceSquared = dx * dx + dz * dz;
        if (horizontalDistanceSquared < 0.001f || horizontalDistanceSquared + dy * dy > LOOK_DISTANCE * LOOK_DISTANCE) {
            return false;
        }
        float yaw = MathUtils.atan2(-dz, dx) * MathUtils.radiansToDegrees;
        float relativeYaw = (yaw - getFacingYaw() + 540f) % 360f - 180f;
        if (Math.abs(relativeYaw) > MAX_HEAD_YAW) {
            return false;
        }

        glanceYaw = relativeYaw;
        float pitch = MathUtils.atan2(dy, (float) Math.sqrt(horizontalDistanceSquared)) * MathUtils.radiansToDegrees;
        glancePitch = MathUtils.clamp(pitch, -30f, 30f);
        return true;
    }
}
