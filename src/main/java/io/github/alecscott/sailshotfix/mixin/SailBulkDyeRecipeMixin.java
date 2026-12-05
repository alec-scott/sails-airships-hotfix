package io.github.alecscott.sailshotfix.mixin;

import net.sailsandblimps.mod.recipe.SailBulkDyeRecipe;
import org.spongepowered.asm.mixin.Mixin;

/**
 * The recipe's network codec is {@code StreamCodec.unit(new SailBulkDyeRecipe())}, which only encodes a value equal to
 * that one instance, while every data load decodes a new instance. Without equals() the second world load of a session
 * (or any /reload on a server) fails the recipe sync and disconnects the player. The recipe has no state, so all
 * instances are equal.
 */
@Mixin(SailBulkDyeRecipe.class)
public abstract class SailBulkDyeRecipeMixin {
    @Override
    public boolean equals(Object other) {
        return other != null && other.getClass() == this.getClass();
    }

    @Override
    public int hashCode() {
        return this.getClass().hashCode();
    }
}
