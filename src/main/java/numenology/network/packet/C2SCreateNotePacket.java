package numenology.network.packet;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;

import numenology.item.ModItems;
import numenology.item.custom.ResearchNoteItem;
import numenology.item.custom.ScriberToolsItem;
import numenology.network.ModPackets;
import numenology.research.KnowledgeManager;
import numenology.research.KnowledgeRegistry;
import numenology.research.PlayerKnowledge;
import numenology.research.ResearchPageEntry;
import numenology.research.ResearchPageRegistry;
import numenology.screen.ResearchTableScreenHandler;

/**
 * Запрос на создание записки исследователя.
 *
 * <p>Клиент присылает только id знания и режим; все проверки и списание ресурсов — на сервере.</p>
 */
public class C2SCreateNotePacket {

    private static final int MAX_ID_LENGTH = 128;

    public static void send(String researchId, String pageId, boolean copy) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeString(researchId == null ? "" : researchId);
        buf.writeString(pageId == null ? "" : pageId);
        buf.writeBoolean(copy);

        ClientPlayNetworking.send(ModPackets.CREATE_RESEARCH_NOTE, buf);
    }

    public static void receive(
            net.minecraft.server.MinecraftServer server,
            ServerPlayerEntity player,
            net.minecraft.server.network.ServerPlayNetworkHandler handler,
            PacketByteBuf buf,
            net.fabricmc.fabric.api.networking.v1.PacketSender responseSender
    ) {
        String researchId = buf.readString();
        String pageId = buf.readString();
        boolean copy = buf.readBoolean();

        server.execute(() -> handle(player, researchId, pageId, copy));
    }

    private static void handle(
            ServerPlayerEntity player,
            String researchId,
            String pageId,
            boolean copy
    ) {
        if (researchId == null || researchId.isEmpty() || researchId.length() > MAX_ID_LENGTH) return;
        if (pageId == null || pageId.length() > MAX_ID_LENGTH) return;

        PlayerKnowledge data = KnowledgeManager.get(player);

        ResearchPageEntry page = pageId.isEmpty() ? null : ResearchPageRegistry.get(pageId);

        // Защита от подмены: страница обязана принадлежать заявленному исследованию
        if (!pageId.isEmpty() && (page == null || !page.researchId.equals(researchId))) return;

        // Базовая записка должна ссылаться на реальное исследование
        if (page == null && KnowledgeRegistry.get(researchId) == null) return;

        if (copy) {
            handleCopy(player, data, researchId, pageId, page);
        } else {
            handleDraft(player, data, researchId, pageId, page);
        }
    }

    private static void handleCopy(
            ServerPlayerEntity player,
            PlayerKnowledge data,
            String researchId,
            String pageId,
            ResearchPageEntry page
    ) {
        // Копировать можно только за столом исследований
        if (!(player.currentScreenHandler instanceof ResearchTableScreenHandler table)) return;
        if (!table.canUse(player)) return;

        boolean known = page == null
                ? data.hasCompleted(researchId)
                : data.hasCompletedPage(pageId) && data.hasCompleted(researchId);

        if (!known) return;

        if (!consumeTableResources(player, table)) return;

        ItemStack note = ResearchNoteItem.create(researchId, pageId);
        note.getOrCreateNbt().putBoolean(ResearchNoteItem.COPY_KEY, true);
        player.getInventory().offerOrDrop(note);

        player.sendMessage(
                Text.translatable("message.numenology.research.note_copied"),
                true
        );
        playPaperSound(player, false);
    }

    private static void handleDraft(
            ServerPlayerEntity player,
            PlayerKnowledge data,
            String researchId,
            String pageId,
            ResearchPageEntry page
    ) {
        boolean suspected = page == null
                ? data.hasSuspected(researchId)
                : data.hasSuspectedPage(pageId);

        if (!suspected) return;

        // Доп. страница доступна только при изученном родителе
        if (page != null && !data.hasCompleted(page.researchId)) return;

        ResearchTableScreenHandler table =
                player.currentScreenHandler instanceof ResearchTableScreenHandler handler
                        && handler.canUse(player)
                        ? handler
                        : null;

        if (table != null) {
            if (!consumeTableResources(player, table)) return;
        } else {
            Hand hand = findScriberToolsHand(player);
            if (hand == null) return;

            ItemStack tools = player.getStackInHand(hand);
            if (!ScriberToolsItem.canUse(tools)) {
                player.sendMessage(
                        Text.translatable("message.numenology.research.tools_empty"),
                        true
                );
                return;
            }

            if (!consumePaperFromInventory(player)) {
                player.sendMessage(
                        Text.translatable("message.numenology.research.note_no_paper"),
                        true
                );
                return;
            }

            ScriberToolsItem.use(tools);
            player.setStackInHand(hand, tools);
        }

        // Подозрение снимается только после успешного списания ресурсов
        if (page == null) {
            data.removeSuspected(researchId);
        } else {
            data.removeSuspectedPage(pageId);
        }

        ItemStack note = ResearchNoteItem.create(researchId, pageId);
        note.getOrCreateNbt().putBoolean(ResearchNoteItem.DRAFT_KEY, true);
        player.getInventory().offerOrDrop(note);

        KnowledgeManager.syncToClient(player);
        player.sendMessage(
                Text.translatable("message.numenology.research.note_created"),
                true
        );
        playPaperSound(player, false);
    }

    private static boolean consumeTableResources(
            ServerPlayerEntity player,
            ResearchTableScreenHandler table
    ) {
        Inventory inventory = table.getInventory();

        ItemStack codex = inventory.getStack(0);
        ItemStack paper = inventory.getStack(1);
        ItemStack tools = inventory.getStack(2);

        if (codex.isEmpty() || paper.isEmpty() || tools.isEmpty()) return false;

        if (!ScriberToolsItem.canUse(tools)) {
            player.sendMessage(
                    Text.translatable("message.numenology.research.tools_empty"),
                    true
            );
            return false;
        }

        paper.decrement(1);
        inventory.setStack(1, paper.isEmpty() ? ItemStack.EMPTY : paper);

        ScriberToolsItem.use(tools);
        inventory.setStack(2, tools);

        return true;
    }

    private static boolean consumePaperFromInventory(ServerPlayerEntity player) {
        for (ItemStack stack : player.getInventory().main) {
            if (stack.isOf(Items.PAPER)) {
                stack.decrement(1);
                return true;
            }
        }

        ItemStack offHand = player.getOffHandStack();
        if (offHand.isOf(Items.PAPER)) {
            offHand.decrement(1);
            return true;
        }

        return false;
    }

    private static Hand findScriberToolsHand(ServerPlayerEntity player) {
        if (player.getMainHandStack().isOf(ModItems.SCRIBER_TOOLS)) {
            return Hand.MAIN_HAND;
        }

        if (player.getOffHandStack().isOf(ModItems.SCRIBER_TOOLS)) {
            return Hand.OFF_HAND;
        }

        return null;
    }

    private static void playPaperSound(PlayerEntity player, boolean copy) {
        player.getWorld().playSound(
                null,
                player.getBlockPos(),
                copy ? SoundEvents.ITEM_BOOK_PAGE_TURN : SoundEvents.ITEM_BOOK_PUT,
                SoundCategory.PLAYERS,
                1.0f,
                1.0f
        );
    }
}
