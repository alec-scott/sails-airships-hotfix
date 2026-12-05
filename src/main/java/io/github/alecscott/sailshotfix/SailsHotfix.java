package io.github.alecscott.sailshotfix;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SailsHotfix implements ModInitializer {
    public static final String MOD_ID = "sails_airships_hotfix";
    private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    static final String[] PATCHED = {
            "net.sailsandblimps.mod.recipe.SailBulkDyeRecipe",
            "net.sailsandblimps.mod.recipe.FlagCraftingRecipe"
    };

    @Override
    public void onInitialize() {
        if (!FabricLoader.getInstance().isModLoaded("magicdrive")) {
            LOGGER.info("Sails and Airships is not installed; nothing to patch");
            return;
        }
        for (String name : PATCHED) {
            try {
                Class<?> c = Class.forName(name);
                boolean patched = c.getMethod("equals", Object.class).getDeclaringClass() == c;
                if (patched) LOGGER.info("Patched recipe sync for {}", c.getSimpleName());
                else LOGGER.warn("Recipe sync patch NOT applied to {}", c.getSimpleName());
            } catch (ReflectiveOperationException e) {
                LOGGER.warn("Sails and Airships class {} not found; this hotfix may be outdated", name);
            }
        }
    }
}
