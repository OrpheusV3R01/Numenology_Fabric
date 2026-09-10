package numenology.research;

import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import numenology.item.ModItems;

import java.util.ArrayList;
import java.util.List;

public class ResearchUseHandler {

    public static void register() {

        UseItemCallback.EVENT.register((player, world, hand) -> {

            if (world.isClient) {
                return TypedActionResult.pass(player.getStackInHand(hand));
            }

            if (!(player instanceof ServerPlayerEntity serverPlayer)) {
                return TypedActionResult.pass(player.getStackInHand(hand));
            }

            if (hand != Hand.MAIN_HAND) {
                return TypedActionResult.pass(player.getStackInHand(hand));
            }

            if (player.isSneaking() && player.getMainHandStack().isOf(ModItems.NUMEN_CODEX)) {

                PlayerKnowledge data = KnowledgeManager.get(serverPlayer);

                // Если нет подозрений, просто ничего не делаем (чтобы не спамить звук)
                if (data.getAllSuspected().isEmpty()) {
                    return TypedActionResult.pass(player.getStackInHand(hand));
                }

                boolean knowledgeGained = false;

                // Создаем копию списка ключей, чтобы избежать ConcurrentModificationException при удалении
                List<String> suspectedKeys = new ArrayList<>(data.getAllSuspected().keySet());

                for (String id : suspectedKeys) {
                    // Проверяем, можно ли завершить это знание (выполнены ли требования)
                    if (data.canComplete(id)) {
                        KnowledgeManager.complete(serverPlayer, id);
                        knowledgeGained = true;
                    }
                }

                // Если хоть одно знание было успешно закреплено
                if (knowledgeGained) {
                    // Проигрываем приятный звук "записи/получения опыта"
                    world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 0.5f, 1.5f);
                    return TypedActionResult.success(player.getStackInHand(hand));
                }
            }

            return TypedActionResult.pass(player.getStackInHand(hand));
        });
    }
}