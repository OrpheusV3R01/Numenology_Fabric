package numenology.research;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.item.Items;

import numenology.item.ModItems;
import numenology.block.ModBlocks;

import java.util.HashSet;
import java.util.Set;

public class ResearchEvents {

    public static void register() {

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            KnowledgeManager.load(handler.getPlayer());
            KnowledgeManager.syncToClient(handler.getPlayer());
        });

        // Сохраняем данные при выходе игрока и очищаем серверный кэш
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            KnowledgeManager.unload(handler.getPlayer());
        });

        

        ServerTickEvents.END_SERVER_TICK.register(server -> {

            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                // Проверяем инвентарь только 1 раз в секунду (когда время кратно 20)
                if (player.getWorld().getTime() % 20 != 0) continue;

                // 1. СНАЧАЛА объявляем переменную time
                long time = player.getWorld().getTime();

                // 2. ТЕПЕРЬ передаём её в метод
                // 🔥 ВАЖНО: Вызываем обработку таймеров и кулдаунов!
                KnowledgeManager.tick(player, time);

                // Автосохранение раз в 5 минут (6000 тиков)
                if (server.getTicks() % 6000 == 0) {
                    KnowledgeManager.save(player);
                }

                boolean hasCodex = false;
                boolean hasSlate = false;
                boolean hasIron = false;
                boolean hasHematite = false;
                boolean hasNumenBricks = false;
                boolean hasNumenSteel = false;
                boolean hasModLog = false;
                boolean hasPiston = false;
                boolean hasPlateMold = false;
                boolean hasTubeMold = false;
                boolean hasAnyJuice = false;
                boolean hasTurquoiseJuice = false;
                boolean hasTurquoiseBerries = false;
                boolean hasSuperconductorPlate = false;
                boolean hasAnyFraction = false;

                // Предметы в руках/инвентаре — для триггеров доп. страниц
                Set<Item> carried = new HashSet<>();

                // 🔍 проверка инвентаря
                for (ItemStack stack : player.getInventory().main) {

                    if (stack.isEmpty()) continue;

                    carried.add(stack.getItem());

                    // Нумен Кодекс
                    if (stack.isOf(ModItems.NUMEN_CODEX)) {
                        hasCodex = true;

                    }

                    // Колотый глубинный сланец (ваниль)
                    if (stack.isOf(Items.COBBLED_DEEPSLATE)) {
                        hasSlate = true;
                    }

                    // Железо
                    if (stack.isOf(Items.IRON_INGOT) || stack.isOf(Items.IRON_NUGGET)) {
                        hasIron = true;
                    }

                    // ГЕМАТИТ (БЛОК → ITEM)
                    if (stack.isOf(ModBlocks.HEMATITE_BLOCK.asItem())) {
                        hasHematite = true;
                    }

                    if (stack.isOf(ModBlocks.NUMEN_BRICKS.asItem())) {
                        hasNumenBricks = true;
                    }

                    if (stack.isOf(ModItems.NUMEN_STEEL_INGOT)) {
                        hasNumenSteel = true;
                    }

                    if (stack.isOf(ModBlocks.NUMEN_LOG.asItem()) ||
                            stack.isOf(ModBlocks.NUMEN_RESIN_LOG.asItem()) ||
                            stack.isOf(ModBlocks.UMBRA_LOG.asItem()) ||
                            stack.isOf(ModBlocks.UMBRA_RESIN_LOG.asItem()) ||
                            stack.isOf(ModBlocks.LUMEN_LOG.asItem()) ||
                            stack.isOf(ModBlocks.LUMEN_RESIN_LOG.asItem())) {
                        hasModLog = true;
                    }

                    // Поршень (ваниль)
                    if (stack.isOf(Items.PISTON)) {
                        hasPiston = true;
                    }

                    // Пресс-формы
                    if (stack.isOf(ModItems.PLATE_MOLD)) {
                        hasPlateMold = true;
                    }

                    if (stack.isOf(ModItems.TUBE_MOLD)) {
                        hasTubeMold = true;
                    }

                    // Ягоды бирюзы
                    if (stack.isOf(ModItems.TURQUOISE_BERRIES)) {
                        hasTurquoiseBerries = true;
                    }

                    // Бирюзовый сок
                    if (stack.isOf(ModItems.TURQUOISE_JUICE_JUG)) {
                        hasTurquoiseJuice = true;
                    }

                    // Любой сок или нектар
                    if (stack.isOf(ModItems.FRUIT_JUICE_JUG) ||
                            stack.isOf(ModItems.FIELD_NECTAR_JUG) ||
                            stack.isOf(ModItems.TURQUOISE_JUICE_JUG)) {
                        hasAnyJuice = true;
                    }

                    // Сверхпроводящая пластина
                    if (stack.isOf(ModItems.SUPERCONDUCTOR_PLATE)) {
                        hasSuperconductorPlate = true;
                    }

                    // Любая фракция дистиллята (колбы)
                    if (stack.isOf(ModItems.FRUIT_ETHER_FLASK) || stack.isOf(ModItems.FRUIT_ALCOHOL_FLASK) || stack.isOf(ModItems.FRUIT_OIL_FLASK) ||
                            stack.isOf(ModItems.FIELD_ETHER_FLASK) || stack.isOf(ModItems.FIELD_ALCOHOL_FLASK) || stack.isOf(ModItems.FIELD_OIL_FLASK) ||
                            stack.isOf(ModItems.TURQUOISE_ETHER_FLASK) || stack.isOf(ModItems.TURQUOISE_ALCOHOL_FLASK) || stack.isOf(ModItems.TURQUOISE_OIL_FLASK)) {
                        hasAnyFraction = true;
                    }

                }

                // Вторая рука тоже считается: ягоды могут лежать в левой руке
                ItemStack offHandStack = player.getOffHandStack();
                if (!offHandStack.isEmpty()) {
                    carried.add(offHandStack.getItem());
                }


                // =========================
                // 🔹 FIRST CONTACT
                //=========================
                if (hasCodex) {
                     KnowledgeManager.trigger(
                            player,
                            "numenology:first_contact_numen",
                            time,
                            72000
                    );
                }

                // =========================
                // 🔹 HEMATITE
                // =========================
                if (hasSlate && hasIron) {
                 KnowledgeManager.trigger(
                          player,
                         "numenology:hematite_processing",
                          time,
                          72000
                  );
                }

                // =========================
                // 🔹 CRUCIBLE BASICS
                // =========================
                if (hasHematite) {
                   KnowledgeManager.trigger(
                          player,
                          "numenology:crucible_basics",
                         time,
                          72000
                  );
                }

                // 3. ТРИГГЕР: ИНСТРУМЕНТЫ ИССЛЕДОВАНИЯ
                if (hasNumenSteel) {
                    KnowledgeManager.trigger(
                            player,
                            "numenology:research_tools",
                            time,
                            72000
                    );
                }

                // =========================
                // 🔹 HEATED FORGE
                // =========================
               if (hasNumenBricks &&
                        KnowledgeManager.get(player).hasCompleted("numenology:numen_transmutation_tier1")) {

                                  KnowledgeManager.trigger(
                          player,
                         "numenology:heated_forge",
                          time,
                          72000
                  );
                }

                // =========================
                // 🌿 MAGIC FLORA
                // =========================
                if (hasModLog) {
                    KnowledgeManager.trigger(
                            player,
                            "numenology:magic_flora",
                            time,
                            72000
                    );
                }

                // =========================
                // 🔹 МЕХАНИЧЕСКАЯ ПРЕССОВКА (Поршень)
                // =========================
                if (hasPiston && KnowledgeManager.get(player).hasCompleted("numenology:natural_science")) {
                    KnowledgeManager.trigger(player, "numenology:mechanical_pressing", time, 72000);
                }

                // =========================
                // 🛡️ ЗАЩИТНАЯ ЭКИПИРОВКА (любая из пресс-форм + изученная прессовка)
                // =========================
                if ((hasPlateMold || hasTubeMold)
                        && KnowledgeManager.get(player).hasCompleted("numenology:mechanical_pressing")) {
                    KnowledgeManager.trigger(player, "numenology:defensive_equipment", time, 72000);
                }

                // =========================
                // 🔹 ЧУДОТВОРНАЯ КУЛИНАРИЯ (Ягоды Бирюзы + Трансмутация I)
                // =========================
                if (hasTurquoiseBerries && KnowledgeManager.get(player).hasCompleted("numenology:numen_transmutation_tier1")) {
                    KnowledgeManager.trigger(player, "numenology:miraculous_cooking", time, 72000);
                }

                // =========================
                // 🔹 ОПЬЯНЯЮЩИЙ АРОМАТ (Любой сок)
                // =========================
                if (hasAnyJuice && KnowledgeManager.get(player).hasCompleted("numenology:mechanical_pressing")) {
                    KnowledgeManager.trigger(player, "numenology:intoxicating_aroma", time, 72000);
                }

                // =========================
                // 🔹 ФРАКЦИОННАЯ ПЕРЕГОНКА (Сверхпроводящая пластина)
                // =========================
                if (hasSuperconductorPlate && KnowledgeManager.get(player).hasCompleted("numenology:intoxicating_aroma")) {
                    KnowledgeManager.trigger(player, "numenology:fractional_distillation", time, 72000);
                }

                // =========================
                // 🔹 МАГНИТНЫЙ СИНТЕЗ (Любая фракция дистиллята)
                // =========================
                if (hasAnyFraction && KnowledgeManager.get(player).hasCompleted("numenology:fractional_distillation")) {
                    KnowledgeManager.trigger(player, "numenology:magnetic_synthesis", time, 72000);
                }

                // =========================
                // 🔹 УБОЙНЫЕ НАПИТКИ (Бирюзовый сок)
                // =========================
                if (hasTurquoiseJuice && KnowledgeManager.get(player).hasCompleted("numenology:fractional_distillation")) {
                    KnowledgeManager.trigger(player, "numenology:lethal_drinks", time, 72000);
                }

                // =========================
                // 📄 ТРИГГЕРЫ ДОП. СТРАНИЦ КОДЕКСА
                // Реестр сам проверяет, что базовое исследование изучено
                // =========================
                ResearchPageRegistry.evaluateTriggers(player, time, carried);

            }
        });
    }
}