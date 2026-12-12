package com.scarasol.tud.network;

import com.scarasol.tud.api.serialization.JsonData;
import com.scarasol.tud.data.AmmoData;
import com.scarasol.tud.data.GunData;
import com.scarasol.tud.data.MagData;
import com.scarasol.tud.init.TudModData;
import com.scarasol.tud.util.data.DataManager;
import com.scarasol.tud.util.io.ModGson;
import com.tacz.guns.resource.network.GunPackSync;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class SyncAmmoDataPacketTest {
    @Test
    void snapshotReplaysLatestValuesInRegistrationOrder() throws Exception {
        TudModData.registerType();
        ResourceLocation gunId = new ResourceLocation("test", "a");
        ResourceLocation otherGunId = new ResourceLocation("test", "b");
        ResourceLocation ammoId = new ResourceLocation("test", "ammo");
        GunData initial = new GunData(gunId, List.of(new MagData(ammoId, 10, null, null)));
        GunData other = new GunData(otherGunId, List.of());
        GunData replacement = new GunData(gunId, List.of(new MagData(ammoId, 20, null, null)));
        initial.onLoaded();
        other.onLoaded();
        replacement.onLoaded();
        new AmmoData(ammoId, false).onLoaded();
        new AmmoData(ammoId, true).onLoaded();

        assertSame(replacement, DataManager.getSearchableModData(GunData.class, gunId.toString()));
        GunPackSync.Receiver receiver = new GunPackSync.Receiver();
        byte[] decoded = null;
        for (SyncAmmoDataPacket packet : SyncAmmoDataPacket.createSnapshot()) {
            decoded = receiver.accept(packet.part());
        }
        assertNotNull(decoded);
        JsonData[] snapshot = ModGson.INSTANCE.gson().fromJson(
                new String(decoded, StandardCharsets.UTF_8), JsonData[].class);

        DataManager.clear(GunData.class);
        DataManager.clear(AmmoData.class);
        Arrays.stream(snapshot).forEach(JsonData::onLoaded);

        assertEquals(3, snapshot.length);
        assertEquals(List.of(other, replacement), DataManager.getModDataRegisterData(GunData.class));
        assertEquals(replacement, DataManager.getSearchableModData(GunData.class, gunId.toString()));
        assertEquals(true, DataManager.getSearchableModData(AmmoData.class, ammoId.toString()).isItem());
    }
}
