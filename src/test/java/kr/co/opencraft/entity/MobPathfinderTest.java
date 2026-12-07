package kr.co.opencraft.entity;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.RandomXS128;
import com.badlogic.gdx.math.Vector3;
import java.util.List;
import kr.co.opencraft.world.BlockTypes;
import kr.co.voxelite.physics.PhysicsSystem;
import kr.co.voxelite.world.BlockManager;
import kr.co.voxelite.world.World;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MobPathfinderTest {
    @Test
    void usesOpenDiagonalsButWalksAroundBlockedCorners() {
        World world = new World(new BlockManager());
        try {
            for (int x = -1; x <= 3; x++) {
                for (int z = -1; z <= 3; z++) {
                    world.addBlock(new Vector3(x, 0, z), BlockTypes.GRASS);
                }
            }
            PhysicsSystem physics = new PhysicsSystem(world);
            MobPathfinder pathfinder = new MobPathfinder(world, physics);
            Pig pig = new Pig(new Vector3(0, 0.5f, 0));
            Vector3 goal = new Vector3(2, 0.5f, 2);
            assertEquals(List.of(new Vector3(1, 0.5f, 1), goal), pathfinder.findPath(pig, goal));

            world.addBlock(new Vector3(1, 1, 0), BlockTypes.MY_STONE);
            world.addBlock(new Vector3(1, 2, 0), BlockTypes.MY_STONE);
            List<Vector3> detour = pathfinder.findPath(pig, goal);
            assertEquals(new Vector3(0, 0.5f, 1), detour.get(0));
            assertEquals(goal, detour.get(detour.size() - 1));

            pig.followPath(detour);
            tickUntilArrival(pig, physics, goal);
        } finally {
            world.dispose();
        }
    }

    @Test
    void selectsAReachableDestinationAndStopsThereOnItsOwn() {
        World world = new World(new BlockManager());
        try {
            world.addBlock(new Vector3(0, 0, 0), BlockTypes.GRASS);
            world.addBlock(new Vector3(1, 0, 0), BlockTypes.GRASS);
            PhysicsSystem physics = new PhysicsSystem(world);
            Pig pig = new Pig(new Vector3(0, 0.5f, 0), new MobPathfinder(world, physics));
            tickUntilArrival(pig, physics, new Vector3(1, 0.5f, 0));
        } finally {
            world.dispose();
        }
    }

    @Test
    void usesTheAnimalsTerrainPreferenceWhenChoosingAWanderDestination() {
        World world = new World(new BlockManager());
        var originalRandom = MathUtils.random;
        try {
            MathUtils.random = new RandomXS128(42) {
                @Override
                public float nextFloat() {
                    return 0.55f;
                }
            };
            world.addBlock(new Vector3(-1, 0, 0), BlockTypes.DIRT);
            world.addBlock(new Vector3(0, 0, 0), BlockTypes.DIRT);
            world.addBlock(new Vector3(1, 0, 0), BlockTypes.GRASS);
            PhysicsSystem physics = new PhysicsSystem(world);
            MobPathfinder pathfinder = new MobPathfinder(world, physics);
            Vector3 start = new Vector3(0, 0.5f, 0);
            PathfinderMob mob = new PathfinderMob(start, 0.9f, 0.9f, 1f, 160f, 0f, pathfinder) {};
            Animal animal = new Pig(start, pathfinder);

            assertEquals(List.of(new Vector3(-1, 0.5f, 0)), pathfinder.findWanderPath(mob, null));
            assertEquals(List.of(new Vector3(1, 0.5f, 0)), pathfinder.findWanderPath(animal, null));
        } finally {
            MathUtils.random = originalRandom;
            world.dispose();
        }
    }

    @Test
    void usuallyPicksTheFlatDestinationWhenGrassIsAvailableAtBothHeights() {
        World world = new World(new BlockManager());
        var originalRandom = MathUtils.random;
        try {
            MathUtils.random = new RandomXS128(42);
            world.addBlock(new Vector3(0, 0, 0), BlockTypes.GRASS);
            world.addBlock(new Vector3(-1, 0, 0), BlockTypes.GRASS);
            world.addBlock(new Vector3(1, 1, 0), BlockTypes.GRASS);
            MobPathfinder pathfinder = new MobPathfinder(world, new PhysicsSystem(world));
            Pig pig = new Pig(new Vector3(0, 0.5f, 0));
            int flatChoices = 0;
            for (int trial = 0; trial < 128; trial++) {
                List<Vector3> path = pathfinder.findWanderPath(pig, null);
                if (path.get(path.size() - 1).y == 0.5f) {
                    flatChoices++;
                }
            }
            assertTrue(flatChoices > 90 && flatChoices < 128);
        } finally {
            MathUtils.random = originalRandom;
            world.dispose();
        }
    }

    @Test
    void followsARouteOverARiseAndDownAgain() {
        World world = new World(new BlockManager());
        try {
            world.addBlock(new Vector3(0, 0, 0), BlockTypes.GRASS);
            world.addBlock(new Vector3(1, 1, 0), BlockTypes.GRASS);
            world.addBlock(new Vector3(2, 0, 0), BlockTypes.DIRT);
            PhysicsSystem physics = new PhysicsSystem(world);
            MobPathfinder pathfinder = new MobPathfinder(world, physics);
            Pig pig = new Pig(new Vector3(0, 0.5f, 0));
            Vector3 goal = new Vector3(2, 0.5f, 0);
            List<Vector3> path = pathfinder.findPath(pig, goal);
            assertEquals(List.of(new Vector3(1, 1.5f, 0), goal), path);
            pig.followPath(path);
            tickUntilArrival(pig, physics, goal);
        } finally {
            world.dispose();
        }
    }

    private void tickUntilArrival(Pig pig, PhysicsSystem physics, Vector3 goal) {
        boolean arrived = false;
        for (int frame = 0; frame < 600; frame++) {
            pig.increaseDelta(1f / 60f, physics);
            float beforeX = pig.getVelocity().x;
            float beforeZ = pig.getVelocity().z;
            physics.update(pig, 1f / 60f);
            boolean blocked = (beforeX != 0f && pig.getVelocity().x == 0f)
                || (beforeZ != 0f && pig.getVelocity().z == 0f);
            assertFalse(blocked && !pig.isJumpingToLedge());
            if (pig.getPosition().epsilonEquals(goal, 0.035f) && pig.getVelocity().isZero()) {
                arrived = true;
                break;
            }
        }
        assertTrue(arrived, () -> "Pig stopped at " + pig.getPosition());
    }
}
