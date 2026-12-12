package com.scarasol.tud.api.functional;

import com.scarasol.tud.api.data.ModData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;

import java.util.Optional;

/**
 * @author Scarasol
 */
@FunctionalInterface
public interface EntityGetter extends ModData {
    /** Returns empty when this getter cannot create an entity for the given ID. */
    Optional<Entity> spawnEntity(ServerLevel serverLevel, ResourceLocation entityId);
}
