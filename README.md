# Moveable Spawners

Pick up vanilla mob spawners with a Silk Touch diamond or netherite pickaxe and place them again. The spawner keeps its mob type. Requires Fabric API.

Fabric mod for **Minecraft Java 26.4** (this branch is built against **26.4-pre-3**), version **1.2.0+26.4-pre3**. The 26.2 version (1.1.5) is on the `main` branch.

> This feature is also part of [ZanPro's Enhanced Core](https://github.com/ZanPro12/ZanProsEnhancedCore). Don't install both.

## Building

Needs **JDK 25**. The Gradle wrapper is included.

```powershell
.\gradlew.bat clean build
```

The jar ends up in `build/libs/`. GitHub Actions builds every push and uploads the jar as an artifact (Actions tab → latest run → Artifacts).

If Gradle picks the wrong JDK on Windows, put this line in `%USERPROFILE%\.gradle\gradle.properties` (not in the project):

```
org.gradle.java.home=C:/Program Files/Java/jdk-25.0.3
```

## License

MIT
