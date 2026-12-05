package io.github.alecscott.sailshotfix;

import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.sailsandblimps.mod.recipe.FlagCraftingRecipe;
import net.sailsandblimps.mod.recipe.SailBulkDyeRecipe;

/** Encodes the recipes the way Fabric's recipe sync does when a player joins. Run with ./gradlew runGameTest. */
public class HotfixGameTests {
    @GameTest
    public void patchApplied(GameTestHelper helper) throws Exception {
        for (Class<?> c : new Class<?>[]{SailBulkDyeRecipe.class, FlagCraftingRecipe.class})
            helper.assertTrue(c.getMethod("equals", Object.class).getDeclaringClass() == c, "equals() not patched into " + c.getSimpleName());
        helper.succeed();
    }

    /** A fresh instance is what every data load after the first one produces (second world, /reload). */
    @GameTest
    public void freshInstancesEncode(GameTestHelper helper) {
        encode(helper, SailBulkDyeRecipe.SERIALIZER, new SailBulkDyeRecipe());
        encode(helper, FlagCraftingRecipe.SERIALIZER, new FlagCraftingRecipe());
        helper.succeed();
    }

    @GameTest
    public void loadedRecipesEncode(GameTestHelper helper) {
        int found = 0;
        for (RecipeHolder<?> holder : helper.getLevel().getServer().getRecipeManager().getRecipes()) {
            Recipe<?> recipe = holder.value();
            if (recipe instanceof SailBulkDyeRecipe r) { encode(helper, SailBulkDyeRecipe.SERIALIZER, r); found++; }
            if (recipe instanceof FlagCraftingRecipe r) { encode(helper, FlagCraftingRecipe.SERIALIZER, r); found++; }
        }
        helper.assertTrue(found >= 2, "Expected both Sails and Airships special recipes to be loaded, found " + found);
        helper.succeed();
    }

    private static <T extends Recipe<?>> void encode(GameTestHelper helper, RecipeSerializer<T> serializer, T recipe) {
        RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess());
        try {
            serializer.streamCodec().encode(buf, recipe);
        } catch (RuntimeException e) {
            helper.fail("Encoding " + recipe.getClass().getSimpleName() + " failed: " + e.getMessage());
        } finally {
            buf.release();
        }
    }
}
