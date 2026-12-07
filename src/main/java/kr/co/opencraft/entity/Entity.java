package kr.co.opencraft.entity;

import com.badlogic.gdx.math.Vector3;
import kr.co.voxelite.physics.PhysicsBody;

public abstract class Entity extends PhysicsBody {
    protected Entity(Vector3 startPosition, float width, float height) {
        super(startPosition, width, height);
    }
}
