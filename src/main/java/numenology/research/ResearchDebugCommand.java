package numenology.research;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

/**
 * Отладочные команды прогресса исследований.
 *
 * <pre>
 * /knowledge comp            — напечатать изученные исследования
 * /knowledge comp &lt;id&gt;       — выдать исследование
 * /knowledge susp            — напечатать подозрения
 * /knowledge susp &lt;id&gt;       — выдать подозрение (исследование или доп. страница)
 * /knowledge page &lt;id&gt;       — выдать изученную доп. страницу
 * /knowledge pages           — напечатать состояние доп. страниц
 * /knowledge all             — выдать все исследования
 * /knowledge reset           — сбросить прогресс
 * </pre>
 *
 * <p>Изменяющие подкоманды требуют прав оператора (уровень 2).</p>
 */
public class ResearchDebugCommand {

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(literal("knowledge")
                    // ===== comp =====
                    .then(literal("comp")
                            .executes(context -> printCompleted(context.getSource()))
                            .then(argument("id", StringArgumentType.word())
                                    .requires(source -> source.hasPermissionLevel(2))
                                    .executes(context -> grantResearch(
                                            context.getSource(),
                                            StringArgumentType.getString(context, "id")
                                    ))
                            )
                    )
                    // ===== susp =====
                    .then(literal("susp")
                            .executes(context -> printSuspected(context.getSource()))
                            .then(argument("id", StringArgumentType.word())
                                    .requires(source -> source.hasPermissionLevel(2))
                                    .executes(context -> grantSuspicion(
                                            context.getSource(),
                                            StringArgumentType.getString(context, "id")
                                    ))
                            )
                    )
                    // ===== page =====
                    .then(literal("page")
                            .requires(source -> source.hasPermissionLevel(2))
                            .then(argument("id", StringArgumentType.word())
                                    .executes(context -> grantPage(
                                            context.getSource(),
                                            StringArgumentType.getString(context, "id")
                                    ))
                            )
                    )
                    // ===== pages =====
                    .then(literal("pages")
                            .executes(context -> printPages(context.getSource()))
                    )
                    // ===== all =====
                    .then(literal("all")
                            .requires(source -> source.hasPermissionLevel(2))
                            .executes(context -> grantAll(context.getSource()))
                    )
                    // ===== reset =====
                    .then(literal("reset")
                            .requires(source -> source.hasPermissionLevel(2))
                            .executes(context -> reset(context.getSource()))
                    )
            );
        });
    }

    // =========================
    // ВЫВОД СОСТОЯНИЯ
    // =========================

    private static int printCompleted(ServerCommandSource source) {
        ServerPlayerEntity player = source.getPlayer();
        if (player == null) return 0;

        PlayerKnowledge data = KnowledgeManager.get(player);
        player.sendMessage(Text.translatable("command.numenology.research.completed")
                .append(data.getCompleted().toString()).formatted(Formatting.GREEN), false);
        return 1;
    }

    private static int printSuspected(ServerCommandSource source) {
        ServerPlayerEntity player = source.getPlayer();
        if (player == null) return 0;

        PlayerKnowledge data = KnowledgeManager.get(player);
        player.sendMessage(Text.translatable("command.numenology.research.suspected")
                .append(data.getAllSuspected().keySet().toString()).formatted(Formatting.YELLOW), false);
        return 1;
    }

    private static int printPages(ServerCommandSource source) {
        ServerPlayerEntity player = source.getPlayer();
        if (player == null) return 0;

        PlayerKnowledge data = KnowledgeManager.get(player);
        player.sendMessage(Text.translatable("command.numenology.research.pages_completed")
                .append(data.getCompletedPages().toString()).formatted(Formatting.GREEN), false);
        player.sendMessage(Text.translatable("command.numenology.research.pages_suspected")
                .append(data.getAllSuspectedPages().keySet().toString()).formatted(Formatting.GOLD), false);
        return 1;
    }

    // =========================
    // ВЫДАЧА ЗНАНИЙ
    // =========================

    private static int grantResearch(ServerCommandSource source, String rawId) {
        ServerPlayerEntity player = source.getPlayer();
        if (player == null) return 0;

        String id = normalize(rawId);
        if (KnowledgeRegistry.get(id) == null) {
            return unknown(source, id);
        }

        PlayerKnowledge data = KnowledgeManager.get(player);
        data.removeSuspected(id);
        data.addCompleted(id);
        KnowledgeManager.syncToClient(player);

        source.sendFeedback(
                () -> Text.translatable("command.numenology.research.granted",
                        Text.translatable(KnowledgeRegistry.getTitleKey(id))
                ).formatted(Formatting.GREEN),
                false
        );
        return 1;
    }

    private static int grantSuspicion(ServerCommandSource source, String rawId) {
        ServerPlayerEntity player = source.getPlayer();
        if (player == null) return 0;

        String id = normalize(rawId);
        PlayerKnowledge data = KnowledgeManager.get(player);
        long expireTime = player.getWorld().getTime() + 72000L;

        // Доп. страница
        ResearchPageEntry page = ResearchPageRegistry.get(id);
        if (page != null) {
            data.removeSuspectedPage(id);
            data.addSuspectedPage(id, expireTime);
            KnowledgeManager.syncToClient(player);

            source.sendFeedback(
                    () -> Text.translatable("command.numenology.research.granted_page",
                            Text.translatable(ResearchPageRegistry.getTitleKey(id))
                    ).formatted(Formatting.GOLD),
                    false
            );
            return 1;
        }

        // Исследование
        if (KnowledgeRegistry.get(id) == null) {
            return unknown(source, id);
        }

        data.removeSuspected(id);
        data.addSuspected(id, expireTime);
        KnowledgeManager.syncToClient(player);

        source.sendFeedback(
                () -> Text.translatable("command.numenology.research.granted",
                        Text.translatable(KnowledgeRegistry.getTitleKey(id))
                ).formatted(Formatting.YELLOW),
                false
        );
        return 1;
    }

    private static int grantPage(ServerCommandSource source, String rawId) {
        ServerPlayerEntity player = source.getPlayer();
        if (player == null) return 0;

        String id = normalize(rawId);
        ResearchPageEntry page = ResearchPageRegistry.get(id);
        if (page == null) {
            return unknown(source, id);
        }

        PlayerKnowledge data = KnowledgeManager.get(player);
        data.removeSuspectedPage(id);
        data.addCompletedPage(id);
        KnowledgeManager.syncToClient(player);

        source.sendFeedback(
                () -> Text.translatable("command.numenology.research.granted_page",
                        Text.translatable(ResearchPageRegistry.getTitleKey(id))
                ).formatted(Formatting.GREEN),
                false
        );
        return 1;
    }

    private static int grantAll(ServerCommandSource source) {
        ServerPlayerEntity player = source.getPlayer();
        if (player == null) return 0;

        PlayerKnowledge data = KnowledgeManager.get(player);
        int count = 0;

        for (String id : KnowledgeRegistry.getAll().keySet()) {
            if (!data.hasCompleted(id)) {
                count++;
            }
            data.addCompleted(id);
        }

        data.getAllSuspected().clear();
        KnowledgeManager.syncToClient(player);

        int granted = count;
        source.sendFeedback(
                () -> Text.translatable("command.numenology.research.granted_all", granted)
                        .formatted(Formatting.GREEN),
                false
        );
        return 1;
    }

    private static int reset(ServerCommandSource source) {
        ServerPlayerEntity player = source.getPlayer();
        if (player == null) return 0;

        PlayerKnowledge data = KnowledgeManager.get(player);
        data.getCompleted().clear();
        data.getCompleted().add("numenology:natural_science");
        data.getAllSuspected().clear();
        data.getCompletedPages().clear();
        data.getAllSuspectedPages().clear();
        data.clearCooldowns();
        KnowledgeManager.syncToClient(player);

        source.sendFeedback(
                () -> Text.translatable("command.numenology.research.reset").formatted(Formatting.GRAY),
                false
        );
        return 1;
    }

    // =========================
    // ВСПОМОГАТЕЛЬНОЕ
    // =========================

    /** Позволяет писать короткий id: {@code comp miraculous_cooking} вместо {@code numenology:miraculous_cooking}. */
    private static String normalize(String id) {
        return id.contains(":") ? id : "numenology:" + id;
    }

    private static int unknown(ServerCommandSource source, String id) {
        source.sendError(Text.translatable("command.numenology.research.unknown", id));
        return 0;
    }
}
