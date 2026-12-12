package com.scarasol.tud.manager;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Map;
import java.util.OptionalDouble;

/**
 * @author Scarasol
 */
public class ModifierManager {
    public static OptionalDouble getModifierById(Entity entity, Map<String, Double> modifierMap) {
        ResourceLocation entityId = ForgeRegistries.ENTITY_TYPES.getKey(entity.getType());
        Double modifier = modifierMap.get(entityId.toString());
        return modifier == null ? OptionalDouble.empty() : OptionalDouble.of(modifier);
    }

    public static OptionalDouble getModifierByTag(Entity entity, Map<String, Double> modifierMap) {
        return modifierMap.entrySet().stream()
                .filter(e -> {
                    ResourceLocation rl = ResourceLocation.tryParse(e.getKey());
                    return rl != null && entity.getType().is(TagKey.create(Registries.ENTITY_TYPE, rl));
                })
                .mapToDouble(Map.Entry::getValue)
                .findFirst();
    }

    public static OptionalDouble getModifierByMobType(Entity entity, Map<String, Double> modifierMap) {
        if (entity instanceof Mob mob) {
            Double modifier = modifierMap.get(mob.getMobType().toString().toLowerCase());
            if (modifier != null) {
                return OptionalDouble.of(modifier);
            }
        }
        return OptionalDouble.empty();
    }
}
