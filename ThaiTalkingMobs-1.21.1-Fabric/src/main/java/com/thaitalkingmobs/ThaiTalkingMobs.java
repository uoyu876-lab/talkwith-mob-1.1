package com.thaitalkingmobs;

import net.fabricmc.api.ModInitializer;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.LinkedHashMap;
import java.util.Map;

public class ThaiTalkingMobs implements ModInitializer {
    public static final String MOD_ID = "thaitalkingmobs";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final Map<String, SoundEvent> VOICES = new LinkedHashMap<>();

    @Override
    public void onInitialize() {
        // Each event contains several clips; Minecraft randomly selects one from sounds.json.
        for (String name : new String[]{"villager", "zombie", "skeleton", "creeper", "witch", "enderman", "spider", "other"}) {
            Identifier id = Identifier.of(MOD_ID, name);
            SoundEvent event = Registry.register(Registries.SOUND_EVENT, id, SoundEvent.of(id));
            VOICES.put(name, event);
        }
        LOGGER.info("Thai Talking Mobs loaded. Generate the Thai OGG voice pack to hear dialogue.");
    }
}
