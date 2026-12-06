package kr.co.opencraft;

import kr.co.opencraft.entity.OpenCraftPlayer;
import kr.co.opencraft.world.OpenCraftBlockPropertiesProvider;
import kr.co.voxeliver.network.GameServer;
import kr.co.voxeliver.server.ServerConfig;

public class OpenCraftServer {
    public static void main(String[] args) {
        new GameServer(configuration().build()).start();
    }

    static ServerConfig.Builder configuration() {
        return ServerConfig.builder()
            .playerFactory(OpenCraftPlayer::new)
            .blockPropertiesProvider(new OpenCraftBlockPropertiesProvider());
    }
}
