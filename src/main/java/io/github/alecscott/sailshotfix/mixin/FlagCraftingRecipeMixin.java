package io.github.alecscott.sailshotfix.mixin;

import net.sailsandblimps.mod.recipe.FlagCraftingRecipe;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Same bug and fix as SailBulkDyeRecipeMixin. The recipe's network codec is {@code StreamCodec.unit(new FlagCraftingRecipe())}, which only encodes a value equal to
 * that one instance, while every data load decodes a new instance. Without equals() the second world load of a session
 * (or any /reload on a server) fails the recipe sync and disconnects the player. The recipe has no state, so all
 * instances are equal.
 */
@Mixin(FlagCraftingRecipe.class)
public abstract class FlagCraftingRecipeMixin {
    @Override
    public boolean equals(Object other) {
        return other != null && other.getClass() == this.getClass();
    }

    @Override
    public int hashCode() {
        return this.getClass().hashCode();
    }
}
