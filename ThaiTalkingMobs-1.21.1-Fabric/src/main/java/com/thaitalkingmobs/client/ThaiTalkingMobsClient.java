package com.thaitalkingmobs.client;

import com.thaitalkingmobs.ThaiTalkingMobs;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.registry.Registries;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class ThaiTalkingMobsClient implements ClientModInitializer {
    private static final Map<UUID, Long> NEXT_VOICE_TICK = new HashMap<>();
    private static final Map<String, String> ENTITY_GROUPS = new HashMap<>();

    static {
        ENTITY_GROUPS.put("villager", "villager");
        ENTITY_GROUPS.put("zombie", "zombie");
        ENTITY_GROUPS.put("zombie_villager", "zombie");
        ENTITY_GROUPS.put("husk", "zombie");
        ENTITY_GROUPS.put("drowned", "zombie");
        ENTITY_GROUPS.put("skeleton", "skeleton");
        ENTITY_GROUPS.put("stray", "skeleton");
        ENTITY_GROUPS.put("wither_skeleton", "skeleton");
        ENTITY_GROUPS.put("creeper", "creeper");
        ENTITY_GROUPS.put("witch", "witch");
        ENTITY_GROUPS.put("enderman", "enderman");
        ENTITY_GROUPS.put("spider", "spider");
        ENTITY_GROUPS.put("cave_spider", "spider");
        for (String id : new String[]{"pillager", "vindicator", "evoker", "ravager", "phantom", "blaze", "ghast",
                "slime", "magma_cube", "guardian", "elder_guardian", "silverfish", "endermite", "piglin",
                "piglin_brute", "hoglin", "zoglin", "warden", "breeze", "bogged"}) {
            ENTITY_GROUPS.put(id, "other");
        }
    }

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(ThaiTalkingMobsClient::tick);
        ThaiTalkingMobs.LOGGER.info("Thai Talking Mobs client voice scheduler ready.");
    }

    private static void tick(MinecraftClient client) {
        if (client.world == null || client.player == null || client.isPaused()) return;

        long now = client.world.getTime();
        List<LivingEntity> nearby = client.world.getEntitiesByClass(
                LivingEntity.class,
                client.player.getBoundingBox().expand(14.0),
                entity -> entity.isAlive() && entity != client.player
        );

        for (LivingEntity entity : nearby) {
            Identifier entityId = Registries.ENTITY_TYPE.getId(entity.getType());
            if (entityId == null) continue;
            String group = ENTITY_GROUPS.get(entityId.getPath());
            if (group == null) continue;

            Long scheduledTick = NEXT_VOICE_TICK.get(entity.getUuid());
            if (scheduledTick == null) {
                NEXT_VOICE_TICK.put(entity.getUuid(), now + 40 + ThreadLocalRandom.current().nextInt(120));
                continue;
            }
            if (now < scheduledTick) continue;

            // Keep chatter occasional: one roll per entity after its cooldown.
            if (ThreadLocalRandom.current().nextInt(260) == 0) {
                SoundEvent sound = ThaiTalkingMobs.VOICES.get(group);
                if (sound != null) {
                    float pitch = 0.92f + ThreadLocalRandom.current().nextFloat() * 0.18f;
                    float volume = group.equals("villager") ? 0.95f : 0.85f;
                    client.world.playSound(client.player, entity.getX(), entity.getY(), entity.getZ(),
                            sound, SoundCategory.NEUTRAL, volume, pitch);
                }
                NEXT_VOICE_TICK.put(entity.getUuid(), now + 180 + ThreadLocalRandom.current().nextInt(420));
            } else {
                NEXT_VOICE_TICK.put(entity.getUuid(), now + 20);
            }
        }

        // Avoid retaining UUIDs indefinitely in very long sessions.
        if (NEXT_VOICE_TICK.size() > 4096) NEXT_VOICE_TICK.clear();
    }
}
