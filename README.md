# Treeless Survival (treeless_survival)

Fabric mod for Minecraft Java 1.21.11. New Overworld chunks generate with **no natural trees**
(oak, birch, spruce, jungle, acacia, dark oak, mangrove, cherry, pale oak, azalea trees, fallen trees...).
Trees are removed from biome feature lists at load time, so they are never generated (not deleted afterwards).
Terrain, caves, ores, structures, Nether and End are untouched.

## Install
1. Install Java 21, Fabric Loader and Minecraft 1.21.11.
2. Put **Fabric API** and `treeless_survival-1.0.0.jar` in your `mods` folder.
3. Create a **new world**.

## Important
- Chunks generated BEFORE you installed the mod keep their trees. Only new chunks are treeless.
  For a fully treeless world, create a new world with the mod installed.
- Dark forest / pale garden vegetation features are removed whole, so the giant mushrooms that
  share the dark forest feature disappear too. Other mushrooms, flowers, grass, bamboo are unchanged.
- Other mods' trees (non-`minecraft` ids) are only removed if they use vanilla `TreeFeatureConfig`.
- Run with `-Dlog4j.configurationFile` / debug logging to see each removed feature.

## Build
1. Open https://fabricmc.net/develop, choose 1.21.11, and copy the current
   `yarn_mappings`, `loader_version`, `loom_version`, `fabric_api_version` into `gradle.properties`.
2. `gradle wrapper` (once), then `./gradlew build`.
3. Jar: `build/libs/treeless_survival-1.0.0.jar`.

## Build without installing anything (GitHub Actions)
Push this folder to a GitHub repo -> Actions tab -> "build" -> download the `treeless_survival-jar` artifact.
