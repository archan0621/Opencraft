package kr.co.opencraft.entity;

import com.badlogic.gdx.math.Vector3;

/** Common base for living OpenCraft entities. */
public abstract class Mob extends Entity {
    protected Mob(Vector3 startPosition, float width, float height) {
        super(startPosition, width, height);
    }
}
