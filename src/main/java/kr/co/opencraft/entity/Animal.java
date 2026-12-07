package kr.co.opencraft.entity;

import com.badlogic.gdx.math.Vector3;
import kr.co.opencraft.world.BlockTypes;

public abstract class Animal extends PathfinderMob {
    protected Animal(Vector3 startPosition, float width, float height,
                     float walkSpeed, float turnSpeed, float initialWaitSeconds, MobPathfinder pathfinder) {
        super(startPosition, width, height, walkSpeed, turnSpeed, initialWaitSeconds, pathfinder);
    }

    @Override
    protected float getWalkTargetWeight(int floorBlockType) {
        return floorBlockType == BlockTypes.GRASS ? 2f : 1f;
    }
}
