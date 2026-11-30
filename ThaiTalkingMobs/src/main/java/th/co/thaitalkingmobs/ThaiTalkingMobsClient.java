package th.co.thaitalkingmobs;

import com.google.gson.JsonObject;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.VillagerEntity;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.io.ByteArrayInputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

public class ThaiTalkingMobsClient implements ClientModInitializer {
    private static final String TTS_URL = "http://127.0.0.1:8765/tts";
    private static final long MOB_COOLDOWN_MS = 18_000L;
    private static final long GLOBAL_COOLDOWN_MS = 2_500L;
    private static final Map<UUID, Long> LAST_SPOKEN = new ConcurrentHashMap<>();
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3))
            .build();

    private static int tickCounter = 0;
    private static long lastAnySpeech = 0L;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(ThaiTalkingMobsClient::onClientTick);
    }

    private static void onClientTick(MinecraftClient client) {
        if (client.player == null || client.world == null || client.isPaused()) return;
        if (++tickCounter % 40 != 0) return;

        long now = System.currentTimeMillis();
        if (now - lastAnySpeech < GLOBAL_COOLDOWN_MS) return;

        var nearby = client.world.getEntitiesByClass(
                Entity.class,
                client.player.getBoundingBox().expand(10.0),
                entity -> entity != client.player
                        && (entity instanceof VillagerEntity || entity instanceof HostileEntity)
        );

        if (nearby.isEmpty()) return;

        // Pick one nearby eligible mob so the game does not become noisy.
        Entity mob = nearby.get(ThreadLocalRandom.current().nextInt(nearby.size()));
        long last = LAST_SPOKEN.getOrDefault(mob.getUuid(), 0L);
        if (now - last < MOB_COOLDOWN_MS) return;

        String line = makeLine(mob);
        if (line.isBlank()) return;

        LAST_SPOKEN.put(mob.getUuid(), now);
        lastAnySpeech = now;
        speak(line);
    }

    private static String makeLine(Entity entity) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        if (entity instanceof VillagerEntity) {
            String[] lines = {
                    "สวัสดีจ้า มีอะไรให้ช่วยไหม",
                    "วันนี้ตลาดคึกคักจังเลย",
                    "เอ่อ... ขอพักแป๊บนึงนะ",
                    "อย่าลืมแวะมาซื้อของกันนะ"
            };
            return lines[random.nextInt(lines.length)];
        }
        if (entity.getType().toString().contains("creeper")) {
            String[] lines = {
                    "แอบมาทักเฉย ๆ ไม่ได้จะทำอะไรนะ",
                    "ตกใจหมดเลย เดินเบา ๆ หน่อยสิ",
                    "วันนี้ขอเป็นมิตรหนึ่งวัน"
            };
            return lines[random.nextInt(lines.length)];
        }
        if (entity.getType().toString().contains("skeleton")) {
            String[] lines = {
                    "มีใครเห็นลูกธนูของฉันไหม",
                    "โครงกระดูกก็มีหัวใจนะ",
                    "ขอซ้อมเล็งก่อนนะ"
            };
            return lines[random.nextInt(lines.length)];
        }
        if (entity.getType().toString().contains("zombie")) {
            String[] lines = {
                    "สมอง... เอ๊ย ขนมอยู่ไหน",
                    "เดินช้า ๆ รอกันด้วย",
                    "คืนนี้อากาศดีจัง"
            };
            return lines[random.nextInt(lines.length)];
        }
        if (entity.getType().toString().contains("witch")) {
            return random.nextBoolean()
                    ? "ปรุงยาอยู่ อย่าเพิ่งกวนนะ"
                    : "สูตรนี้ใส่น้ำตาลแทนได้ไหมเนี่ย";
        }
        if (entity.getType().toString().contains("enderman")) {
            return random.nextBoolean()
                    ? "อย่าจ้องตาสิ เขินนะ"
                    : "บล็อกนี้ขอยืมไปก่อนนะ";
        }
        String[] general = {
                "เฮ้ ระวังทางด้วยนะ",
                "วันนี้มีอะไรสนุก ๆ บ้าง",
                "อย่ามายืนใกล้เกินไปสิ"
        };
        return general[random.nextInt(general.length)];
    }

    private static void speak(String text) {
        Thread.startVirtualThread(() -> {
            try {
                JsonObject body = new JsonObject();
                body.addProperty("text", text);
                body.addProperty("voice", ThreadLocalRandom.current().nextBoolean()
                        ? "th-TH-NiwatNeural" : "th-TH-PremwadeeNeural");

                HttpRequest request = HttpRequest.newBuilder(URI.create(TTS_URL))
                        .timeout(Duration.ofSeconds(45))
                        .header("Content-Type", "application/json; charset=utf-8")
                        .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                        .build();

                HttpResponse<byte[]> response = HTTP.send(request, HttpResponse.BodyHandlers.ofByteArray());
                if (response.statusCode() != 200 || response.body().length < 100) return;

                try (AudioInputStream audio = AudioSystem.getAudioInputStream(
                        new ByteArrayInputStream(response.body()))) {
                    Clip clip = AudioSystem.getClip();
                    clip.open(audio);
                    clip.addLineListener(event -> {
                        if (event.getType() == javax.sound.sampled.LineEvent.Type.STOP) {
                            clip.close();
                        }
                    });
                    clip.start();
                }
            } catch (Exception ignored) {
                // The game remains playable if the local TTS service is offline.
            }
        });
    }
}
