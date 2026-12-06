package kr.co.opencraft.entity;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;
import java.util.ArrayList;
import java.util.List;
import kr.co.voxelite.entity.Entity;
import kr.co.voxelite.physics.PhysicsSystem;

/**
 * Author archan, write by hand Hello world, My name is pig
 */
public class Pig extends Entity {
    public static final float BODY_HEIGHT = 0.9f;
    private static final float BODY_WIDTH = 0.9f;
    private static final float CAMERA_HEIGHT = 0.82f;
    private static final float WALK_SPEED = 3f;
    private static final float JUMP_PAUSE_SECONDS = 0.25f;
    private static final float TURN_DEGREES_PER_BLOCK = 160f;
    private static final int[][] DIRECTIONS = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
    private float waitSeconds = 0f;
    private float facingYaw;
    private int[] pendingDirection;
    private boolean pendingJump;
    private float jumpPauseRemaining;
    private Vector3 jumpTarget;

    private float elapsedSeconds = 0f;


    public Pig(Vector3 startPosition) {
        super(startPosition, BODY_WIDTH, BODY_HEIGHT);
    }

    public void increaseDelta(float delta, PhysicsSystem physics) {
        if (elapsedSeconds < 2.0f && elapsedSeconds + delta >= 2.0f) {
            System.out.println("2 second");
            elapsedSeconds += delta;
            chooseNewDirection(physics);
            return;
        }

        elapsedSeconds += delta;

        if (waitSeconds > 0f) {
            waitSeconds = Math.max(0f, waitSeconds - delta);
            if (waitSeconds == 0f) {
                chooseNewDirection(physics);
            }
        } else if (jumpTarget != null) {
            if (isOnGround()) {
                waitAfterCollision();
            } else {
                moveTowardJumpTarget(delta);
            }
        } else if (pendingDirection != null) {
            turnBeforeMoving(delta, physics);
        }

    }

    public void waitAfterCollision() {
        pendingDirection = null;
        pendingJump = false;
        jumpPauseRemaining = 0f;
        jumpTarget = null;
        waitSeconds = 1f;
        getVelocity().x = 0f;
        getVelocity().z = 0f;
    }

    private void chooseNewDirection(PhysicsSystem physics) {
        List<int[]> directions = new ArrayList<>(DIRECTIONS.length);
        for (int[] direction : DIRECTIONS) {
            if (physics.canWalkOneBlock(this, direction[0], direction[1])) {
                directions.add(direction);
            }
        }
        if (directions.isEmpty()) {
            climbOut(physics);
            return;
        }

        pendingDirection = directions.get(MathUtils.random(directions.size() - 1));
        turnBeforeMoving(0f, physics);
    }

    public float getFacingYaw() {
        return facingYaw;
    }

    private void turnBeforeMoving(float delta, PhysicsSystem physics) {
        int x = pendingDirection[0];
        int z = pendingDirection[1];
        if (jumpPauseRemaining > 0f) {
            jumpPauseRemaining -= delta;
            if (jumpPauseRemaining <= 0f) {
                startJump(delta, physics, x, z);
            }
            return;
        }

        float targetYaw = MathUtils.atan2(-z, x) * MathUtils.radiansToDegrees;
        float angleLeft = (targetYaw - facingYaw + 540f) % 360f - 180f;
        float turn = WALK_SPEED * TURN_DEGREES_PER_BLOCK * delta;
        if (Math.abs(angleLeft) > turn) {
            facingYaw = (facingYaw + Math.copySign(turn, angleLeft) + 360f) % 360f;
            return;
        }

        facingYaw = (targetYaw + 360f) % 360f;
        if (pendingJump) {
            jumpPauseRemaining = JUMP_PAUSE_SECONDS;
            return;
        }

        pendingDirection = null;
        if (physics.canWalkOneBlock(this, x, z)) {
            getVelocity().x = x * WALK_SPEED;
            getVelocity().z = z * WALK_SPEED;
        } else {
            waitAfterCollision();
        }
    }

    private void startJump(float delta, PhysicsSystem physics, int x, int z) {
        pendingJump = false;
        if (!physics.canClimbOneBlock(this, x, z)) {
            waitAfterCollision();
            return;
        }

        jumpTarget = new Vector3(getPosition()).add(x, 0f, z);
        physics.tryJump(this);
        moveTowardJumpTarget(delta);
    }

    public boolean isJumpingToLedge() {
        return jumpTarget != null;
    }

    private void moveTowardJumpTarget(float delta) {
        Vector3 feet = getPosition();
        int x = pendingDirection[0];
        int z = pendingDirection[1];
        float remaining = (jumpTarget.x - feet.x) * x + (jumpTarget.z - feet.z) * z;
        float speed = MathUtils.clamp(remaining / Math.max(delta, 1f / 60f), 0f, WALK_SPEED);
        getVelocity().x = x * speed;
        getVelocity().z = z * speed;
    }

    private void climbOut(PhysicsSystem physics) {
        List<int[]> ledges = new ArrayList<>(DIRECTIONS.length);
        for (int[] direction : DIRECTIONS) {
            if (physics.canClimbOneBlock(this, direction[0], direction[1])) {
                ledges.add(direction);
            }
        }
        if (ledges.isEmpty()) {
            waitAfterCollision();
            return;
        }
        pendingDirection = ledges.get(MathUtils.random(ledges.size() - 1));
        pendingJump = true;
        turnBeforeMoving(0f, physics);
    }
}
