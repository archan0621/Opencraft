# OpenCraft development

- Use JDK 21 and Gradle 8.10 via `./gradlew`. Run `./scripts/bootstrap.sh` from the game checkout to populate missing sibling engine repositories. Preserve existing checkouts and edits.
- `settings.gradle` uses the local siblings `../voxelite`, `../voxelient` and `../voxeliver`. Confirm their revisions before investigating missing APIs.
- OpenCraft owns game rules, terrain policy, block definitions, mobs, UI and launchers. Voxelite owns headless simulation, Voxelient owns rendering/input and Voxeliver owns the dedicated server.
- Use `./gradlew build :voxelite:test :voxelient:test :voxeliver:test` for the headless composite check. Run `./gradlew run` in a graphical session and `./gradlew runServer` for multiplayer work.
- Preserve the save directory conventions documented in the README. Tests should use temporary saves.
