package numenology.client;

import com.terraformersmc.terraform.boat.api.client.TerraformBoatClientHelper;
import dev.emi.trinkets.api.client.TrinketRendererRegistry;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.model.ModelLoadingRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.*;
import net.minecraft.block.Blocks;
import net.minecraft.client.color.world.BiomeColors;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;
import net.minecraft.client.render.item.BuiltinModelItemRenderer;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import numenology.client.render.*;
import numenology.entity.ModEntities;
import net.minecraft.client.gui.screen.ingame.HandledScreens;

import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;
import numenology.block.ModBlockEntities;
import numenology.client.render.PressDriveRenderer;

import net.minecraft.client.gui.screen.ingame.HandledScreens;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.FlyingItemEntityRenderer;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.BakedModelManager;
import net.minecraft.util.math.RotationAxis;
import numenology.client.hud.NumenHudRenderer;
import numenology.client.model.FocusingGauntletModel;
import numenology.client.render.MagneticMixerRenderer;
import numenology.client.screen.DryingTableScreen;
import numenology.client.screen.NumenologistsWorkbenchScreen;
import numenology.client.screen.NumenSmelteryScreen;
import numenology.item.client.PoisonTooltipHandler;
import numenology.item.custom.NumenSteelChestplateItem;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import numenology.screen.ModScreenHandlers;

import numenology.screen.ModScreenHandlers;
import numenology.client.screen.ResearchTableScreen;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.item.ItemStack;

import numenology.item.ModItems;

import numenology.block.ModBlocks;
import numenology.block.ModBlockEntities;
import numenology.boat.ModBoats;
import numenology.network.ModPackets;

import net.minecraft.client.item.ModelPredicateProviderRegistry;
import net.minecraft.util.Identifier;
import net.minecraft.entity.player.PlayerEntity;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.client.RenderProvider;
import software.bernie.geckolib.renderer.GeoArmorRenderer;
import numenology.client.render.NumenSteelChestplateRenderer;
import numenology.item.custom.NumenSteelChestplateItem;



public class NumenologyClient implements ClientModInitializer {

    public static final EntityModelLayer GAUNTLET_LAYER = new EntityModelLayer(new Identifier("numenology", "focusing_gauntlet"), "main");

