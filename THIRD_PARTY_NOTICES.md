# Third-party notices and asset terms

The root license covers OpenCraft's project-authored source code. The material below has its own provenance and terms.

## Game assets

| Files | Provenance and terms |
| --- | --- |
| `src/main/resources/texture/block.png`, `block-trees.png`, and `docs/textures/earthbound-*.png` | Project-generated terrain art. The [terrain notes](docs/textures/README.md) document the generation and reference images. The project has not declared a separate redistribution license for this art. |
| `docs/textures/terrain-comparison.jpg` | Project comparison of earlier and current game renders. No separate redistribution license is declared for the comparison image. Linked reference screenshots in the terrain notes retain their original terms. |
| `src/main/resources/texture/uiskin.png`, `uiskin.atlas`, `uiskin.json` | [LibGDX Scene2D Test Skin](https://github.com/libgdx/libgdx-skins/tree/master/skins/testskin), credited upstream to LibGDX. The PNG matches LibGDX 1.14.0's test asset, the atlas matches apart from its final newline, and the JSON is locally modified. [LibGDX's repository license](https://github.com/libgdx/libgdx/blob/1.14.0/LICENSE) is Apache-2.0. No separate license for the community skin package was found. |
| `src/main/resources/texture/default.fnt`, `default.png` | Droid Sans bitmap font from the LibGDX Test Skin. The PNG matches the skin package and the FNT differs by its final newline. The open Droid Sans typeface was designed by Ascender for Google and is distributed under [Apache-2.0](https://ctan.org/pkg/droid). |
| `src/main/resources/texture/Group 328.png`, `entity/pig-skin.png` | The current Git history identifies the commits that introduced these files but does not establish their origin or redistribution permission. |

OpenCraft grants no new rights to the assets above. Confirm the asset-specific terms before further redistribution.

## Source awaiting provenance review

- `src/main/java/kr/co/opencraft/world/noise/ImprovedNoise.java` and `OctaveNoise.java` are outside the new Apache-2.0 grant. Their comments describe adaptation of the Minecraft-style noise pipeline, and the code closely resembles the corresponding Minecraft noise classes. The exact upstream source and permission to relicense these implementations are unverified.
- Credit for the underlying improved noise algorithm goes to Ken Perlin. The [2002 Java reference](https://mrl.cs.nyu.edu/~perlin/noise/) carries his copyright notice. That reference does not establish permission to relicense the OpenCraft adaptations.

## Dependencies

OpenCraft's standard Gradle distribution carries runtime dependencies as separate JARs. Their terms apply to those JARs and the native components they carry. Keep their embedded license and notice files intact.

| Component | License and source |
| --- | --- |
| LibGDX 1.14.0, including the desktop backend and natives, and gdx-jnigen-loader 2.5.2 | Apache-2.0. [LibGDX](https://github.com/libgdx/libgdx/blob/1.14.0/LICENSE) and [gdx-jnigen](https://github.com/libgdx/gdx-jnigen). |
| Gson 2.10.1 | [Apache-2.0](https://github.com/google/gson/blob/gson-parent-2.10.1/LICENSE). |
| Netty 4.2.10.Final and JCTools 4.0.5 | Apache-2.0. The Netty JARs carry their upstream [NOTICE](https://github.com/netty/netty/blob/netty-4.2.10.Final/NOTICE.txt) and notices for bundled components, including native QUIC dependencies. [JCTools](https://github.com/JCTools/JCTools). |
| LWJGL 3.3.3 and its native components | BSD-3-Clause for LWJGL. The native components have their own terms, including GLFW (Zlib), jemalloc (BSD-2-Clause), OpenAL Soft (LGPL), Khronos headers, libffi, liburing and stb. See [third-party-licenses](third-party-licenses) and [LWJGL upstream](https://github.com/LWJGL/lwjgl3/tree/3.3.3). |
| JLayer 1.0.1-gdx and JOrbis 0.0.17 | LGPL. See the [LGPL 2.1 text](third-party-licenses/LGPL-2.1.txt), [JLayer 1.0.1-gdx sources](https://repo.maven.apache.org/maven2/com/badlogicgames/jlayer/jlayer/1.0.1-gdx/jlayer-1.0.1-gdx-sources.jar), and [JOrbis 0.0.17 sources](https://repo.maven.apache.org/maven2/org/jcraft/jorbis/0.0.17/jorbis-0.0.17-sources.jar). |
| JUnit 5.10.0 and its test dependencies | JUnit is EPL-2.0. OpenTest4J and API Guardian are Apache-2.0. Test dependencies are not part of the game distribution. |
| Gradle Wrapper 8.10 | Apache-2.0. The wrapper scripts and JAR come from the [Gradle project](https://github.com/gradle/gradle/blob/v8.10.0/LICENSE). |

Review the corresponding-source and replacement requirements for the LGPL components before releasing a binary. The provenance review above applies to the current source tree. Older archives and shaded application JARs need to be checked separately.
