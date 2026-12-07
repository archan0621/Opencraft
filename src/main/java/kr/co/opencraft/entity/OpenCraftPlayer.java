package kr.co.opencraft.entity;

import com.badlogic.gdx.math.Vector3;
import kr.co.voxelite.entity.PlayerView;
import kr.co.voxelite.physics.PhysicsBody;

public class OpenCraftPlayer extends Mob implements PlayerView {
    public static final float BODY_HEIGHT = 1.8f;
    private static final float BODY_WIDTH = 0.6f;
    private static final float CAMERA_HEIGHT = 1.62f;
    private boolean flyMode = false;
    
    public static final float FLY_SPEED = 8f;
    
    public OpenCraftPlayer(Vector3 startPosition) {
        super(startPosition, BODY_WIDTH, BODY_HEIGHT);
    }
    
    @Override
    public PhysicsBody getBody() {
        return this;
    }

    @Override
    public Vector3 getEyePosition() {
        Vector3 feet = getPosition();
        return new Vector3(feet.x, feet.y + CAMERA_HEIGHT, feet.z);
    }

    /**
     * Check if fly mode is enabled.
     */
    public boolean isFlyMode() {
        return flyMode;
    }
    
    /**
     * Set fly mode state.
     * When entering fly mode, disables gravity and resets vertical velocity.
     */
    public void setFlyMode(boolean flyMode) {
        this.flyMode = flyMode;
        
        // Engine integration: disable gravity via engine's extension point
        setGravityEnabled(!flyMode);
        
        if (flyMode) {
            // Reset vertical velocity when entering fly mode
            getVelocity().y = 0;
        }
    }
    
    /**
     * Toggle fly mode on/off.
     */
    public void toggleFlyMode() {
        setFlyMode(!flyMode);
    }
    
    /**
     * Auto-disable fly mode when landing (called by app logic).
     */
    public void onLanding() {
        if (flyMode) {
            setFlyMode(false);
            System.out.println("[OpenCraftPlayer] Fly mode disabled: landed on ground");
        }
    }
}
