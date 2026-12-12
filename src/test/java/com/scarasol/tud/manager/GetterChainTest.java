package com.scarasol.tud.manager;

import com.scarasol.tud.api.functional.AmmoGetter;
import com.scarasol.tud.api.functional.EntityGetter;
import com.scarasol.tud.api.functional.ModifierGetter;
import com.scarasol.tud.data.AmmoData;
import com.scarasol.tud.data.ModifierData;
import com.scarasol.tud.init.TudModData;
import com.scarasol.tud.util.data.DataManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Tuple;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class GetterChainTest {
    @BeforeEach
    void registerTypes() {
        TudModData.registerType();
    }

    @Test
    void ammoGettersUseLastRegisteredMatchAndFallThroughOnEmpty() {
        var fallback = new Tuple<>(new ResourceLocation("test", "fallback"), false);
        var preferred = new Tuple<>(new ResourceLocation("test", "preferred"), true);
        DataManager.registerModData(AmmoGetter.class, stack -> Optional.of(fallback));
        DataManager.registerModData(AmmoGetter.class, stack -> Optional.of(preferred));
        DataManager.registerModData(AmmoGetter.class, stack -> Optional.empty());

        assertSame(preferred, AmmoManager.getAmmo(null));
        DataManager.clear(AmmoGetter.class);
        assertNull(AmmoManager.getAmmo(null));
    }

    @Test
    void entityGettersTryEmptyResultsInRegistrationOrder() {
        List<String> calls = new ArrayList<>();
        DataManager.registerModData(EntityGetter.class, (level, id) -> {
            calls.add("first");
            return Optional.empty();
        });
        DataManager.registerModData(EntityGetter.class, (level, id) -> {
            calls.add("second");
            return Optional.empty();
        });

        assertNull(EntitySpawnManager.getEntity(null, new AmmoData()));
        assertEquals(List.of("first", "second"), calls);
    }

    @Test
    void modifierGettersAcceptZeroSkipMissesAndDefaultToOne() {
        ModifierData data = new ModifierData(new ResourceLocation("test", "modifier"), Map.of());
        DataManager.registerModData(ModifierGetter.class, (entity, modifiers) -> OptionalDouble.empty());
        DataManager.registerModData(ModifierGetter.class, (entity, modifiers) -> OptionalDouble.of(-1.0));
        assertEquals(1.0, data.getModifier(null));

        DataManager.registerModData(ModifierGetter.class, (entity, modifiers) -> OptionalDouble.of(0.0));
        DataManager.registerModData(ModifierGetter.class, (entity, modifiers) -> OptionalDouble.of(2.0));
        assertEquals(0.0, data.getModifier(null));
    }
}
