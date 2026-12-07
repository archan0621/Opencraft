package kr.co.opencraft.entity;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import kr.co.opencraft.world.BlockTypes;
import kr.co.voxelite.physics.PhysicsSystem;
import kr.co.voxelite.world.Chunk;
import kr.co.voxelite.world.ChunkCoord;
import kr.co.voxelite.world.World;

/** Finds short walking routes through the loaded world for a mob. */
public final class MobPathfinder {
    private static final int RADIUS = 6;
    private static final int HEIGHT_RANGE = 3;
    private static final int MAX_VISITED = 400;
    private static final int[] HEIGHT_CHANGES = {0, 1, -1};
    private static final float DIAGONAL_COST = (float) Math.sqrt(2);
    private final World world;
    private final PhysicsSystem physics;

    public MobPathfinder(World world, PhysicsSystem physics) {
        this.world = world;
        this.physics = physics;
    }

    public List<Vector3> findPath(PathfinderMob mob, Vector3 destination) {
        return search(mob, Cell.at(destination), null);
    }

    List<Vector3> findWanderPath(PathfinderMob mob, Vector3 lastDestination) {
        return search(mob, null, lastDestination == null ? null : Cell.at(lastDestination));
    }

    private List<Vector3> search(PathfinderMob mob, Cell goal, Cell lastGoal) {
        Vector3 feet = mob.getPosition();
        Cell start = Cell.at(feet);
        Vector3 startFeet = start.feet();
        if (!mob.isOnGround() || !isDryAndLoaded(start)
            || !physics.canTraverse(mob, feet, startFeet)) {
            return List.of();
        }

        Map<Cell, Visit> best = new HashMap<>();
        PriorityQueue<Visit> open = new PriorityQueue<>(Comparator.comparingDouble(Visit::cost));
        List<Visit> reached = new ArrayList<>();
        Visit first = new Visit(start, null, 0f, 0);
        best.put(start, first);
        open.add(first);

        int visited = 0;
        while (!open.isEmpty() && visited < MAX_VISITED) {
            Visit current = open.remove();
            if (best.get(current.cell()) != current) {
                continue;
            }
            visited++;
            if (current.cell().equals(goal)) {
                return waypoints(current, feet);
            }
            if (current.previous() != null) {
                reached.add(current);
            }

            Cell from = current.cell();
            Vector3 fromFeet = from.feet();
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx == 0 && dz == 0) {
                        continue;
                    }
                    if (dx != 0 && dz != 0) {
                        Cell alongX = from.offset(dx, 0, 0);
                        Cell alongZ = from.offset(0, 0, dz);
                        if (canStep(mob, fromFeet, alongX) && canStep(mob, fromFeet, alongZ)) {
                            addStep(mob, start, current, fromFeet, from.offset(dx, 0, dz), DIAGONAL_COST, best, open);
                        }
                    } else {
                        for (int dy : HEIGHT_CHANGES) {
                            float cost = dy > 0 ? 3f : dy < 0 ? 2f : 1f;
                            addStep(mob, start, current, fromFeet, from.offset(dx, dy, dz), cost, best, open);
                        }
                    }
                }
            }
        }

        if (goal != null || reached.isEmpty()) {
            return List.of();
        }
        Visit destination = chooseDestination(mob, start, lastGoal, reached);
        return waypoints(destination, feet);
    }

    private void addStep(PathfinderMob mob, Cell start, Visit from, Vector3 fromFeet, Cell to, float stepCost,
                         Map<Cell, Visit> best, PriorityQueue<Visit> open) {
        if (Math.abs(to.x() - start.x()) > RADIUS || Math.abs(to.z() - start.z()) > RADIUS
            || Math.abs(to.floor() - start.floor()) > HEIGHT_RANGE) {
            return;
        }
        float cost = from.cost() + stepCost;
        Visit existing = best.get(to);
        if ((existing != null && existing.cost() <= cost) || !canStep(mob, fromFeet, to)) {
            return;
        }
        int heightChanges = from.heightChanges() + Math.abs(to.floor() - from.cell().floor());
        Visit candidate = new Visit(to, from, cost, heightChanges);
        best.put(to, candidate);
        open.add(candidate);
    }

    private boolean canStep(PathfinderMob mob, Vector3 from, Cell to) {
        return isDryAndLoaded(to) && physics.canTraverse(mob, from, to.feet());
    }

    private boolean isDryAndLoaded(Cell cell) {
        Chunk chunk = world.getChunkManager().getChunk(new ChunkCoord(
            Math.floorDiv(cell.x(), Chunk.CHUNK_SIZE), Math.floorDiv(cell.z(), Chunk.CHUNK_SIZE)));
        return chunk != null && chunk.isGenerated()
            && world.getChunkManager().getBlockTypeAt(cell.x(), cell.floor() + 1, cell.z()) != BlockTypes.WATER;
    }

    private Visit chooseDestination(PathfinderMob mob, Cell start, Cell lastGoal, List<Visit> reached) {
        Visit chosen = reached.get(0);
        float totalWeight = 0f;
        for (Visit option : reached) {
            Cell cell = option.cell();
            int distance = Math.max(Math.abs(cell.x() - start.x()), Math.abs(cell.z() - start.z()));
            int floor = world.getChunkManager().getBlockTypeAt(cell.x(), cell.floor(), cell.z());
            float weight = (distance >= 3 ? 3f : 1f) * mob.getWalkTargetWeight(floor);
            if (cell.equals(lastGoal)) {
                weight = 1;
            }
            float effort = 1f + option.heightChanges();
            weight /= effort * effort;
            totalWeight += weight;
            if (MathUtils.random() * totalWeight < weight) {
                chosen = option;
            }
        }
        return chosen;
    }

    private static List<Vector3> waypoints(Visit destination, Vector3 feet) {
        List<Vector3> path = new ArrayList<>();
        Visit step = destination;
        while (step.previous() != null) {
            path.add(step.cell().feet());
            step = step.previous();
        }
        if (!feet.epsilonEquals(step.cell().feet(), 0.025f)) {
            path.add(step.cell().feet());
        }
        Collections.reverse(path);
        return path;
    }

    private record Visit(Cell cell, Visit previous, float cost, int heightChanges) {}

    private record Cell(int x, int floor, int z) {
        static Cell at(Vector3 feet) {
            return new Cell(Math.round(feet.x), Math.round(feet.y - 0.5f), Math.round(feet.z));
        }

        Cell offset(int dx, int dy, int dz) {
            return new Cell(x + dx, floor + dy, z + dz);
        }

        Vector3 feet() {
            return new Vector3(x, floor + 0.5f, z);
        }
    }
}
