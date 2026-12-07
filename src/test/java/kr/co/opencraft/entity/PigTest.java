package kr.co.opencraft.entity;

import com.badlogic.gdx.math.Vector3;
import kr.co.voxelite.physics.PhysicsSystem;
import kr.co.voxelite.world.BlockManager;
import kr.co.voxelite.world.World;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PigTest {
    @Test
    void waitsAndTakesTheOnlyOpenDirectionInADeadEnd() {
        World world = new World(new BlockManager());
        try {
            world.addBlock(new Vector3(0, 0, 0), 0);
            world.addBlock(new Vector3(-1, 0, 0), 0);
            world.addBlock(new Vector3(1, 1, 0), 0);
            world.addBlock(new Vector3(0, 1, 1), 0);
            world.addBlock(new Vector3(0, 1, -1), 0);
            world.addBlock(new Vector3(0, 2, 0), 0);
            world.addBlock(new Vector3(-1, 2, 0), 0);
            PhysicsSystem physics = new PhysicsSystem(world);
            Pig pig = new Pig(new Vector3(0.049f, 0.5f, 0));

            pig.increaseDelta(2f, physics);
            assertTrue(pig.getVelocity().isZero());
            float initialX = pig.getPosition().x;
            pig.increaseDelta(0.1f, physics);
            physics.update(pig, 0.1f);
            assertEquals(initialX, pig.getPosition().x);
            assertTrue(pig.getFacingYaw() > 180f && pig.getFacingYaw() < 360f);
            for (int frame = 0; frame < 180 && pig.getVelocity().isZero(); frame++) {
                pig.increaseDelta(1f / 60f, physics);
            }
            assertEquals(180f, pig.getFacingYaw(), 0.001f);
            assertTrue(pig.getVelocity().x < 0f);
            pig.waitAfterCollision();
            pig.increaseDelta(0.75f, physics);
            assertTrue(pig.getVelocity().isZero());
            pig.increaseDelta(0.25f, physics);
            assertTrue(pig.getVelocity().x < 0f);
            assertEquals(0f, pig.getVelocity().z);

            float startX = pig.getPosition().x;
            physics.update(pig, 0.1f);
            assertTrue(pig.getPosition().x < startX);
        } finally {
            world.dispose();
        }
    }

    @Test
    void facesTheLedgeThenJumpsOntoItWhenThereIsHeadClearance() {
        World world = new World(new BlockManager());
        try {
            world.addBlock(new Vector3(0, 0, 0), 0);
            world.addBlock(new Vector3(0, 1, -1), 0);
            Vector3 ceiling = new Vector3(0, 2, 0);
            world.addBlock(ceiling, 0);
            PhysicsSystem physics = new PhysicsSystem(world);
            Pig pig = new Pig(new Vector3(0f, 0.5f, 0f));

            pig.increaseDelta(2f, physics);
            assertEquals(new Vector3(0, 0.5f, 0), pig.getPosition());

            world.removeBlock(ceiling);
            pig.increaseDelta(1f, physics);
            pig.increaseDelta(0.1f, physics);
            assertTrue(pig.getFacingYaw() > 0f && pig.getFacingYaw() < 90f);
            assertTrue(pig.getVelocity().isZero());
            assertEquals(new Vector3(0, 0.5f, 0), pig.getPosition());

            for (int frame = 0; frame < 120 && Math.abs(pig.getFacingYaw() - 90f) > 0.001f; frame++) {
                pig.increaseDelta(1f / 60f, physics);
            }
            assertEquals(90f, pig.getFacingYaw(), 0.001f);
            assertTrue(pig.getVelocity().isZero());
            pig.increaseDelta(0.125f, physics);
            physics.update(pig, 0.125f);
            assertEquals(new Vector3(0, 0.5f, 0), pig.getPosition());
            assertTrue(pig.getVelocity().isZero());
            pig.increaseDelta(0.125f, physics);
            assertTrue(pig.getVelocity().y > 0f);
            assertTrue(pig.getVelocity().z < 0f);
            physics.update(pig, 1f / 60f);
            assertTrue(pig.getPosition().y > 0.5f && pig.getPosition().y < 1.5f);
            assertTrue(pig.getPosition().z < 0f);
            for (int frame = 0; frame < 12 && pig.getVelocity().z != 0f; frame++) {
                pig.increaseDelta(1f / 60f, physics);
                physics.update(pig, 1f / 60f);
            }
            assertEquals(0f, pig.getVelocity().z);
            assertTrue(pig.isJumpingToLedge());

            for (int i = 0; i < 120 && pig.isJumpingToLedge(); i++) {
                pig.increaseDelta(1f / 60f, physics);
                physics.update(pig, 1f / 60f);
            }
            assertEquals(1.5f, pig.getPosition().y, 0.001f);
            assertTrue(pig.getPosition().z < -0.5f);
            assertTrue(pig.isOnGround());
        } finally {
            world.dispose();
        }
    }

    @Test
    void takesASupportedDropOutOfADeadEnd() {
        World world = new World(new BlockManager());
        try {
            world.addBlock(new Vector3(0, 1, 0), 0);
            world.addBlock(new Vector3(1, 0, 0), 0);
            PhysicsSystem physics = new PhysicsSystem(world);
            Pig pig = new Pig(new Vector3(0, 1.5f, 0));

            pig.increaseDelta(2f, physics);
            assertTrue(pig.getVelocity().x > 0f);
            assertEquals(0f, pig.getVelocity().z);
            assertTrue(pig.isOnGround());
        } finally {
            world.dispose();
        }
    }

    @Test
    void retriesAfterTheGroundAppears() {
        World world = new World(new BlockManager());
        try {
            world.addBlock(new Vector3(0, 0, 0), 0);
            PhysicsSystem physics = new PhysicsSystem(world);
            Pig pig = new Pig(new Vector3(0, 0.5f, 0));

            pig.increaseDelta(2f, physics);
            assertTrue(pig.getVelocity().isZero());

            world.addBlock(new Vector3(1, 0, 0), 0);
            pig.increaseDelta(1f, physics);
            assertTrue(pig.getVelocity().x > 0f);
            assertEquals(0f, pig.getVelocity().z);
        } finally {
            world.dispose();
        }
    }
}
