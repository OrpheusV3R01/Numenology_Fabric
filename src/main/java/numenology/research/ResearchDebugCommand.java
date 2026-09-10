package numenology.research;

import com.mojang.brigadier.CommandDispatcher;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import static net.minecraft.server.command.CommandManager.literal;

public class ResearchDebugCommand {

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(literal("knowledge")
                    .then(literal("comp")
                            .executes(context -> {
                                ServerCommandSource source = context.getSource();
                                var player = source.getPlayer();
                                if (player != null) {
                                    PlayerKnowledge data = KnowledgeManager.get(player);
                                    player.sendMessage(Text.translatable("command.numenology.research.completed")
                                            .append(data.getCompleted().toString()).formatted(Formatting.GREEN), false);
                                }
                                return 1;
                            })
                    )
                    .then(literal("susp")
                            .executes(context -> {
                                ServerCommandSource source = context.getSource();
                                var player = source.getPlayer();
                                if (player != null) {
                                    PlayerKnowledge data = KnowledgeManager.get(player);
                                    player.sendMessage(Text.translatable("command.numenology.research.suspected")
                                            .append(data.getAllSuspected().keySet().toString()).formatted(Formatting.YELLOW), false);
// ...
                                }
                                return 1;
                            })
                    )
            );
        });
    }
}