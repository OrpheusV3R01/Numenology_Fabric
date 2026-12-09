package numenology;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.registry.FuelRegistry;
import net.fabricmc.fabric.api.registry.StrippableBlockRegistry;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import numenology.client.render.RadiatorBackpackTrinketRenderer;
import numenology.codex.CodexManager;
import numenology.effect.ModEffects;
import numenology.energy.AspectBindings;
import numenology.event.GravitonAnomalyHandler;
import numenology.event.MagneticAnomalyHandler;
import numenology.event.MiasmaSporeHandler;
import numenology.event.WeaponPoisonHandler;
import numenology.item.client.PoisonTooltipHandler;
import numenology.recipe.*;
import numenology.research.ResearchDebugCommand;
import numenology.research.ResearchEvents;
import numenology.research.ResearchUseHandler;
import numenology.screen.ModScreenHandlers;
import numenology.util.ModLootTableModifiers;
import numenology.util.ResonatorHelper;
import numenology.world.GravitonAnomalySystem;
import numenology.world.LumenEnergySystem;
import numenology.world.MagneticAnomalySystem;
import numenology.world.gen.ModBiomeModifications;
import numenology.world.gen.ModStateProviders;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;



import numenology.block.ModBlockEntities;
import numenology.block.ModBlocks;
import numenology.boat.ModBoats;
import numenology.command.NumenCommand;
import numenology.entity.ModEntities;
import numenology.item.ModItems;
import numenology.item.ModItemGroups;
import numenology.world.gen.ModOreGeneration;
import numenology.world.gen.feature.ModFeatures;
import numenology.world.NumenTreeManager;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.resource.ResourceType;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import numenology.network.ModPackets;


// 🔹 Integration
import numenology.integration.trinkets.TrinketsIntegration;
import software.bernie.geckolib.GeckoLib;

public class Numenology implements ModInitializer {

