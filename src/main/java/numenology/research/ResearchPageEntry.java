package numenology.research;

import net.minecraft.item.Item;
import net.minecraft.util.Identifier;

import java.util.List;
import java.util.Set;

/**
 * Описание дополнительной страницы исследования.
 *
 * <p>Содержимое страницы (JSON) лежит в assets и читается только клиентом.
 * Метаданные живут здесь, чтобы сервер мог валидировать записки, не имея доступа к assets.</p>
 */
public final class ResearchPageEntry {

    /**
     * Условие получения «данных» для страницы.
     * Проверку изученности родительского исследования делает {@link ResearchPageRegistry}.
     */
    @FunctionalInterface
    public interface Trigger {
        boolean test(PlayerKnowledge knowledge, Set<Item> carriedItems);
    }

    public final String id;
    public final String researchId;
    public final Identifier content;
    public final int order;
    public final Trigger trigger;
    public final List<Identifier> lootTables;
    public final int lootWeight;

    public ResearchPageEntry(
            String id,
            String researchId,
            Identifier content,
            int order,
            Trigger trigger,
            List<Identifier> lootTables,
            int lootWeight
    ) {
        this.id = id;
        this.researchId = researchId;
        this.content = content;
        this.order = order;
        this.trigger = trigger;
        this.lootTables = lootTables;
        this.lootWeight = lootWeight;
    }

    public boolean isLootableFrom(Identifier tableId) {
        return lootTables.contains(tableId);
    }
}
