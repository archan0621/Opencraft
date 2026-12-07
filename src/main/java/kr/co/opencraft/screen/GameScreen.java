package kr.co.opencraft.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import java.util.ArrayList;
import java.util.List;
import kr.co.opencraft.engine.OpenCraftGame;
import kr.co.opencraft.entity.Pig;
import kr.co.opencraft.entity.MobPathfinder;
import kr.co.opencraft.input.InputHandler;
import kr.co.opencraft.render.PigRenderer;
import kr.co.opencraft.ui.Hotbar;
import kr.co.opencraft.ui.HotbarRenderer;
import kr.co.voxelite.engine.VoxeliteEngine;
import kr.co.voxelient.engine.VoxelientEngine;
import kr.co.opencraft.entity.OpenCraftPlayer;
import kr.co.opencraft.camera.OpenCraftCameraController;
import kr.co.opencraft.world.BlockRenderLayerProvider;
import kr.co.opencraft.world.BlockTextureProvider;
import kr.co.opencraft.world.BlockTypes;
import kr.co.opencraft.world.OpenCraftBlockRegistry;
import kr.co.voxelite.util.PerformanceLogger;

public class GameScreen implements Screen {
    private final OpenCraftGame game;
    private final VoxeliteEngine coreEngine;
    private OpenCraftPlayer player;
    private VoxelientEngine clientEngine;
    private InputHandler inputHandler;
    private OpenCraftCameraController cameraController;
    private HotbarRenderer hotbarRenderer;
    private PigRenderer pigRenderer;
    private Stage pauseStage;
    private Skin pauseSkin;
    private boolean paused;
    private boolean exitRequested;
    private boolean disposed;

    private List<Pig> pigList = new ArrayList<>();

    public GameScreen(OpenCraftGame game, VoxeliteEngine engine, OpenCraftPlayer player) {
        this.game = game;
        this.coreEngine = engine;
        this.player = player;
    }

    @Override
    public void show() {
        System.out.println("[GameScreen] show()");

        // Remove previous InputProcessor
        Gdx.input.setInputProcessor(null);

        int width = Gdx.graphics.getWidth();
        int height = Gdx.graphics.getHeight();
        clientEngine = VoxelientEngine.builder(coreEngine)
            .textureAtlasPath("texture/block-trees.png")
            .textureProvider(new BlockTextureProvider())
            .renderLayerProvider(new BlockRenderLayerProvider())
            .playerSpeed(5f)
            .cameraPitch(-20f)
            .cameraFar(256f)
            .fogRange(0.72f, 0.98f)
            .chunkMeshBuildPerFrame(1)
            .chunkMeshApplyPerFrame(8)
            .chunkMeshApplyBudgetMs(4)
            .showRenderStats(true)
            .build();
        clientEngine.initialize(width, height);

        Hotbar hotbar = new Hotbar(OpenCraftBlockRegistry.blocks(), BlockTypes.ORIGIN_STONE);
        inputHandler = new InputHandler(clientEngine, player, hotbar);
        hotbarRenderer = new HotbarRenderer(hotbar, "texture/block-trees.png");
        pigRenderer = new PigRenderer();
        createPauseMenu();
        Gdx.input.setInputProcessor(inputHandler);
        
        cameraController = new OpenCraftCameraController(
            clientEngine.getCamera(),
            player, 
            coreEngine.getPhysics(),
            clientEngine.getInput()
        );
        cameraController.setMoveSpeed(5f);

        clientEngine.setCameraController(cameraController);

        System.out.println("[GameScreen] Initialized with OpenCraft camera controller!");

        Vector3 playerPosition = player.getPosition();
        float x = playerPosition.x + 2f;
        float z = playerPosition.z;
        float y = coreEngine.getWorld().getChunkManager().getSurfaceHeight(x, z);

        if (Float.isFinite(y)) {
            MobPathfinder pathfinder = new MobPathfinder(coreEngine.getWorld(), coreEngine.getPhysics());
            pigList.add(new Pig(new Vector3(x, y, z), pathfinder));
        }
    }

    @Override
    public void render(float delta) {
        boolean pauseToggled = false;
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            setPaused(!paused);
            pauseToggled = true;
        }

        if (paused) {
            renderWorldAndHotbar();
            pauseStage.act(delta);
            pauseStage.draw();
            if (exitRequested) {
                exitToMenu();
            }
            return;
        }

        if (pauseToggled) {
            renderWorldAndHotbar();
            return;
        }

        long frameStart = PerformanceLogger.now();
        
        clientEngine.update(delta);