    @Override
    public void onInitializeClient() {
        System.out.println("CLIENT INIT");

        // Слои моделей лодок Terraform Boat API
        TerraformBoatClientHelper.registerModelLayers(ModBoats.NUMEN_BOAT_ID, false);
        TerraformBoatClientHelper.registerModelLayers(ModBoats.UMBRA_BOAT_ID, false);
        TerraformBoatClientHelper.registerModelLayers(ModBoats.LUMEN_BOAT_ID, false);



        ModelLoadingRegistry.INSTANCE.registerModelProvider((manager, out) -> {
            out.accept(new Identifier("numenology", "item/numenometer_3d"));
            out.accept(new Identifier("numenology", "item/numenometer_gui")); // 2D иконка

            out.accept(new Identifier("numenology", "item/numen_steel_helmet"));
        });

        ArmorRenderer.register((matrices, vertexConsumers, stack, entity, slot, light, contextModel) -> {

            MinecraftClient client = MinecraftClient.getInstance();

            ItemRenderer renderer = client.getItemRenderer();

            BakedModel model = client.getBakedModelManager().getModel(
                    new Identifier("numenology", "item/numen_steel_helmet")
            );

            matrices.push();

            // Следуем за головой
            contextModel.head.rotate(matrices);

            // =========================
            // FIX ITEM MODEL SPACE
            // =========================

            matrices.scale(1.0F, -1.0F, -1.0F);

            matrices.scale(0.625F, 0.625F, 0.625F);

            matrices.translate(-0.5F, -0.5F, -0.5F);

            matrices.translate(0.5, 0.95, 0.5);

            // =========================
            // ВОТ ЭТО ГЛАВНЫЙ ФИКС
            // =========================

            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F));

            renderer.renderItem(
                    stack,
                    ModelTransformationMode.NONE,
                    false,
                    matrices,
                    vertexConsumers,
                    light,
                    OverlayTexture.DEFAULT_UV,
                    model
            );

            matrices.pop();

        }, ModItems.NUMEN_STEEL_HELMET);

        BuiltinItemRendererRegistry.INSTANCE.register(ModItems.NUMENOMETER, (stack, mode, matrices, vertexConsumers, light, overlay) -> {
            ItemRenderer renderer = MinecraftClient.getInstance().getItemRenderer();
            BakedModelManager modelManager = MinecraftClient.getInstance().getBakedModelManager();

            // 1. ПРОВЕРКА НА РУКИ (3D МОДЕЛЬ)
            if (mode.isFirstPerson() || mode == ModelTransformationMode.THIRD_PERSON_RIGHT_HAND || mode == ModelTransformationMode.THIRD_PERSON_LEFT_HAND) {
                BakedModel model3d = modelManager.getModel(new Identifier("numenology", "item/numenometer_3d"));
                matrices.push();
                model3d.getTransformation().getTransformation(mode).apply(false, matrices);
                // Твои проверенные координаты для рук[cite: 37]
                matrices.translate(-0.5f, 0.50f, 0.55f);
                renderer.renderItem(stack, mode, false, matrices, vertexConsumers, light, overlay, model3d);
                matrices.pop();

            } else {
                BakedModel guiModel = modelManager.getModel(new Identifier("numenology", "item/numenometer_gui"));
                matrices.push();

                if (mode == ModelTransformationMode.GUI) {
                    matrices.translate(0.25f, 0.25f, 0.0f);
                    guiModel.getTransformation().getTransformation(mode).apply(false, matrices);
                    matrices.translate(0.25f, 0.25f, 0.0f);
                }
                else if (mode == ModelTransformationMode.GROUND) {
                    matrices.translate(0.25f, 0.25f, 0.25f);
                    guiModel.getTransformation().getTransformation(mode).apply(false, matrices);
                    matrices.scale(0.5f, 0.5f, 0.5f); // Увеличиваем, чтобы не был крошечным
                    matrices.translate(0.25f, 0.25f, 0.25f);
                }
                else if (mode == ModelTransformationMode.FIXED) {

                    matrices.translate(0.0f, 0.0f, 0.5f);

                    // ЦЕНТРИРУЕМ И МАСШТАБИРУЕМ
                    matrices.translate(0.25f, 0.25f, 0.0f);
                    matrices.scale(1f, 1f, 1f); // Вернем стандартный масштаб
                    matrices.translate(0.25f, 0.25f, 0.0f);
                }

                renderer.renderItem(stack, mode, false, matrices, vertexConsumers, light, overlay, guiModel);
                matrices.pop();
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // Проверяем, что игрок в мире и игра не на паузе
            if (client.world != null && client.player != null && !client.isPaused()) {

                // Оптимизация: проверяем окружение раз в 5 тиков (0.25 сек), чтобы полет был плавным и плотным
                if (client.world.getTime() % 5 == 0) {
                    var player = client.player;
                    var world = client.world;

                    // Проверяем, держит ли игрок инструменты писаря в любой из рук
                    ItemStack mainHand = player.getStackInHand(Hand.MAIN_HAND);
                    ItemStack offHand = player.getStackInHand(Hand.OFF_HAND);

                    if (mainHand.isOf(ModItems.SCRIBER_TOOLS) || offHand.isOf(ModItems.SCRIBER_TOOLS)) {
                        BlockPos playerPos = player.getBlockPos();
                        int radius = 6;

                        // Перебираем область вокруг игрока
                        for (int x = -radius; x <= radius; x++) {
                            for (int y = -radius; y <= radius; y++) {
                                for (int z = -radius; z <= radius; z++) {
                                    BlockPos checkPos = playerPos.add(x, y, z);

                                    // Если нашли книжную полку
                                    if (world.getBlockState(checkPos).isOf(Blocks.BOOKSHELF)) {

                                        // Координаты центра книжной полки
                                        double shelfX = checkPos.getX() + 0.5;
                                        double shelfY = checkPos.getY() + 0.5;
                                        double shelfZ = checkPos.getZ() + 0.5;

                                        // Точка назначения частицы — район груди/глаз игрока (чуть выше его ног)
                                        double targetX = player.getX();
                                        double targetY = player.getY() + 1.0;
                                        double targetZ = player.getZ();

                                        // Магия ванильного ENCHANT:
                                        // 1. Первые три параметра — это КУДА прилетит буква (к игроку).
                                        // 2. Следующие три параметра — это СМЕЩЕНИЕ относительно точки назначения,
                                        //    то есть откуда она начнет полет (от книжной полки).
                                        double offsetX = shelfX - targetX;
                                        double offsetY = shelfY - targetY;
                                        double offsetZ = shelfZ - targetZ;

                                        // Спавним 2 частицы за один проход для плотности эффекта
                                        for (int i = 0; i < 2; i++) {
                                            world.addParticle(
                                                    ParticleTypes.ENCHANT,
                                                    targetX + (world.random.nextDouble() - 0.5) * 0.3, // Небольшой разброс у тела игрока
                                                    targetY + (world.random.nextDouble() - 0.5) * 0.3,
                                                    targetZ + (world.random.nextDouble() - 0.5) * 0.3,
                                                    offsetX,
                                                    offsetY,
                                                    offsetZ
                                            );
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        });


        TrinketRendererRegistry.registerRenderer(ModItems.FOCUSING_GAUNTLET, new FocusingGauntletRenderer());

        BlockEntityRendererFactories.register(ModBlockEntities.PRESS_DRIVE_BE, PressDriveRenderer::new);

        BlockEntityRendererFactories.register(ModBlockEntities.PRESS_PLATFORM_BE, PressPlatformRenderer::new);

        BlockEntityRendererFactories.register(ModBlockEntities.MAGNETIC_MIXER_BE, MagneticMixerRenderer::new);

        // ☠️ Летящая склянка с ядом — рисуем как предмет, а не как снежок.
        EntityRendererRegistry.register(ModEntities.POISON_BOTTLE, FlyingItemEntityRenderer::new);

        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.TURQUOISE_BUSH, RenderLayer.getCutout());

        // 🧪 Артефакторий: стекло колб и накопитель имеют полупрозрачные пиксели.
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.NUMENOLOGISTS_WORKBENCH, RenderLayer.getTranslucent());

        ModelPredicateProviderRegistry.register(ModItems.GARDEN_BAG, new Identifier("filled"),
                (stack, world, entity, seed) -> {
                    return stack.hasNbt() && stack.getNbt().getBoolean("hasBush") ? 1.0F : 0.0F;
                });

        NumenHudRenderer.init();

        // Регистрация приема пакета с данными чанка
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.registerGlobalReceiver(
                new Identifier("numenology", "hud_sync_packet"),
                (client, handler, buf, responseSender) -> {
                    int energy = buf.readInt();
                    int maxEnergy = buf.readInt();
                    int miasma = buf.readInt();
                    int stability = buf.readInt();

                    client.execute(() -> {
                        numenology.client.hud.NumenHudRenderer.updateClientData(energy, maxEnergy, miasma, stability);
                    });
                }
        );

        System.out.println("[Numenology] Client HUD initialized!");

// Твоя существующая строка регистрации рендерера (оставь её)
        TrinketRendererRegistry.registerRenderer(ModItems.FOCUSING_GAUNTLET, new FocusingGauntletRenderer());

        MonocularTrinketRenderer.register();
        RadiatorBackpackTrinketRenderer.register();
        PoisonTooltipHandler.register();
        numenology.client.render.DuffelBagRenderer.register();

        ModelLoadingRegistry.INSTANCE.registerModelProvider((manager, out) -> {
            out.accept(new net.minecraft.util.Identifier("numenology", "item/duffel_bag_baked"));
        });


        HandledScreens.register(
                ModScreenHandlers.NUMEN_SMELTERY,
                NumenSmelteryScreen::new
        );

        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.RUNIC_TABLE, RenderLayer.getTranslucent());

        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.DISTILLATION_STILL, RenderLayer.getTranslucent());

        // =========================
        // 🔥 GUI РЕГИСТРАЦИЯ (ВОТ ЧЕГО НЕ ХВАТАЛО)
        // =========================
        HandledScreens.register(
                ModScreenHandlers.RESEARCH_TABLE,
                ResearchTableScreen::new
        );

        // =========================
        // 🔥 ВОТ ФИКС
        // =========================
        BlockRenderLayerMap.INSTANCE.putBlock(
                ModBlocks.RESEARCH_TABLE,
                RenderLayer.getCutout()
        );

        // =========================
        // 🔮 NUMEN NODE
        // =========================
        BlockRenderLayerMap.INSTANCE.putBlock(
                ModBlocks.NUMEN_NODE,
                RenderLayer.getTranslucent()
        );

        // =========================
        // 🌳 NUMEN TREE
        // =========================
        BlockRenderLayerMap.INSTANCE.putBlock(
                ModBlocks.NUMEN_SAPLING,
                RenderLayer.getCutout()
        );

        BlockRenderLayerMap.INSTANCE.putBlock(
                ModBlocks.NUMEN_LEAVES,
                RenderLayer.getCutout()
        );

        ModPackets.registerS2C();

        // Сбрасываем клиентский кэш знаний при отключении от сервера
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) ->
                numenology.research.KnowledgeManager.clearClientCache());

        // =========================
        // 🌑 UMBRA TREE
        // =========================
        BlockRenderLayerMap.INSTANCE.putBlock(
                ModBlocks.UMBRA_SAPLING,
                RenderLayer.getCutout()
        );

        BlockRenderLayerMap.INSTANCE.putBlock(
                ModBlocks.UMBRA_LEAVES,
                RenderLayer.getCutout()
        );

        // =========================
        // 🌕 LUMEN TREE
        // =========================
        BlockRenderLayerMap.INSTANCE.putBlock(
                ModBlocks.LUMEN_SAPLING,
                RenderLayer.getCutout()
        );

        BlockRenderLayerMap.INSTANCE.putBlock(
                ModBlocks.LUMEN_LEAVES,
                RenderLayer.getCutout()
        );

        BlockRenderLayerMap.INSTANCE.putBlock(
                ModBlocks.NUMEN_GLASS,
                RenderLayer.getTranslucent()
        );

        BlockRenderLayerMap.INSTANCE.putBlock(
                        ModBlocks.NUMEN_CLUSTER,
                        RenderLayer.getTranslucent()
        );

        net.minecraft.client.render.block.entity.BlockEntityRendererFactories.register(
                numenology.block.ModBlockEntities.NUMEN_NODE,
                numenology.nodes.NumenNodeRenderer::new
        );

        BlockEntityRendererFactories.register(
                ModBlockEntities.DRYING_TABLE_BE,
                numenology.client.render.DryingTableRenderer::new
        );

        net.minecraft.client.gui.screen.ingame.HandledScreens.register(
                numenology.screen.ModScreenHandlers.DUFFEL_BAG_SCREEN_HANDLER,
                numenology.screen.DuffelBagScreen::new
        );

        // Регистрация горячих клавиш мода
        numenology.client.ModKeyBindings.register();

        // 🧲 Кэш зоны магнитной аномалии: нужен компасу, чтобы крутиться как в Незере
        ClientTickEvents.END_CLIENT_TICK.register(ClientAnomalyZone::tick);

        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.DRYING_TABLE,
                RenderLayer.getCutout());

        HandledScreens.register(ModScreenHandlers.DRYING_TABLE, DryingTableScreen::new);

        HandledScreens.register(
                ModScreenHandlers.NUMENOLOGISTS_WORKBENCH,
                NumenologistsWorkbenchScreen::new
        );

        // =========================
        // 🧪 ТИГЕЛЬ РЕНДЕР (ФИКС)
        // =========================
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> {

            ColorProviderRegistry.BLOCK.register((state, world, pos, tintIndex) -> {
                if (world != null && pos != null) {
                    return BiomeColors.getWaterColor(world, pos);
                }
                return 0x3F76E4;
            }, ModBlocks.NUMEN_CRUCIBLE);

            System.out.println("REGISTER RENDERER");

        });




    }
}