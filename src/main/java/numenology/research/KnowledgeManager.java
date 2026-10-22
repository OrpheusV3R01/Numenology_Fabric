package numenology.research;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import numenology.network.packet.S2CKnowledgeSyncPacket;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class KnowledgeManager {

    private static final Map<UUID, PlayerKnowledge> CLIENT_CACHE = new HashMap<>();
    private static final Map<UUID, PlayerKnowledge> SERVER_CACHE = new HashMap<>();

    public static PlayerKnowledge get(ServerPlayerEntity player) {
        return SERVER_CACHE.computeIfAbsent(
                player.getUuid(),
                uuid -> new PlayerKnowledge()
        );
    }

    public static PlayerKnowledge getUnsafeClient(UUID uuid) {
        return CLIENT_CACHE.computeIfAbsent(uuid, u -> new PlayerKnowledge());
    }

    public static void trigger(ServerPlayerEntity player, String knowledgeId, long currentTime, long duration) {
        PlayerKnowledge data = get(player);

        if (data.hasCompleted(knowledgeId)) return;
        if (data.hasSuspected(knowledgeId)) return;
        if (data.isOnCooldown(knowledgeId, currentTime)) return;
        if (data.getAllSuspected().size() >= 3) return;

        data.addSuspected(knowledgeId, currentTime + duration);

        if (player.networkHandler != null) {
            syncToClient(player);
        }

        // Заменили хардкод на ключ
        player.sendMessage(net.minecraft.text.Text.translatable("message.numenology.research.suspected"), true);
    }

    public static boolean complete(ServerPlayerEntity player, String id) {
        var data = get(player);
        if (!data.hasSuspected(id)) return false;

        if (!data.canComplete(id)) {
            // Заменили хардкод на ключ
            player.sendMessage(net.minecraft.text.Text.translatable("message.numenology.research.missing_reqs"), true);
            return false;
        }

        data.removeSuspected(id);
        data.addCompleted(id);
        syncToClient(player);

        // Заменили хардкод на ключ
        player.sendMessage(net.minecraft.text.Text.translatable("message.numenology.research.completed"), true);
        handleReward(player, id);
        return true;
    }

    public static void syncToClient(ServerPlayerEntity player) {
        S2CKnowledgeSyncPacket.send(player);
    }

    // 🔥 ИСПРАВЛЕНО: Сохранение данных игрока в PersistentState мира[cite: 16, 21, 22]
    public static void save(ServerPlayerEntity player) {
        if (player.getServer() == null) return;

        PlayerKnowledge data = get(player);
        var state = KnowledgeState.get(player.getServer().getOverworld());
        state.setPlayerData(player.getUuid(), data.toNbt());
    }

    // Сохраняет данные игрока и убирает его из серверного кэша при выходе
    public static void unload(ServerPlayerEntity player) {
        save(player);
        SERVER_CACHE.remove(player.getUuid());
    }

    // Очищает клиентский кэш при отключении от сервера/смене мира
    public static void clearClientCache() {
        CLIENT_CACHE.clear();
    }

    // 🔥 ИСПРАВЛЕНО: Загрузка данных из PersistentState в SERVER_CACHE[cite: 16, 18, 21, 22]
    public static void load(ServerPlayerEntity player) {
        if (player.getServer() == null) return;

        var state = KnowledgeState.get(player.getServer().getOverworld());
        var nbt = state.getPlayerData(player.getUuid());

        // Загружаем существующие данные из NBT[cite: 16, 18, 21]
        PlayerKnowledge data = PlayerKnowledge.fromNbt(nbt);
        SERVER_CACHE.put(player.getUuid(), data);
    }

    private static void handleReward(ServerPlayerEntity player, String id) {
        // Динамически подхватываем ключ награды, если он есть, чтобы не делать огромный switch
        String rewardKey = "message.numenology.reward." + id.replace("numenology:", "");
        player.sendMessage(net.minecraft.text.Text.translatable(rewardKey), false);
    }

    public static void tick(ServerPlayerEntity player, long currentTime) {
        PlayerKnowledge data = get(player);
        for (var entry : data.getAllSuspected().entrySet().toArray(new Map.Entry[0])) {
            String id = (String) entry.getKey();
            long expireTime = (long) entry.getValue();

            if (currentTime >= expireTime) {
                data.removeSuspected(id);
                data.setCooldown(id, currentTime + 24000);

                // Заменили хардкод на ключ
                player.sendMessage(net.minecraft.text.Text.translatable("message.numenology.research.forgotten"), true);
                syncToClient(player);
            }
        }
    }
}