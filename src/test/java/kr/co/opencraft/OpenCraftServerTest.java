package kr.co.opencraft;

import static org.junit.jupiter.api.Assertions.*;

import io.netty.channel.embedded.EmbeddedChannel;
import java.nio.file.Path;
import kr.co.opencraft.entity.OpenCraftPlayer;
import kr.co.opencraft.world.BlockTypes;
import kr.co.voxeliver.network.session.PlayerSession;
import kr.co.voxeliver.server.ServerRuntime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class OpenCraftServerTest {
    @Test
    void usesGamePlayersForSpawnAndEachLogin(@TempDir Path world) {
        var runtime = new ServerRuntime(OpenCraftServer.configuration()
            .worldPath(world.toString()).initialChunkRadius(1).chunkPreloadRadius(1).build());
        var firstChannel = new EmbeddedChannel();
        var secondChannel = new EmbeddedChannel();
        try {
            runtime.start();
            var spawnPlayer = assertInstanceOf(OpenCraftPlayer.class, runtime.getEngine().getPlayer());
            var session = new PlayerSession(firstChannel);
            var first = runtime.login(session, "first");
            var second = runtime.login(new PlayerSession(secondChannel), "second");

            assertInstanceOf(OpenCraftPlayer.class, first.getPlayer());
            assertInstanceOf(OpenCraftPlayer.class, second.getPlayer());
            assertNotSame(spawnPlayer, first.getPlayer());
            assertNotSame(first.getPlayer(), second.getPlayer());
            assertSame(first, runtime.login(session, "first"));
            assertEquals(runtime.getSpawnPosition(), second.getPlayer().getPosition());
            assertFalse(runtime.getEngine().getWorld().getBlockManager().isSolid(BlockTypes.WATER));
        } finally {
            runtime.stop();
            firstChannel.finishAndReleaseAll();
            secondChannel.finishAndReleaseAll();
        }
    }
}