        var physics = coreEngine.getPhysics();
        Vector3 playerEyes = player.getEyePosition();
        for (Pig pig : pigList) {
            pig.increaseDelta(delta, physics);
            float beforeX = pig.getVelocity().x;
            float beforeZ = pig.getVelocity().z;
            physics.update(pig, delta);
            pig.updateLook(delta, playerEyes);

            // Contact with the ledge is expected until the pig rises above it.
            if (pig.isJumpingToLedge()) {
                continue;
            }

            if (beforeX != 0f && pig.getVelocity().x == 0f) {
                System.out.println("돼지 X 이동이 막힘: " + pig.getPosition());
                pig.waitAfterCollision();
            } else if (beforeZ != 0f && pig.getVelocity().z == 0f) {
                System.out.println("돼지 Z 이동이 막힘: " + pig.getPosition());
                pig.waitAfterCollision();
            }
        }

        long afterUpdate = PerformanceLogger.now();
        
        inputHandler.handleInput(delta);  // Pass delta for timing
        long afterInput = PerformanceLogger.now();
        
        renderWorldAndHotbar();
        long afterRender = PerformanceLogger.now();
        
        int frame = PerformanceLogger.tickFrame();
        if (PerformanceLogger.ENABLED) {
            long totalMs = afterRender - frameStart;
            long updateMs = afterUpdate - frameStart;
            long inputMs = afterInput - afterUpdate;
            long renderMs = afterRender - afterInput;
            int fps = Gdx.graphics.getFramesPerSecond();
            boolean slow = totalMs >= PerformanceLogger.SLOW_FRAME_MS;
            boolean interval = (frame % PerformanceLogger.LOG_INTERVAL) == 0;
            if (slow || interval) {
                Runtime rt = Runtime.getRuntime();
                long usedMB = (rt.totalMemory() - rt.freeMemory()) / (1024 * 1024);
                System.out.printf("[PERF][Frame] total=%dms update=%dms input=%dms render=%dms delta=%.3f fps=%d mem=%dMB%s%n",
                    totalMs, updateMs, inputMs, renderMs, delta, fps, usedMB, slow ? " [SLOW]" : "");
            }
        }
    }

    @Override
    public void resize(int width, int height) {
        if (clientEngine != null && clientEngine.isInitialized()) {
            clientEngine.resize(width, height);
        }
        if (pauseStage != null) {
            pauseStage.getViewport().update(width, height, true);
        }
    }

    @Override
    public void pause() {}

    @Override
    public void resume() {}

    @Override
    public void hide() {
        if (Gdx.input.getInputProcessor() == inputHandler || Gdx.input.getInputProcessor() == pauseStage) {
            Gdx.input.setInputProcessor(null);
        }
    }

    @Override
    public void dispose() {
        if (disposed) {
            return;
        }
        disposed = true;
        hide();
        if (hotbarRenderer != null) {
            hotbarRenderer.dispose();
        }
        if (pigRenderer != null) {
            pigRenderer.dispose();
        }
        if (pauseStage != null) {
            pauseStage.dispose();
        }
        if (pauseSkin != null) {
            pauseSkin.dispose();
        }
        if (clientEngine != null) {
            clientEngine.dispose();
        }
        if (coreEngine != null) {
            coreEngine.dispose();
        }
    }

    private void renderWorldAndHotbar() {
        clientEngine.render();
        pigRenderer.render(clientEngine.getCamera(), pigList);
        hotbarRenderer.render(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
    }

    private void createPauseMenu() {
        pauseStage = new Stage(new ScreenViewport());
        pauseSkin = new Skin(Gdx.files.classpath("texture/uiskin.json"));

        TextButton resumeButton = new TextButton("Resume Game", pauseSkin);
        TextButton exitButton = new TextButton("Save and Quit to Title", pauseSkin);

        Table panel = new Table(pauseSkin);
        panel.setBackground("default-window");
        panel.add(new Label("Game Paused", pauseSkin)).pad(20f);
        panel.row();
        panel.add(resumeButton).width(300f).height(60f).pad(10f);
        panel.row();
        panel.add(exitButton).width(300f).height(60f).pad(10f).padBottom(20f);

        Table overlay = new Table(pauseSkin);
        overlay.setFillParent(true);
        overlay.setBackground("dialogDim");
        overlay.add(panel);
        pauseStage.addActor(overlay);

        resumeButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                setPaused(false);
            }
        });
        exitButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                exitRequested = true;
            }
        });
    }

    private void setPaused(boolean paused) {
        this.paused = paused;
        if (paused) {
            clientEngine.getInput().getMouseHandler().unlockMouse();
        } else {
            clientEngine.getInput().getMouseHandler().lockMouse();
        }
        Gdx.input.setInputProcessor(paused ? pauseStage : inputHandler);
    }

    private void exitToMenu() {
        exitRequested = false;
        dispose();
        game.setScreen(new MenuScreen(game));
    }
}
