package kr.co.opencraft.entity;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import kr.co.voxelite.physics.PhysicsSystem;

/** Chooses wandering routes and follows them using block collision. */
public abstract class PathfinderMob extends Mob {
    private static final float JUMP_PAUSE_SECONDS = 0.25f;
    private static final float WAYPOINT_TOLERANCE = 0.025f;
    private static final int[][] DIRECTIONS = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    private final MobPathfinder pathfinder;
    private final float walkSpeed;
    private final float turnSpeed;
    private final Deque<Vector3> route = new ArrayDeque<>();
    private Vector3 lastDestination;
    private float waitSeconds; // Negative once the mob has chosen its next move.
    private float facingYaw;
    private int[] pendingDirection;
    private boolean pendingJump;
    private float jumpPauseRemaining;
    private Vector3 jumpTarget;
    private boolean lookForLedgeFirst;
    private boolean followingStep;

    protected PathfinderMob(Vector3 startPosition, float width, float height,
                            float walkSpeed, float turnSpeed, float initialWaitSeconds, MobPathfinder pathfinder) {
        super(startPosition, width, height);
        this.pathfinder = pathfinder;
        this.walkSpeed = walkSpeed;
        this.turnSpeed = turnSpeed;
        this.waitSeconds = initialWaitSeconds;
    }

    protected float getWalkTargetWeight(int floorBlockType) {
        return 1f;
    }

    protected boolean canStartMoving() {
        return true;
    }

    protected float restAfterPath() {
        return 0f;
    }

    protected final float getWaitSeconds() {
        return waitSeconds;
    }

    public final float getFacingYaw() {
        return facingYaw;
    }

    private void moveInDirection(int[] direction, boolean jump, PhysicsSystem physics) {
        pendingDirection = direction;
        pendingJump = jump;
        turnBeforeMoving(0f, physics);
    }

    public void increaseDelta(float delta, PhysicsSystem physics) {
        if (waitSeconds >= 0f) {
            waitSeconds = Math.max(0f, waitSeconds - delta);
            if (waitSeconds == 0f && canStartMoving()) {
                waitSeconds = -1f;
                chooseNextMove(physics);
            }
        } else if (jumpTarget != null) {
            moveTowardJumpTarget(delta, physics);
        } else if (pendingDirection != null) {
            turnBeforeMoving(delta, physics);
        } else if (!route.isEmpty()) {
            followNextWaypoint(delta, physics);
        }
    }

    public void waitAfterCollision() {
        lookForLedgeFirst = true;
        pauseBeforeChoosing();
    }

    private void pauseBeforeChoosing() {
        route.clear();
        resetMovementIntent();
        waitSeconds = 1f;
    }

    private void resetMovementIntent() {
        pendingDirection = null;
        pendingJump = false;
        jumpPauseRemaining = 0f;
        jumpTarget = null;
        followingStep = false;
        getVelocity().x = 0f;
        getVelocity().z = 0f;
    }

    protected void chooseNextMove(PhysicsSystem physics) {
        if (pathfinder != null) {
            List<Vector3> path = pathfinder.findWanderPath(this, lastDestination);
            if (!path.isEmpty()) {
                followPath(path);
                return;
            }
        }

        boolean preferLedge = lookForLedgeFirst;
        lookForLedgeFirst = false;
        if (preferLedge && chooseLedge(physics)) {
            return;
        }

        List<int[]> directions = new ArrayList<>(DIRECTIONS.length);
        for (int[] direction : DIRECTIONS) {
            if (physics.canWalkOneBlock(this, direction[0], direction[1])) {
                directions.add(direction);
            }
        }
        if (directions.isEmpty()) {
            if (!preferLedge && chooseLedge(physics)) {
                return;
            }
            chooseDescent(physics);
            return;
        }

        moveInDirection(directions.get(MathUtils.random(directions.size() - 1)), false, physics);
    }

    public void followPath(List<Vector3> waypoints) {
        route.clear();
        resetMovementIntent();
        for (Vector3 waypoint : waypoints) {
            route.addLast(new Vector3(waypoint));
        }
        if (!route.isEmpty()) {
            lastDestination = route.peekLast();
        }
        waitSeconds = -1f;
    }

