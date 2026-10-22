package numenology.network.packet;

import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import numenology.item.custom.ScriberToolsItem;
import numenology.network.ModPackets;
import numenology.research.KnowledgeManager;
import numenology.screen.ResearchTableScreenHandler;

public class C2SCompleteResearchPacket {

    public static void send(String id) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeString(id);

        ClientPlayNetworking.send(
                ModPackets.COMPLETE_RESEARCH,
                buf
        );
    }

    public static void receive(
            net.minecraft.server.MinecraftServer server,
            ServerPlayerEntity player,
            net.minecraft.server.network.ServerPlayNetworkHandler handler,
            PacketByteBuf buf,
            net.fabricmc.fabric.api.networking.v1.PacketSender responseSender
    ) {
        String id = buf.readString();

        server.execute(() -> {

            // =========================
            // 🔍 1. Проверка: открыт ли стол и игрок рядом с ним
            // =========================
            if (!(player.currentScreenHandler instanceof ResearchTableScreenHandler screenHandler)) {
                return;
            }

            if (!screenHandler.canUse(player)) {
                return;
            }

            Inventory inventory = screenHandler.getInventory();

            ItemStack codex = inventory.getStack(0);
            ItemStack paper = inventory.getStack(1);
            ItemStack tools = inventory.getStack(2);

            // =========================
            // 🔍 2. Проверка ресурсов
            // =========================
            if (codex.isEmpty() || paper.isEmpty() || tools.isEmpty()) {
                return;
            }

            if (!ScriberToolsItem.canUse(tools)) {
                player.sendMessage(
                        Text.translatable("message.numenology.research.tools_empty"),
                        true
                );
                return;
            }

            // =========================
            // 🔍 3. Завершение исследования
            // =========================
            if (!KnowledgeManager.complete(player, id)) {
                return;
            }

            // =========================
            // 🔄 4. Списание ресурсов (синхронизация клиенту уже ушла из complete)
            // =========================
            paper.decrement(1);
            inventory.setStack(1, paper.isEmpty() ? ItemStack.EMPTY : paper);

            ScriberToolsItem.use(tools);
            inventory.setStack(2, tools);
        });
    }
}