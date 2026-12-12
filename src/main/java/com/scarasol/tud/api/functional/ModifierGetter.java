package com.scarasol.tud.api.functional;

import com.scarasol.tud.api.data.ModData;
import net.minecraft.world.entity.Entity;

import java.util.Map;
import java.util.OptionalDouble;

/**
 * @author Scarasol
 */
@FunctionalInterface
public interface ModifierGetter extends ModData {
    /** Returns a non-negative multiplier, or empty when no rule matches. */
    OptionalDouble getModifier(Entity entity, Map<String, Double> modifierMap);
}
