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

    // Отдельный лимит для подозрений доп. страниц: иначе три старых
    // подозрения исследований навсегда блокируют появление новых страниц.
    public static final int MAX_PAGE_SUSPICIONS = 3;

    // Растёт при каждой синхронизации знаний с клиентом.
    // Клиентский Кодекс сравнивает ревизию, чтобы перечитать страницы исследования.
    private static long clientRevision = 0;

    public static long getClientRevision() {
        return clientRevision;
    }

    public static void markClientSynced() {
        clientRevision++;
    }

    public enum NoteInsertResult {
        INSERTED,
        ALREADY_KNOWN,
        MISSING_PARENT,
        INVALID
    }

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

    /**
     * Помечает дополнительную страницу исследования подозреваемой.
     * Вызывается из {@link ResearchPageRegistry#evaluateTriggers}.
     */
    public static void triggerPage(ServerPlayerEntity player, String pageId, long currentTime, long duration) {
        ResearchPageEntry entry = ResearchPageRegistry.get(pageId);
        if (entry == null) return;

        PlayerKnowledge data = get(player);

        if (data.hasCompletedPage(pageId)) return;
        if (data.hasSuspectedPage(pageId)) return;
        if (data.isOnCooldown(pageId, currentTime)) return;
        if (!data.hasCompleted(entry.researchId)) return;
        if (data.getAllSuspectedPages().size() >= MAX_PAGE_SUSPICIONS) return;

        data.addSuspectedPage(pageId, currentTime + duration);

        if (player.networkHandler != null) {
            syncToClient(player);
        }

        player.sendMessage(
                net.minecraft.text.Text.translatable("message.numenology.research.page_suspected"),
                true
        );
    }

    /**
     * Вставляет знание из записки в Кодекс.
     *
     * <p>Базовая записка добавляет исследование в обход требований.
     * Записка-страница требует, чтобы родительское исследование уже было изучено.</p>
     */
    public static NoteInsertResult insertFromNote(ServerPlayerEntity player, String researchId, String pageId) {
        PlayerKnowledge data = get(player);

        // Базовая записка
        if (pageId == null || pageId.isEmpty()) {
            if (KnowledgeRegistry.get(researchId) == null) {
                return NoteInsertResult.INVALID;
            }

            if (data.hasCompleted(researchId)) {
                return NoteInsertResult.ALREADY_KNOWN;
            }

            data.removeSuspected(researchId);
            data.addCompleted(researchId);
            syncToClient(player);

            player.sendMessage(
                    net.minecraft.text.Text.translatable("message.numenology.research.note_learned"),
                    true
            );
            handleReward(player, researchId);
            return NoteInsertResult.INSERTED;
        }

        // Записка-страница
        ResearchPageEntry entry = ResearchPageRegistry.get(pageId);

        if (entry == null || !entry.researchId.equals(researchId)) {
            return NoteInsertResult.INVALID;
        }

        if (!data.hasCompleted(entry.researchId)) {
            return NoteInsertResult.MISSING_PARENT;
        }

        if (data.hasCompletedPage(pageId)) {
            return NoteInsertResult.ALREADY_KNOWN;
        }

        data.removeSuspectedPage(pageId);
        data.addCompletedPage(pageId);
        syncToClient(player);

        player.sendMessage(
                net.minecraft.text.Text.translatable("message.numenology.research.note_page_learned"),
                true
        );
        return NoteInsertResult.INSERTED;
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
        boolean changed = false;

        for (var entry : data.getAllSuspected().entrySet().toArray(new Map.Entry[0])) {
            String id = (String) entry.getKey();
            long expireTime = (long) entry.getValue();

            if (currentTime >= expireTime) {
                data.removeSuspected(id);
                data.setCooldown(id, currentTime + 24000);

                // Заменили хардкод на ключ
                player.sendMessage(net.minecraft.text.Text.translatable("message.numenology.research.forgotten"), true);
                changed = true;
            }
        }

        // Просроченные подозрения доп. страниц
        for (var entry : data.getAllSuspectedPages().entrySet().toArray(new Map.Entry[0])) {
            String id = (String) entry.getKey();
            long expireTime = (long) entry.getValue();

            if (currentTime >= expireTime) {
                data.removeSuspectedPage(id);
                data.setCooldown(id, currentTime + 24000);

                player.sendMessage(net.minecraft.text.Text.translatable("message.numenology.research.forgotten"), true);
                changed = true;
            }
        }

        // Одна синхронизация на тик вместо синхронизации на каждое снятие
        if (changed) {
            syncToClient(player);
        }
    }
}