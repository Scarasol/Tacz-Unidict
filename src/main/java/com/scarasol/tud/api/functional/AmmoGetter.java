package com.scarasol.tud.api.functional;

import com.scarasol.tud.api.data.ModData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Tuple;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

/**
 * @author Scarasol
 */
@FunctionalInterface
public interface AmmoGetter extends ModData {
    /** Returns empty when this getter does not resolve the gun's ammo. */
    Optional<Tuple<ResourceLocation, Boolean>> getCurrentAmmo(ItemStack itemStack);
}