	public static final String MOD_ID = "numenology";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);



	@Override
	public void onInitialize() {



		LOGGER.info("Loading Numenology...");

		// ==============================
		// 🔹 Integration (ОЧЕНЬ РАНО)
		// ==============================
		TrinketsIntegration.init();
		CodexManager.init();
		//ResearchManager.init();


		// ==============================
		// 🔥 СНАЧАЛА БАЗА (КРИТИЧНО) — ДОЛЖНО БЫТЬ В НАЧАЛЕ!
		// ==============================
		ModEffects.registerEffects();
		ModItems.registerModItems();
		ModBlocks.registerModBlocks();
		ModBlockEntities.registerBlockEntities();
		ModBoats.register();
		ModEntities.registerEntities();


		// ==============================
		// ОСТАЛЬНОЕ
		// ==============================

		ServerTickEvents.START_SERVER_TICK.register(server -> {
			// Раз в 20 тиков (1 секунда), чтобы не нагружать сервер постоянными проверками
			if (server.getTicks() % 20 == 0) {
				for (var player : server.getPlayerManager().getPlayerList()) {

					// 🔥 ИСПРАВЛЕНО: используем getCommandTags() вместо getScoreboardTags()
					if (!player.getCommandTags().contains("numenology_resonance_hint_shown")) {

						// Проверяем, есть ли в инвентаре перо или чернильный мешок
						if (player.getInventory().contains(Items.FEATHER.getDefaultStack()) ||
								player.getInventory().contains(Items.INK_SAC.getDefaultStack())) {

							// Отправляем текст из ru_ru.json
							player.sendMessage(Text.translatable("numenology.hint.resonance_discovered"), false);

							// 🔥 ИСПРАВЛЕНО: используем addCommandTag() вместо addScoreboardTag()
							player.addCommandTag("numenology_resonance_hint_shown");
						}
					}
				}
			}
		});

		GeckoLib.initialize();

		ResourceManagerHelper.get(ResourceType.SERVER_DATA).registerReloadListener(new FermentationReloadListener());
		ResourceManagerHelper.get(ResourceType.SERVER_DATA).registerReloadListener(new MagneticMixerReloadListener());
		ModLootTableModifiers.modifyLootTables();

		Registry.register(Registries.RECIPE_SERIALIZER, new Identifier(MOD_ID, PressingRecipe.Serializer.ID), PressingRecipe.Serializer.INSTANCE);
		Registry.register(Registries.RECIPE_TYPE, new Identifier(MOD_ID, PressingRecipe.Type.ID), PressingRecipe.Type.INSTANCE);

		ModRecipes.register();
		ModFeatures.register();
		ResourceManagerHelper.get(ResourceType.SERVER_DATA)
				.registerReloadListener(new CrucibleReloadListener());

		ModPackets.registerC2S();
		ModScreenHandlers.register();

		// ==============================
		// 🔥 ОБТЁСЫВАНИЕ
		// ==============================

		StrippableBlockRegistry.register(ModBlocks.NUMEN_LOG, ModBlocks.STRIPPED_NUMEN_LOG);
		StrippableBlockRegistry.register(ModBlocks.NUMEN_RESIN_LOG, ModBlocks.STRIPPED_NUMEN_LOG);

		UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
			// Проверяем только на сервере (чтобы не дублировать дроп) и только если игрок держит топор в активной руке
			if (!world.isClient() && hand == Hand.MAIN_HAND && player.getStackInHand(hand).getItem() instanceof AxeItem) {
				BlockState state = world.getBlockState(hitResult.getBlockPos());

				// Если кликнули топором по смолянистому бревну — выпадает смола этого древа
				Item resin = resinFor(state);
				if (resin != null) {
					// Создаем сущность предмета смолы на месте блока
					ItemEntity resinEntity = new ItemEntity(world,
							hitResult.getBlockPos().getX() + 0.5,
							hitResult.getBlockPos().getY() + 0.5,
							hitResult.getBlockPos().getZ() + 0.5,
							new ItemStack(resin, 1)
					);
					world.spawnEntity(resinEntity);

					// Возвращаем PASS, чтобы ванильный топор ДО СИХ ПОР обтесал бревно в stripped-версию
					return ActionResult.PASS;
				}
			}
			return ActionResult.PASS;
		});

		StrippableBlockRegistry.register(ModBlocks.UMBRA_LOG, ModBlocks.STRIPPED_UMBRA_LOG);
		StrippableBlockRegistry.register(ModBlocks.UMBRA_RESIN_LOG, ModBlocks.STRIPPED_UMBRA_LOG);

		StrippableBlockRegistry.register(ModBlocks.LUMEN_LOG, ModBlocks.STRIPPED_LUMEN_LOG);
		StrippableBlockRegistry.register(ModBlocks.LUMEN_RESIN_LOG, ModBlocks.STRIPPED_LUMEN_LOG);



		// ==============================
		// 🔔 КАЛИБРОВКА РЕЗОНАТОРА ЧЕРЕЗ НОТНЫЙ БЛОК
		// ==============================
		UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
			if (hand != Hand.MAIN_HAND) {
				return ActionResult.PASS;
			}

			ItemStack mainStack = player.getStackInHand(Hand.MAIN_HAND);
			if (!mainStack.isOf(ModItems.ORE_RESONATOR)) {
				return ActionResult.PASS;
			}

			BlockState state = world.getBlockState(hitResult.getBlockPos());
			if (state.isOf(net.minecraft.block.Blocks.NOTE_BLOCK)) {
				if (!world.isClient()) {
					ItemStack offHandStack = player.getStackInHand(Hand.OFF_HAND);

					if (offHandStack.isEmpty()) {
						player.sendMessage(
								Text.translatable("message.numenology.resonator.need_sample").formatted(net.minecraft.util.Formatting.YELLOW),
								true
						);
						world.playSound(null, hitResult.getBlockPos(), net.minecraft.sound.SoundEvents.BLOCK_NOTE_BLOCK_DIDGERIDOO.value(), net.minecraft.sound.SoundCategory.BLOCKS, 1.0F, 0.7F);
						return ActionResult.SUCCESS;
					}

					// 1. Распознаём руду по предмету в левой руке
					net.minecraft.block.Block targetBlock = ResonatorHelper.resolveTargetBlock(offHandStack);

					if (targetBlock != null && targetBlock != net.minecraft.block.Blocks.AIR) {
						// 2. Убираем "Глубинная" — приводим к базовому варианту руды
						targetBlock = ResonatorHelper.normalizeToRegularOre(targetBlock);
						net.minecraft.util.Identifier targetId = Registries.BLOCK.getId(targetBlock);

						// 3. Записываем чистый ID в NBT резонатора
						mainStack.getOrCreateNbt().putString(numenology.item.custom.OreResonatorItem.TARGET_KEY, targetId.toString());

						world.playSound(null, hitResult.getBlockPos(), net.minecraft.sound.SoundEvents.BLOCK_NOTE_BLOCK_CHIME.value(), net.minecraft.sound.SoundCategory.BLOCKS, 1.2F, 1.8F);
						world.playSound(null, hitResult.getBlockPos(), net.minecraft.sound.SoundEvents.BLOCK_AMETHYST_BLOCK_RESONATE, net.minecraft.sound.SoundCategory.BLOCKS, 1.0F, 1.4F);

						// Выведет чистое название: например, "Частота настроена на: Железная руда"
						player.sendMessage(
								Text.translatable("message.numenology.resonator.calibrated", targetBlock.getName()).formatted(net.minecraft.util.Formatting.AQUA),
								true
						);
					} else {
						player.sendMessage(
								Text.translatable("message.numenology.resonator.invalid_sample").formatted(net.minecraft.util.Formatting.RED),
								true
						);
						world.playSound(null, hitResult.getBlockPos(), net.minecraft.sound.SoundEvents.BLOCK_NOTE_BLOCK_BASS.value(), net.minecraft.sound.SoundCategory.BLOCKS, 1.0F, 0.6F);
					}
				}
				return ActionResult.SUCCESS;
			}

			return ActionResult.PASS;
		});

		ServerLifecycleEvents.SERVER_STARTED.register(server -> {
			ResonatorHelper.buildDynamicCache(server);
			LOGGER.info("Resonator ore cache built successfully for all loaded mods.");
		});
		// ==============================
		// 🌍 ГЕНЕРАЦИЯ
		// ==============================

		ModOreGeneration.generateOres();
		ModBiomeModifications.register();
		ModStateProviders.register();
		NumenTreeManager.register();
		WeaponPoisonHandler.register();

		// 🜂 Связка предметов с аспектами (наполненность в плеро)
		AspectBindings.registerDefaults();

		// ==============================
		// 🔥 ТОПЛИВО
		// ==============================

		FuelRegistry.INSTANCE.add(ModBlocks.NUMEN_LOG, 1600);
		FuelRegistry.INSTANCE.add(ModBlocks.NUMEN_RESIN_LOG, 1600);
		FuelRegistry.INSTANCE.add(ModBlocks.STRIPPED_NUMEN_LOG, 1600);

		FuelRegistry.INSTANCE.add(ModBlocks.UMBRA_LOG, 1600);
		FuelRegistry.INSTANCE.add(ModBlocks.UMBRA_RESIN_LOG, 1600);
		FuelRegistry.INSTANCE.add(ModBlocks.STRIPPED_UMBRA_LOG, 1600);
		FuelRegistry.INSTANCE.add(ModBlocks.UMBRA_PLANKS, 300);

		FuelRegistry.INSTANCE.add(ModBlocks.LUMEN_LOG, 1600);
		FuelRegistry.INSTANCE.add(ModBlocks.LUMEN_RESIN_LOG, 1600);
		FuelRegistry.INSTANCE.add(ModBlocks.STRIPPED_LUMEN_LOG, 1600);
		FuelRegistry.INSTANCE.add(ModBlocks.LUMEN_PLANKS, 300);

		LumenEnergySystem.register();
		MagneticAnomalySystem.register();
		MagneticAnomalyHandler.register();
		GravitonAnomalySystem.register();
		GravitonAnomalyHandler.register();
		MiasmaSporeHandler.register();
		ResearchEvents.register();
		ResearchUseHandler.register();
		ResearchDebugCommand.register();

		// ==============================
		// 📦 ГРУППЫ
		// ==============================

		ModItemGroups.registerItemGroups();

		// Таймер для отправки данных чанка клиентам
		net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTicks() % 5 != 0) return;

			Identifier packetId = new Identifier("numenology", "hud_sync_packet");

			for (net.minecraft.server.network.ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {

				boolean wearingMonocular = numenology.item.custom.MonocularItem.isWearing(player);
				boolean holdingMeter = player.getMainHandStack().isOf(numenology.item.ModItems.NUMENOMETER) ||
						player.getOffHandStack().isOf(numenology.item.ModItems.NUMENOMETER);

				if (wearingMonocular || holdingMeter) {
					net.minecraft.server.world.ServerWorld world = player.getServerWorld();
					numenology.energy.NumenChunkData data = numenology.energy.NumenEnergyManager.getChunk(world, player.getChunkPos());

					if (data != null) {
						net.minecraft.network.PacketByteBuf buf = net.fabricmc.fabric.api.networking.v1.PacketByteBufs.create();
						buf.writeInt(data.getEnergy());
						buf.writeInt(data.getMaxEnergy());
						buf.writeInt(data.getMiasma());
						buf.writeInt(data.getStability());

						net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(player, packetId, buf);
					}
				}
			}
		});


		// ==========================================
		// 💧 ЛОГИКА ДРОПА СМОЛЫ ПРИ СРУБАНИИ ДЕРЕВА
		// ==========================================
		net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> {
			// Проверяем только на сервере, только для смолянистого бревна и только если игрок не в креативе
			Item resin = resinFor(state);
			Block leaves = leavesFor(state);

			if (!world.isClient() && resin != null && leaves != null && !player.isCreative()) {

				// Проверяем наличие листвы над бревном (сканируем до 5 блоков вверх)
				boolean isWildTree = false;
				for (int i = 1; i <= 5; i++) {
					BlockState upperState = world.getBlockState(pos.up(i));
					if (upperState.isOf(leaves)) {
						isWildTree = true;
						break;
					}
				}

				// Если сверху обнаружена родная листва — это настоящее живое дерево!
				if (isWildTree) {
					net.minecraft.util.math.random.Random random = world.getRandom();

					// Шанс 25% (0.25F)
					if (random.nextFloat() < 0.25F) {
						int count = random.nextInt(5) + 2; // Случайно от 2 до 6 штук

						ItemEntity resinEntity = new ItemEntity(world,
								pos.getX() + 0.5,
								pos.getY() + 0.5,
								pos.getZ() + 0.5,
								new ItemStack(resin, count)
						);
						world.spawnEntity(resinEntity);
					}
				}
			}
		});


		// ==============================
		// 📜 КОМАНДЫ
		// ==============================

		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
			NumenCommand.register(dispatcher);
		});

	}

	// 💧 Смола, которая выпадает из смолянистого бревна конкретного древа.
	private static Item resinFor(BlockState state) {
		if (state.isOf(ModBlocks.NUMEN_RESIN_LOG)) return ModItems.NUMEN_RESIN;
		if (state.isOf(ModBlocks.UMBRA_RESIN_LOG)) return ModItems.UMBRA_RESIN;
		if (state.isOf(ModBlocks.LUMEN_RESIN_LOG)) return ModItems.LUMEN_RESIN;
		return null;
	}

	// 🍃 Родная листва, по которой определяется «живое дерево».
	private static Block leavesFor(BlockState state) {
		if (state.isOf(ModBlocks.NUMEN_RESIN_LOG)) return ModBlocks.NUMEN_LEAVES;
		if (state.isOf(ModBlocks.UMBRA_RESIN_LOG)) return ModBlocks.UMBRA_LEAVES;
		if (state.isOf(ModBlocks.LUMEN_RESIN_LOG)) return ModBlocks.LUMEN_LEAVES;
		return null;
	}
}