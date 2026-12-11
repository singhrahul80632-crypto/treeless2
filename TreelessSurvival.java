package com.treelesssurvival;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModificationContext;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectionContext;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.biome.v1.ModificationPhase;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.entry.RegistryEntryList;
import net.minecraft.util.Identifier;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.feature.PlacedFeature;
import net.minecraft.world.gen.feature.TreeFeatureConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

/**
 * Removes tree placed-features from every Overworld biome at biome-load time
 * (Fabric Biome API, REMOVALS phase). Nothing is deleted after generation:
 * the features are simply never run for new chunks. Terrain, caves, ores,
 * structures and all non-tree vegetation are left alone.
 */
public class TreelessSurvival implements ModInitializer {
    public static final String MOD_ID = "treeless_survival";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        BiomeModifications.create(Identifier.of(MOD_ID, "remove_trees"))
                .add(ModificationPhase.REMOVALS, BiomeSelectors.foundInOverworld(), TreelessSurvival::stripTrees);
        LOGGER.info("Treeless Survival loaded: natural Overworld trees will not generate in NEW chunks.");
    }

    private static void stripTrees(BiomeSelectionContext selection, BiomeModificationContext modification) {
        String biomeName = selection.getBiomeKey().getValue().toString();
        try {
            List<RegistryEntryList<PlacedFeature>> steps = selection.getBiome().getGenerationSettings().getFeatures();
            GenerationStep.Feature[] stepEnums = GenerationStep.Feature.values();
            int removed = 0;
            for (int i = 0; i < steps.size() && i < stepEnums.length; i++) {
                for (RegistryEntry<PlacedFeature> entry : steps.get(i)) {
                    Optional<RegistryKey<PlacedFeature>> key = entry.getKey();
                    if (key.isEmpty()) continue; // inline feature without a registry id: cannot be removed via API
                    try {
                        if (isTree(key.get(), entry.value())) {
                            modification.getGenerationSettings().removeFeature(stepEnums[i], key.get());
                            removed++;
                            LOGGER.debug("[{}] removed {}", biomeName, key.get().getValue());
                        }
                    } catch (Exception e) {
                        LOGGER.warn("[{}] could not inspect/remove feature {}: {}", biomeName, key.get().getValue(), e.toString());
                    }
                }
            }
            if (removed > 0) LOGGER.info("[{}] removed {} tree feature(s)", biomeName, removed);
        } catch (Exception e) {
            // Never crash world loading because of this mod; the biome keeps its vanilla features.
            LOGGER.error("Failed to strip trees from biome " + biomeName + "; leaving it unchanged", e);
        }
    }

    private static boolean isTree(RegistryKey<PlacedFeature> key, PlacedFeature placed) {
        // 1) Structural check: does this placed feature (including nested random selectors,
        //    root systems such as azalea trees, etc.) place a TreeFeatureConfig?
        boolean viaConfig = placed.getDecoratedFeatures().anyMatch(cf -> cf.config() instanceof TreeFeatureConfig);
        if (viaConfig) return true;
        // 2) Name fallback for tree-like features that do not use TreeFeatureConfig
        //    (e.g. fallen logs "fallen_*_tree"). Only vanilla "minecraft" ids are matched.
        Identifier id = key.getValue();
        if (!"minecraft".equals(id.getNamespace())) return false;
        String p = id.getPath();
        return p.contains("tree") || p.startsWith("fallen_");
    }
}