    private void followNextWaypoint(float delta, PhysicsSystem physics) {
        Vector3 target = route.peekFirst();
        Vector3 feet = getPosition();
        float dx = target.x - feet.x;
        float dz = target.z - feet.z;
        float distance = (float) Math.sqrt(dx * dx + dz * dz);
        if (distance <= WAYPOINT_TOLERANCE) {
            getVelocity().x = 0f;
            getVelocity().z = 0f;
            if (isOnGround()) {
                finishWaypoint(target);
            }
            return;
        }
        if (!followingStep) {
            if (!physics.canTraverse(this, feet, target)) {
                pauseBeforeChoosing();
                return;
            }
            if (!turnToward(dx, dz, delta)) {
                return;
            }
            if (target.y - feet.y > 0.5f) {
                pendingDirection = new int[] {Math.round(dx), Math.round(dz)};
                jumpPauseRemaining = JUMP_PAUSE_SECONDS;
                return;
            }
            followingStep = true;
        }
        float speed = Math.min(walkSpeed, distance / Math.max(delta, 1f / 60f));
        getVelocity().x = dx * speed / distance;
        getVelocity().z = dz * speed / distance;
    }

    private void finishWaypoint(Vector3 target) {
        if (Math.abs(getPosition().y - target.y) > 0.05f) {
            pauseBeforeChoosing();
            return;
        }
        route.removeFirst();
        resetMovementIntent();
        if (route.isEmpty()) {
            waitSeconds = restAfterPath();
        }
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

        if (!turnToward(x, z, delta)) {
            return;
        }

        if (pendingJump) {
            jumpPauseRemaining = JUMP_PAUSE_SECONDS;
            return;
        }

        pendingDirection = null;
        if (physics.canWalkOneBlock(this, x, z) || physics.canStepDownOneBlock(this, x, z)) {
            getVelocity().x = x * walkSpeed;
            getVelocity().z = z * walkSpeed;
        } else {
            pauseBeforeChoosing();
        }
    }

    private boolean turnToward(float x, float z, float delta) {
        float targetYaw = MathUtils.atan2(-z, x) * MathUtils.radiansToDegrees;
        float angleLeft = (targetYaw - facingYaw + 540f) % 360f - 180f;
        float turn = turnSpeed * delta;
        if (Math.abs(angleLeft) > turn) {
            facingYaw = (facingYaw + Math.copySign(turn, angleLeft) + 360f) % 360f;
            return false;
        }
        facingYaw = (targetYaw + 360f) % 360f;
        return true;
    }

    private void startJump(float delta, PhysicsSystem physics, int x, int z) {
        pendingJump = false;
        if (!physics.canClimbOneBlock(this, x, z)) {
            pauseBeforeChoosing();
            return;
        }

        Vector3 feet = getPosition();
        jumpTarget = !route.isEmpty() ? route.peekFirst() : new Vector3(x == 0 ? feet.x : Math.round(feet.x) + x,
            feet.y + 1f, z == 0 ? feet.z : Math.round(feet.z) + z);
        physics.tryJump(this);
        moveTowardJumpTarget(delta, physics);
    }

    public boolean isJumpingToLedge() {
        return jumpTarget != null;
    }

    private void moveTowardJumpTarget(float delta, PhysicsSystem physics) {
        Vector3 feet = getPosition();
        int x = pendingDirection[0];
        int z = pendingDirection[1];
        float remaining = (jumpTarget.x - feet.x) * x + (jumpTarget.z - feet.z) * z;
        if (isOnGround() && remaining <= WAYPOINT_TOLERANCE && !route.isEmpty()) {
            finishWaypoint(jumpTarget);
            return;
        }
        if (isOnGround() && (remaining <= 0.01f || feet.y < jumpTarget.y - 0.01f
            || !physics.canWalk(this, x, z, Math.min(remaining, 1f)))) {
            lookForLedgeFirst = feet.y >= jumpTarget.y - 0.01f;
            pauseBeforeChoosing();
            return;
        }
        float speed = MathUtils.clamp(remaining / Math.max(delta, 1f / 60f), 0f, walkSpeed);
        getVelocity().x = x * speed;
        getVelocity().z = z * speed;
    }

    private boolean chooseLedge(PhysicsSystem physics) {
        List<int[]> ledges = new ArrayList<>(DIRECTIONS.length);
        for (int[] direction : DIRECTIONS) {
            if (physics.canClimbOneBlock(this, direction[0], direction[1])) {
                ledges.add(direction);
            }
        }
        if (ledges.isEmpty()) {
            return false;
        }
        moveInDirection(ledges.get(MathUtils.random(ledges.size() - 1)), true, physics);
        return true;
    }

    private void chooseDescent(PhysicsSystem physics) {
        List<int[]> descents = new ArrayList<>(DIRECTIONS.length);
        for (int[] direction : DIRECTIONS) {
            if (physics.canStepDownOneBlock(this, direction[0], direction[1])) {
                descents.add(direction);
            }
        }
        if (descents.isEmpty()) {
            pauseBeforeChoosing();
            return;
        }
        moveInDirection(descents.get(MathUtils.random(descents.size() - 1)), false, physics);
    }
}
