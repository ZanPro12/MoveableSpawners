# Moveable Spawners 26.2 port notes

Changes made for this test build:

- Updated `minecraft_version` to `26.2`.
- Updated `loader_version` to `0.19.3`.
- Updated `fabric_version` to `0.152.0+26.2`.
- Updated `mod_version` to `1.1.5`.
- Set `org.gradle.java.home` to `C:/Program Files/Java/jdk-25.0.3`.
- Updated `fabric.mod.json` Minecraft/Fabric Loader dependency bounds.
- Added `sulfur_cube_spawner.json` item model for the new 26.2 Sulfur Cube entity.

Build with:

```powershell
gradle clean build
```
