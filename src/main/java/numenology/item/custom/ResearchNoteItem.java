package numenology.item.custom;

import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

import numenology.item.ModItems;
import numenology.research.KnowledgeManager;
import numenology.research.KnowledgeRegistry;
import numenology.research.ResearchPageRegistry;

import java.util.List;

/**
 * Записка исследователя.
 *
 * <p>Хранит в NBT id исследования и (опционально) id дополнительной страницы.
 * ПКМ в любой руке вставляет знание в Нумен Кодекс, если он лежит в инвентаре.</p>
 */
public class ResearchNoteItem extends Item {

    public static final String RESEARCH_KEY = "Research";
    public static final String PAGE_KEY = "Page";
    public static final String DRAFT_KEY = "Draft";
    public static final String COPY_KEY = "Copy";
    public static final String LOOT_KEY = "Loot";

    public ResearchNoteItem(Settings settings) {
        super(settings);
    }

    public static ItemStack create(String researchId, String pageId) {
        ItemStack stack = new ItemStack(ModItems.RESEARCH_NOTE);
        NbtCompound nbt = stack.getOrCreateNbt();

        nbt.putString(RESEARCH_KEY, researchId);
        if (pageId != null && !pageId.isEmpty()) {
            nbt.putString(PAGE_KEY, pageId);
        }

        return stack;
    }

    @Override
    public Text getName(ItemStack stack) {
        NbtCompound nbt = stack.getNbt();

        if (nbt == null || !nbt.contains(RESEARCH_KEY)) {
            return super.getName(stack);
        }

        String researchId = nbt.getString(RESEARCH_KEY);
        Text researchTitle = Text.translatable(KnowledgeRegistry.getTitleKey(researchId));

        String pageId = nbt.getString(PAGE_KEY);
        if (!pageId.isEmpty()) {
            return Text.translatable(
                    "item.numenology.research_note.named_page",
                    researchTitle,
                    Text.translatable(ResearchPageRegistry.getTitleKey(pageId))
            );
        }

        return Text.translatable("item.numenology.research_note.named", researchTitle);
    }

    @Override
    public void appendTooltip(ItemStack stack, World world, List<Text> tooltip, TooltipContext context) {
        NbtCompound nbt = stack.getNbt();
        if (nbt == null) return;

        if (nbt.getBoolean(DRAFT_KEY)) {
            tooltip.add(Text.translatable("tooltip.numenology.research_note.draft")
                    .formatted(Formatting.GRAY));
        } else if (nbt.getBoolean(COPY_KEY)) {
            tooltip.add(Text.translatable("tooltip.numenology.research_note.copy")
                    .formatted(Formatting.GRAY));
        }

        if (!nbt.getString(PAGE_KEY).isEmpty()) {
            tooltip.add(Text.translatable("tooltip.numenology.research_note.page")
                    .formatted(Formatting.GOLD));
        }

        if (nbt.getBoolean(LOOT_KEY)) {
            tooltip.add(Text.translatable("tooltip.numenology.research_note.loot")
                    .formatted(Formatting.DARK_PURPLE));
        }
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);

        // Вся логика — только на сервере, клиент не должен ничего расходовать
        if (world.isClient || !(user instanceof ServerPlayerEntity player)) {
            return TypedActionResult.success(stack);
        }

        NbtCompound nbt = stack.getNbt();
        if (nbt == null || !nbt.contains(RESEARCH_KEY)) {
            player.sendMessage(
                    Text.translatable("message.numenology.research.note_invalid"),
                    true
            );
            return TypedActionResult.success(stack);
        }

        if (!hasCodex(player)) {
            player.sendMessage(
                    Text.translatable("message.numenology.research.note_need_codex"),
                    true
            );
            return TypedActionResult.success(stack);
        }

        String researchId = nbt.getString(RESEARCH_KEY);
        String pageId = nbt.getString(PAGE_KEY);

        KnowledgeManager.NoteInsertResult result =
                KnowledgeManager.insertFromNote(player, researchId, pageId);

        switch (result) {
            case INVALID -> player.sendMessage(
                    Text.translatable("message.numenology.research.note_invalid"), true);

            case ALREADY_KNOWN -> player.sendMessage(
                    Text.translatable("message.numenology.research.note_already_known"), true);

            case MISSING_PARENT -> player.sendMessage(
                    Text.translatable("message.numenology.research.note_missing_base"), true);

            case INSERTED -> {
                stack.decrement(1);
                player.setStackInHand(hand, stack.isEmpty() ? ItemStack.EMPTY : stack);

                player.getWorld().playSound(
                        null,
                        player.getBlockPos(),
                        pageId.isEmpty()
                                ? SoundEvents.ENTITY_PLAYER_LEVELUP
                                : SoundEvents.ITEM_BOOK_PAGE_TURN,
                        SoundCategory.PLAYERS,
                        1.0f,
                        1.0f
                );
            }
        }

        return TypedActionResult.success(stack);
    }

    private static boolean hasCodex(ServerPlayerEntity player) {
        for (ItemStack stack : player.getInventory().main) {
            if (stack.isOf(ModItems.NUMEN_CODEX)) {
                return true;
            }
        }

        return player.getOffHandStack().isOf(ModItems.NUMEN_CODEX);
    }
}
