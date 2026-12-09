package numenology.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;

import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;

import net.minecraft.server.network.ServerPlayerEntity;

import net.minecraft.text.Text;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;

import net.minecraft.server.world.ServerWorld;

import numenology.energy.NumenChunkData;
import numenology.energy.NumenEnergyManager;

import numenology.block.ModBlocks;
import numenology.block.NumenWorldState;
import numenology.world.GravitonAnomalySystem;
import numenology.world.MagneticAnomalySystem;

public class NumenCommand {

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {

        dispatcher.register(CommandManager.literal("numen")

                // 📊 ТВОЯ СТАРАЯ КОМАНДА (оставляем как есть)
                .executes(context -> {

                    ServerCommandSource source = context.getSource();

                    ServerWorld world = source.getWorld();

                    BlockPos pos = BlockPos.ofFloored(source.getPosition());

                    ChunkPos chunk = new ChunkPos(pos);

                    NumenChunkData data =
                            NumenEnergyManager.getChunk(world, chunk);

                    source.sendFeedback(() -> Text.literal(
                            "Numen Field\n" +
                                    "Energy: " + data.getEnergy() + "\n" +
                                    "Miasma: " + data.getMiasma() + "\n" +
                                    "Stability: " + data.getStability()
                    ), false);

                    return 1;
                })

                // 🔥 НОВАЯ ПОДКОМАНДА
                .then(CommandManager.literal("node")
                        .executes(context -> {

                            ServerPlayerEntity player = context.getSource().getPlayer();

                            ServerWorld world = player.getServerWorld();

                            // позиция перед игроком
                            Direction dir = player.getHorizontalFacing();
                            BlockPos pos = player.getBlockPos().offset(dir);

                            world.setBlockState(
                                    pos,
                                    ModBlocks.NUMEN_NODE.getDefaultState()
                            );

                            player.sendMessage(Text.literal("Numen Node spawned"), false);

                            return 1;
                        })
                )

                // 🧲🌀 Общая отладка аномалий чанка: /numen anomaly <magnetism|graviton>.
                // Базовая команда без аргумента — только подсказка по типам.
                .then(CommandManager.literal("anomaly")
                        .executes(context -> {
                            context.getSource().sendFeedback(
                                    () -> Text.literal("Usage: /numen anomaly <magnetism|graviton>"), false);
                            return 1;
                        })
                        // 🧲 Принудительно вырастить магнитное пятно в текущем чанке
                        .then(CommandManager.literal("magnetism")
                                .executes(context -> {

                                    ServerPlayerEntity player = context.getSource().getPlayer();
                                    ServerWorld world = player.getServerWorld();

                                    MagneticAnomalySystem.forceAnomaly(world, player.getChunkPos());

                                    NumenChunkData data = NumenEnergyManager.getChunk(world, player.getChunkPos());
                                    // Стабильность печатаем сразу: выше 70% пятно начнёт отступать само
                                    player.sendMessage(Text.literal(
                                            "Magnetic anomaly: " + data.hasMagneticAnomaly() +
                                                    " (" + data.getAnomalyCenterX() + ", " + data.getAnomalyCenterZ() + ")" +
                                                    " | stability: " + data.getStability()
                                    ), false);

                                    return 1;
                                })
                        )
                        // 🌀 Принудительно вырастить гравитоновое пятно в текущем чанке
                        .then(CommandManager.literal("graviton")
                                .executes(context -> {

                                    ServerPlayerEntity player = context.getSource().getPlayer();
                                    ServerWorld world = player.getServerWorld();

                                    GravitonAnomalySystem.forceAnomaly(world, player.getChunkPos());

                                    NumenChunkData data = NumenEnergyManager.getChunk(world, player.getChunkPos());
                                    // Энергию печатаем сразу: если она выше 25%,
                                    // пятно начнёт отступать само
                                    player.sendMessage(Text.literal(
                                            "Graviton anomaly: " + data.hasGravitonAnomaly() +
                                                    " (" + data.getAnomalyCenterX() + ", " + data.getAnomalyCenterZ() + ")" +
                                                    " | energy: " + data.getEnergy() + "/" + data.getMaxEnergy()
                                    ), false);

                                    return 1;
                                })
                        )
                )

                // ⚡ Отладка: установить энергию текущего чанка.
                // Ниже 20% — гравитон появляется, выше 25% — отступает.
                .then(CommandManager.literal("energy")
                        .then(CommandManager.argument("value", IntegerArgumentType.integer(0, 5000))
                                .executes(context -> {

                                    ServerPlayerEntity player = context.getSource().getPlayer();
                                    ServerWorld world = player.getServerWorld();
                                    int value = IntegerArgumentType.getInteger(context, "value");

                                    NumenChunkData data = NumenEnergyManager.getChunk(world, player.getChunkPos());
                                    data.setEnergy(value);
                                    NumenWorldState.get(world).markDirty();

                                    player.sendMessage(Text.literal(
                                            "Energy: " + data.getEnergy() + " / " + data.getMaxEnergy()
                                    ), false);

                                    return 1;
                                })
                        )
                )

                // 🌀 Отладка: установить стабильность текущего чанка
                .then(CommandManager.literal("stability")
                        .then(CommandManager.argument("value", IntegerArgumentType.integer(1, 100))
                                .executes(context -> {

                                    ServerPlayerEntity player = context.getSource().getPlayer();
                                    ServerWorld world = player.getServerWorld();
                                    int value = IntegerArgumentType.getInteger(context, "value");

                                    NumenChunkData data = NumenEnergyManager.getChunk(world, player.getChunkPos());
                                    data.setStability(value);
                                    NumenWorldState.get(world).markDirty();

                                    player.sendMessage(Text.literal("Stability: " + data.getStability()), false);

                                    return 1;
                                })
                        )
                )

                // ☠ Отладка: установить миазму текущего чанка.
                // Выше 70 — заражённый чанк, в нём появляются споры; стабильность пересчитывается сама.
                .then(CommandManager.literal("miasma")
                        .then(CommandManager.argument("value", IntegerArgumentType.integer(1, 100))
                                .executes(context -> {

                                    ServerPlayerEntity player = context.getSource().getPlayer();
                                    ServerWorld world = player.getServerWorld();
                                    int value = IntegerArgumentType.getInteger(context, "value");

                                    NumenChunkData data = NumenEnergyManager.getChunk(world, player.getChunkPos());
                                    data.setMiasma(value);
                                    NumenWorldState.get(world).markDirty();

                                    player.sendMessage(Text.literal(
                                            "Miasma: " + data.getMiasma() + " | stability: " + data.getStability()
                                    ), false);

                                    return 1;
                                })
                        )
                )

        );
    }
}