package numenology.research;

import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Реестр дополнительных страниц исследований.
 *
 * <p>Инициализируется статически (как {@link KnowledgeRegistry}), поэтому к моменту
 * выполнения лут-колбэка уже заполнен.</p>
 */
public class ResearchPageRegistry {

    private static final Map<String, ResearchPageEntry> ENTRIES = new LinkedHashMap<>();

    static {

        // 🌿 «Чудотворная кулинария: Ягодное варенье»
        register(new ResearchPageEntry(
                "numenology:miraculous_cooking/berries_jam",
                "numenology:miraculous_cooking",
                new Identifier("numenology", "research_pages/miraculous_cooking/berries_jam.json"),
                100,
                (knowledge, carried) -> carried.contains(Items.SWEET_BERRIES),
                List.of(
                        new Identifier("minecraft", "chests/stronghold_library"),
                        new Identifier("minecraft", "chests/stronghold_corridor"),
                        new Identifier("minecraft", "chests/stronghold_crossing"),
                        new Identifier("minecraft", "chests/ancient_city"),
                        new Identifier("minecraft", "chests/simple_dungeon"),
                        new Identifier("minecraft", "chests/desert_pyramid")
                ),
                6
        ));
    }

    public static void register(ResearchPageEntry entry) {
        ENTRIES.put(entry.id, entry);
    }

    public static ResearchPageEntry get(String id) {
        if (id == null) return null;
        return ENTRIES.get(id);
    }

    public static Collection<ResearchPageEntry> getAll() {
        return ENTRIES.values();
    }

    public static List<ResearchPageEntry> getForResearch(String researchId) {
        List<ResearchPageEntry> result = new ArrayList<>();
        if (researchId == null) return result;

        for (ResearchPageEntry entry : ENTRIES.values()) {
            if (entry.researchId.equals(researchId)) {
                result.add(entry);
            }
        }

        result.sort(Comparator.comparingInt(entry -> entry.order));
        return result;
    }

    public static List<ResearchPageEntry> getForLootTable(Identifier tableId) {
        List<ResearchPageEntry> result = new ArrayList<>();
        if (tableId == null) return result;

        for (ResearchPageEntry entry : ENTRIES.values()) {
            if (entry.isLootableFrom(tableId)) {
                result.add(entry);
            }
        }

        return result;
    }

    /**
     * Ключ перевода заголовка страницы.
     * Например: numenology:miraculous_cooking/berries_jam ->
     * research.numenology.miraculous_cooking.berries_jam.title
     */
    public static String getTitleKey(String pageId) {
        return "research." + pageId.replace(':', '.').replace('/', '.') + ".title";
    }

    /**
     * Общий проход по триггерам страниц.
     * Новые страницы не требуют правок в ResearchEvents — достаточно зарегистрировать их здесь.
     */
    public static void evaluateTriggers(ServerPlayerEntity player, long time, Set<Item> carriedItems) {
        PlayerKnowledge data = KnowledgeManager.get(player);

        for (ResearchPageEntry entry : ENTRIES.values()) {
            if (!data.hasCompleted(entry.researchId)) continue;
            if (entry.trigger == null) continue;

            if (entry.trigger.test(data, carriedItems)) {
                KnowledgeManager.triggerPage(player, entry.id, time, 72000L);
            }
        }
    }
}
