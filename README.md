# OpenCraft | Java voxel sandbox

OpenCraft is a Minecraft-style voxel sandbox game written in Java with LibGDX. It is the reference game for the Voxelite engine family and includes single-player terrain generation, block placement and breaking, local world saves, and multiplayer over a dedicated Netty server.

| Project | Responsibility |
| --- | --- |
| OpenCraft | Game rules, biomes and terrain, blocks, mobs, menus and controls |
| [Voxelite](https://github.com/archan0621/voxelite) | Headless chunk management, world storage, ray casting and voxel physics |
| [Voxelient](https://github.com/archan0621/voxelient) | LibGDX rendering, section meshes, first-person camera and input |
| [Voxeliver](https://github.com/archan0621/voxeliver) | Dedicated server, protocol, player sessions and chunk streaming |

[Terrain comparison](docs/textures/terrain-comparison.jpg) · [Engine guides](https://github.com/archan0621/voxelite/tree/main/docs) · [Multiplayer design](docs/MULTIPLAYER_MVP_PHASES.md)

## Build from source

Install Git and JDK 21. The Gradle Wrapper uses Gradle 8.10. Run the bootstrap in Bash, including Git Bash on Windows.

```bash
git clone https://github.com/archan0621/Opencraft.git
cd Opencraft
./scripts/bootstrap.sh
./gradlew build :voxelite:test :voxelient:test :voxeliver:test
```

The bootstrap creates `../voxelite`, `../voxelient` and `../voxeliver` and reuses existing sibling Git checkouts. Gradle builds the local sources through the composite declared in [settings.gradle](settings.gradle). For a specific change spanning repositories, check out the corresponding revisions in each sibling before building.

The composite build and headless tests were verified with OpenCraft `9c8fa03`, Voxelite `53781fa`, Voxelient `6079913` and Voxeliver `9b6d622`. Voxelite `53781fa` adds the player and physics APIs used by the game and both engine modules.

## Run the game or dedicated server

```bash
./gradlew run
./gradlew runServer
```

The desktop client needs an OpenGL-capable graphical session. Start each process in its own terminal for local multiplayer, then enter `127.0.0.1` in the multiplayer menu. The dedicated server listens on port `25565`.

Single-player worlds use `saves/world1/`. The dedicated server writes to `../voxeliver/saves/server-world/`. Use `gradlew.bat` for Gradle commands from Windows PowerShell or Command Prompt.

## 한국어

OpenCraft는 Voxelite 엔진 기반의 Java 복셀 샌드박스 게임입니다. 위 절차대로 JDK 21과 Git을 준비하고 `./scripts/bootstrap.sh`를 실행하면 엔진 코어·클라이언트·서버 저장소가 같은 상위 폴더에 준비됩니다. `./gradlew run`으로 게임을, `./gradlew runServer`로 전용 서버를 실행합니다.

## License

This repository does not declare a repository-wide license. Check with the maintainers before redistributing game code or bundled assets. The [terrain texture notes](docs/textures/README.md) describe asset provenance. Each engine module documents its own license.
