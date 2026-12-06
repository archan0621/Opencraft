# OpenCraft

Voxelite 엔진을 사용하는 Minecraft 스타일 복셀 게임입니다.

## 개요

OpenCraft는 Voxelite 엔진 위에 구축된 게임 애플리케이션입니다. 엔진이 제공하는 기본 기능을 활용하여 게임 규칙과 정책을 구현합니다.

OpenCraft는 `voxelite`(코어), `voxelient`(클라이언트), `voxeliver`(서버)를 composite build로 참조합니다.

## 구조

- **MenuScreen**: 메인 메뉴 화면
- **LoadingScreen**: 월드 생성 및 로딩 화면
- **GameScreen**: 실제 게임 플레이 화면
- **TerrainGenerator**: 지형 생성 정책 (SimplexNoise 기반)
- **ChunkLoadPolicy**: 청크 로딩/언로딩 정책

## 빌드 및 실행

```bash
# 빌드
./gradlew build

# 실행
./gradlew run

# OpenCraft 전용 서버 실행 (기본 포트 25565)
./gradlew runServer
```

## 의존성

- Voxelite headless core (`../voxelite`)
- Voxelient client module (`../voxelient`)
- Voxeliver server module (`../voxeliver`)
- LibGDX 1.14.0
- Gson 2.10.1

## 월드 저장

싱글플레이 월드는 `saves/world1/`에, `runServer`로 실행한 서버 월드는 기존 위치인 `../voxeliver/saves/server-world/`에 저장됩니다.
