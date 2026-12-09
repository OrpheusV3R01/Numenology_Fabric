package numenology.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import numenology.block.ModBlocks;
import numenology.item.ModItems;

public class ModEnglishLanguageProvider extends FabricLanguageProvider {

    public ModEnglishLanguageProvider(FabricDataOutput dataOutput) {
        super(dataOutput, "en_us");
    }

    @Override
    public void generateTranslations(TranslationBuilder builder) {
        // ==============================================
        // RESEARCH AND KNOWLEDGE
        // ==============================================
        builder.add("message.numenology.research.suspected", "You notice strange properties...");
        builder.add("message.numenology.research.missing_reqs", "Hmm... Something is missing to understand");
        builder.add("message.numenology.research.completed", "Knowledge consolidated.");
        builder.add("message.numenology.research.forgotten", "I think I forgot something important...");
        builder.add("message.numenology.research.tools_empty", "The scribing tools are out of ink.");
        builder.add("message.numenology.research.note_created", "The note is written.");
        builder.add("message.numenology.research.note_copied", "A copy of the research is ready.");
        builder.add("message.numenology.research.note_no_paper", "You need paper to write it down.");
        builder.add("message.numenology.research.note_need_codex", "Without the Numen Codex there is nowhere to put the note.");
        builder.add("message.numenology.research.note_invalid", "The note is damaged — nothing can be made out.");
        builder.add("message.numenology.research.note_missing_base", "Something seems to be missing...");
        builder.add("message.numenology.research.note_already_known", "That knowledge is already in the Codex.");
        builder.add("message.numenology.research.note_learned", "The knowledge from the note is now in the Codex.");
        builder.add("message.numenology.research.note_page_learned", "A new page has appeared in the Codex.");
        builder.add("message.numenology.research.page_suspected", "Something new flickers in your notes...");
        builder.add("message.numenology.research.debug_header", "=== Research (debug) ===");
        builder.add("container.numenology.research_table", "Research Table");
        builder.add("container.numenology.numenologists_workbench", "Artifactory");

        builder.add("message.numenology.reward.hematite_processing", "I now understand how to work with hematite...");
        builder.add("message.numenology.reward.crucible_basics", "I can now create a crucible...");
        builder.add("message.numenology.reward.numen_transmutation_tier1", "I'm beginning to understand transmutation...");
        builder.add("message.numenology.reward.defensive_equipment", "I now know how to craft protective equipment...");
        builder.add("message.numenology.reward.natural_science", "I should start writing down what I observe...");
        builder.add("message.numenology.reward.mechanical_pressing", "I can now assemble a mechanical press...");
        builder.add("message.numenology.reward.first_contact_numen", "The Numen exists — and it answers...");
        builder.add("message.numenology.reward.magic_flora", "The trees of this land are steeped in Numen...");
        builder.add("message.numenology.reward.heated_forge", "I now know how to assemble a smeltery...");
        builder.add("message.numenology.reward.molten_steel", "Molten metal obeys the Numen...");
        builder.add("message.numenology.reward.research_tools", "I can now craft the researcher's tools...");
        builder.add("message.numenology.reward.miraculous_cooking", "Cooking is alchemy too...");
        builder.add("message.numenology.reward.intoxicating_aroma", "Fermentation reveals new depths...");
        builder.add("message.numenology.reward.fractional_distillation", "I can now split mixtures into fractions...");
        builder.add("message.numenology.reward.magnetic_synthesis", "A magnetic field brings reagents together...");
        builder.add("message.numenology.reward.lethal_drinks", "I can now brew more than medicine...");

        builder.add("command.numenology.research.completed", "Completed research: ");
        builder.add("command.numenology.research.suspected", "Suspicious research: ");
        builder.add("command.numenology.research.pages_completed", "Completed pages: ");
        builder.add("command.numenology.research.pages_suspected", "Suspected pages: ");
        builder.add("command.numenology.research.granted", "Granted: %s");
        builder.add("command.numenology.research.granted_page", "Granted page: %s");
        builder.add("command.numenology.research.granted_all", "Researches granted: %s");
        builder.add("command.numenology.research.unknown", "Unknown id: %s");
        builder.add("command.numenology.research.reset", "Research progress reset.");

        // ==========================================
        // CREATIVE TABS
        // ==========================================
        builder.add("itemgroup.numenology", "Numenology");
        builder.add("itemgroup.numenology_alchemy", "Numenology: Alchemy");

        // ==========================================
        // ALERTS & NOTIFICATIONS (EQUIPMENT)
        // ==========================================
        builder.add("message.numenology.heating_station.changed.low", "§6[Heater] §aSet to Low heating");
        builder.add("message.numenology.heating_station.changed.medium", "§6[Heater] §eSet to Medium heating");
        builder.add("message.numenology.heating_station.changed.high", "§6[Heater] §cSet to High heating!");
        builder.add("message.numenology.heating_station.current.low", "§6Current mode: §aLow heat");
        builder.add("message.numenology.heating_station.current.medium", "§6Current mode: §eMedium heat");
        builder.add("message.numenology.heating_station.current.high", "§6Current mode: §cHigh heat");

        builder.add("message.numenology.distillation_still.filled", "§6[Still] §a%s mash loaded. 3 fractions available.");
        builder.add("message.numenology.distillation_still.full", "§6[Still] §cThe still is still processing the previous batch!");
        builder.add("message.numenology.distillation_still.empty", "§6[Still] §cInside: Empty");
        builder.add("message.numenology.distillation_still.info", "§6[Still] §7Contents: §a%s §8[ %s %s %s §8]");

        builder.add("message.numenology.drain_tap.disconnected", "§c[Tap] §7The tap is not connected to the alchemical system.");
        builder.add("message.numenology.drain_tap.cold_still", "§b[Tap] §7The system is connected, but the still has cooled down.");
        builder.add("message.numenology.drain_tap.empty_still", "§6[Tap] §7The main chamber is empty. No distillation raw material in the still.");
        builder.add("message.numenology.drain_tap.need_flask", "§6[Tap] §7A Glass Flask is required to collect this fraction.");
        builder.add("message.numenology.drain_tap.already_drained", "§6[Tap] §cThis fraction (%s) has already been fully drained!");
        builder.add("message.numenology.drain_tap.flowing", "%s drains into the flask...");

        builder.add("message.numenology.crucible.mixed_resin", "§6[Crucible] §cThe crucible already holds a different resin — solutions cannot be mixed.");
        builder.add("message.numenology.crucible.busy", "§6[Crucible] §cThe crucible is not empty — empty it first.");

        builder.add("message.numenology.barrel_accelerated", "§aFermentation process accelerated with sugar!");
        builder.add("message.numenology.barrel_already_boosted", "§cThe fermentation has already been boosted or modified!");
        builder.add("message.numenology.barrel_resin_added", "§bReinforcing catalyst added. The mash is imbued with Numen...");
        builder.add("message.numenology.barrel_need_vial", "§cA Glass Vial is required to collect this brew!");
        builder.add("message.numenology.barrel_need_jug", "§cA Clay Jug is required to collect the mash!");

        builder.add("message.numenology.mixer_empty", "§cNot enough ingredients for the reaction!");
        builder.add("message.numenology.need_gauntlet", "§cA Focusing Gauntlet is required for activation!");
        builder.add("message.numenology.mixer_invalid_recipe", "§cThese components do not react!");

        builder.add("numenology.hint.resonance_discovered", "§3§oYou sense a strange resonance of energy in this world... It's worth studying this power. To do so, you must create §3§n§oscribe's tools§r§3§o for writing and search old §3§n§obookshelves§r for relevant knowledge.");

        // ==========================================
        // RAW NAMES AND FRACTIONS
        // ==========================================
        builder.add("raw.numenology.apple", "Apple");
        builder.add("fraction.numenology.apple.head", "Apple Ether");
        builder.add("fraction.numenology.apple.body", "Apple Alcohol");
        builder.add("fraction.numenology.apple.tails", "Apple Oil");

        builder.add("raw.numenology.wheat", "Wheat");
        builder.add("fraction.numenology.wheat.head", "Wheat Ether");
        builder.add("fraction.numenology.wheat.body", "Wheat Alcohol");
        builder.add("fraction.numenology.wheat.tails", "Wheat Oil");

        builder.add("raw.numenology.fruit", "Fruit");
        builder.add("fraction.numenology.fruit.head", "Fruit Ether");
        builder.add("fraction.numenology.fruit.body", "Fruit Alcohol");
        builder.add("fraction.numenology.fruit.tails", "Fruit Oil");

        builder.add("raw.numenology.field", "Field");
        builder.add("fraction.numenology.field.head", "Field Ether");
        builder.add("fraction.numenology.field.body", "Field Alcohol");
        builder.add("fraction.numenology.field.tails", "Field Oil");

        builder.add("raw.numenology.turquoise", "Turquoise");
        builder.add("fraction.numenology.turquoise.head", "Turquoise Ether");
        builder.add("fraction.numenology.turquoise.body", "Turquoise Alcohol");
        builder.add("fraction.numenology.turquoise.tails", "Turquoise Oil");

        // ==========================================
        // HUD, GUI AND CONTROLS
        // ==========================================
        builder.add("hud.numenology.chunk.title", "Area Analysis");
        builder.add("hud.numenology.chunk.energy", "Energy");
        builder.add("hud.numenology.chunk.miasma", "Miasma Level");
        builder.add("hud.numenology.chunk.stability", "Stability");

        builder.add("numenology.numen_field", "Numen Field");
        builder.add("numenology.energy", "Energy: %s");
        builder.add("numenology.miasma", "Miasma: %s");
        builder.add("numenology.stability", "Stability: %s");

        builder.add("gui.numenology.drying_table.title", "Drying Table");
        builder.add("gui.numenology.smeltery.line1", "Numen");
        builder.add("gui.numenology.smeltery.line2", "Smeltery");
        builder.add("gui.numenology.research_table.button.research", "Research");
        builder.add("gui.numenology.research_table.button.note", "Note");
        builder.add("gui.numenology.research_table.button.copy", "Copy");

        builder.add("gui.numenology.numenologists_workbench.energy", "Chunk energy");
        builder.add("gui.numenology.numenologists_workbench.energy.value", "%s / %s");
        builder.add("gui.numenology.numenologists_workbench.accumulator", "Accumulator: %s / %s");
        builder.add("gui.numenology.numenologists_workbench.mode.chunk", "From chunk");
        builder.add("gui.numenology.numenologists_workbench.mode.autonomous", "Autonomous");
        builder.add("gui.numenology.numenologists_workbench.mode.tooltip",
                "Switches the Artifactory power mode: from chunk / autonomous");
        builder.add("tooltip.numenology.numen_accumulator.stored", "Charge: %s / %s Plero");
        builder.add("gui.numenology.note_screen.title", "Researcher's Notes");
        builder.add("gui.numenology.note_screen.copy_title", "Copying Research");
        builder.add("gui.numenology.note_screen.empty", "Nothing to write down");
        builder.add("gui.numenology.note_screen.need_paper", "Paper required");
        builder.add("gui.numenology.note_screen.no_ink", "Out of ink");
        builder.add("gui.numenology.note_screen.close", "Close");
        builder.add("container.inventory", "Inventory");

        builder.add("key.numenology.open_duffel_bag", "Open Duffel Bag");
        builder.add("category.numenology.keys", "Numenology");

        builder.add("emi.category.numenology.drying", "Drying Table");

        // ==========================================
        // NUMEN NODES AND APPARATUS
        // ==========================================
        builder.add("nodetype.numenology.normal", "NATURAL NODE");
        builder.add("nodetype.numenology.pure", "PURE NODE");
        builder.add("nodetype.numenology.fading", "FADING NODE");
        builder.add("nodetype.numenology.hungry", "HUNGRY NODE");
        builder.add("nodetype.numenology.collapsing", "COLLAPSING NODE");
        builder.add("nodetype.numenology.infected", "INFECTED NODE");
        builder.add("nodetype.numenology.stabilized", "STABILIZED NODE");

        builder.add("chat.numenology.numenometer.nodeempty", "Aspects depleted, \nusing pure \nNumen");
        builder.add("chat.numenology.numenometer.nodepure", "Pure node");
        builder.add("chat.numenology.numenometer.aspects", "Aspects:");

        // ==========================================
        // BLOCKS: ORES AND SPECIAL MECHANISMS
        // ==========================================
        builder.add(ModBlocks.NUMEN_ORE, "Numen Ore");
        builder.add(ModBlocks.DEEPSLATE_NUMEN_ORE, "Deepslate Numen Ore");

        builder.add(ModBlocks.NUMEN_NODE, "Numen Node");
        builder.add(ModBlocks.NUMEN_CLUSTER, "Resin Cluster");
        builder.add(ModBlocks.NUMEN_CRUCIBLE, "Alchemical Crucible");
        builder.add(ModBlocks.DRYING_TABLE, "Drying Table");
        builder.add(ModBlocks.RESEARCH_TABLE, "Research Table");
        builder.add(ModBlocks.NUMENOLOGISTS_WORKBENCH, "Artifactory");
        builder.add(ModBlocks.MAGNETITE_SOIL, "Magnetite Soil");
        builder.add(ModBlocks.MAGNETITE_ROCK, "Magnetite Rock");
        builder.add(ModBlocks.GRAVITIN, "Gravitin");
        builder.add(ModBlocks.COMPRESSED_ROCK, "Compressed Rock");
        builder.add(ModBlocks.NUMEN_SMELTERY, "Numen Smeltery");
        builder.add(ModBlocks.NUMEN_STEEL_BLOCK, "Numen Steel Block");
        builder.add(ModBlocks.NUMEN_GLASS, "Numen Glass");
        builder.add(ModBlocks.CANVAS_BED, "Canvas Bed");
        builder.add(ModBlocks.RUNIC_TABLE, "Runic Table");
        builder.add(ModBlocks.DISTILLATION_STILL, "Distillation Still");
        builder.add(ModBlocks.COOLING_COIL, "Cooling Coil");
        builder.add(ModBlocks.ALCHEMICAL_PIPE, "Distillation Tube");
        builder.add(ModBlocks.DRAIN_TAP, "Drain Tap");
        builder.add(ModBlocks.HEATING_STATION, "Heating Station");
        builder.add(ModBlocks.PRESS_DRIVE, "Press Drive");
        builder.add(ModBlocks.PRESS_PLATFORM, "Press Platform");
        builder.add(ModBlocks.FERMENTATION_BARREL, "Fermentation Barrel");
        builder.add(ModBlocks.MAGNETIC_MIXER, "Magnetic Mixer");

        // ==========================================
        // BLOCKS: WOOD (NUMEN, UMBRA, LUMEN)
        // ==========================================
        builder.add(ModBlocks.NUMEN_LOG, "Numen Log");
        builder.add(ModBlocks.NUMEN_RESIN_LOG, "Numen Resin Log");
        builder.add(ModBlocks.STRIPPED_NUMEN_LOG, "Stripped Numen Log");
        builder.add(ModBlocks.NUMEN_PLANKS, "Numen Planks");
        builder.add(ModBlocks.NUMEN_SAPLING, "Numen Sapling");
        builder.add(ModBlocks.NUMEN_LEAVES, "Numen Leaves");
        builder.add(ModBlocks.NUMEN_SLAB, "Numen Slab");
        builder.add(ModBlocks.NUMEN_STAIRS, "Numen Stairs");
        builder.add(ModBlocks.NUMEN_FENCE, "Numen Fence");
        builder.add(ModBlocks.NUMEN_FENCE_GATE, "Numen Fence Gate");
        builder.add("block.numenology.numen_door", "Numen Door");
        builder.add("item.numenology.numen_boat", "Numen Boat");

        builder.add(ModBlocks.UMBRA_LOG, "Umbra Log");
        builder.add(ModBlocks.UMBRA_RESIN_LOG, "Umbra Resin Log");
        builder.add(ModBlocks.STRIPPED_UMBRA_LOG, "Stripped Umbra Log");
        builder.add(ModBlocks.UMBRA_PLANKS, "Umbra Planks");
        builder.add(ModBlocks.UMBRA_SAPLING, "Umbra Sapling");
        builder.add(ModBlocks.UMBRA_LEAVES, "Umbra Leaves");
        builder.add(ModBlocks.UMBRA_SLAB, "Umbra Slab");
        builder.add(ModBlocks.UMBRA_STAIRS, "Umbra Stairs");
        builder.add(ModBlocks.UMBRA_FENCE, "Umbra Fence");
        builder.add(ModBlocks.UMBRA_FENCE_GATE, "Umbra Fence Gate");
        builder.add("block.numenology.umbra_door", "Umbra Door");
        builder.add("item.numenology.umbra_boat", "Umbra Boat");

        builder.add(ModBlocks.LUMEN_LOG, "Lumen Log");
        builder.add(ModBlocks.LUMEN_RESIN_LOG, "Lumen Resin Log");
        builder.add(ModBlocks.STRIPPED_LUMEN_LOG, "Stripped Lumen Log");
        builder.add(ModBlocks.LUMEN_PLANKS, "Lumen Planks");
        builder.add(ModBlocks.LUMEN_SAPLING, "Lumen Sapling");
        builder.add(ModBlocks.LUMEN_LEAVES, "Lumen Leaves");
        builder.add(ModBlocks.LUMEN_SLAB, "Lumen Slab");
        builder.add(ModBlocks.LUMEN_STAIRS, "Lumen Stairs");
        builder.add(ModBlocks.LUMEN_FENCE, "Lumen Fence");
        builder.add(ModBlocks.LUMEN_FENCE_GATE, "Lumen Fence Gate");
        builder.add("block.numenology.lumen_door", "Lumen Door");
        builder.add("item.numenology.lumen_boat", "Lumen Boat");

        // ==========================================
        // BLOCKS: HEMATITE, NUMEN STONE & BRICKS
        // ==========================================
        builder.add(ModBlocks.HEMATITE_BLOCK, "Hematite");
        builder.add(ModBlocks.HEMATITE_SLAB, "Hematite Slab");
        builder.add(ModBlocks.HEMATITE_STAIRS, "Hematite Stairs");
        builder.add(ModBlocks.HEMATITE_BRICKS, "Hematite Bricks");
        builder.add(ModBlocks.HEMATITE_BRICK_SLAB, "Hematite Brick Slab");
        builder.add(ModBlocks.HEMATITE_BRICK_STAIRS, "Hematite Brick Stairs");
        builder.add(ModBlocks.HEMATITE_BRICK_WALL, "Hematite Brick Wall");
        builder.add(ModBlocks.HEMATITE_WALL, "Hematite Wall");

        builder.add(ModBlocks.NUMEN_STONE, "Numen Stone");
        builder.add(ModBlocks.NUMEN_STONE_SLAB, "Numen Stone Slab");
        builder.add(ModBlocks.NUMEN_STONE_STAIRS, "Numen Stone Stairs");
        builder.add(ModBlocks.NUMEN_BRICKS, "Numen Bricks");
        builder.add(ModBlocks.NUMEN_BRICK_SLAB, "Numen Brick Slab");
        builder.add(ModBlocks.NUMEN_BRICK_STAIRS, "Numen Brick Stairs");
        builder.add("block.numenology.runic_numen_bricks", "Runic Numen Bricks");
        builder.add(ModBlocks.NUMEN_BRICK_WALL, "Numen Brick Wall");
        builder.add(ModBlocks.NUMEN_STONE_WALL, "Numen Stone Wall");

        builder.add("block.numenology.turquoise_bush", "Turquoise Bush");

        // ==========================================
        // ITEMS: MATERIALS, STEEL & METALLURGY
        // ==========================================
        builder.add(ModItems.NUMEN_ACCUMULATOR, "Numen Accumulator");
        builder.add(ModItems.NUMEN_RESIN, "Numen Resin");
        builder.add(ModItems.UMBRA_RESIN, "Umbra Resin");
        builder.add(ModItems.LUMEN_RESIN, "Lumen Resin");
        builder.add(ModItems.NUMEN_RESIN_SOLUTION, "Numen Resin Solution");
        builder.add(ModItems.UMBRA_RESIN_SOLUTION, "Umbra Resin Solution");
        builder.add(ModItems.LUMEN_RESIN_SOLUTION, "Lumen Resin Solution");
        builder.add(ModItems.AURAMORESIN, "Auramoresin");
        builder.add(ModItems.GRAVITIN_COMPOSITE, "Gravitin Composite");
        builder.add(ModItems.SLAG, "Slag");
        builder.add(ModItems.IMBUED_LEATHER, "Imbued Leather");
        builder.add(ModItems.NUMEN_FABRIC, "Numen Fabric");
        builder.add(ModItems.CANVAS_FABRIC, "Canvas Fabric");
        builder.add(ModItems.NUMEN_STEEL_INGOT, "Numen Steel Ingot");
        builder.add(ModItems.HARDENED_IRON_INGOT, "Hardened Iron Ingot");
        builder.add(ModItems.SUPERCONDUCTOR, "Superconductor");
        builder.add(ModItems.SUPERCONDUCTOR_PLATE, "Superconductor Plate");
        builder.add(ModItems.SUPERCONDUCTOR_TUBE, "Superconductor Tube");
        builder.add(ModItems.LAMELLAR_PLATE, "Lamellar Plate");
        builder.add(ModItems.MAGNETITE_CHUNK, "Magnetite Chunk");
        builder.add(ModItems.MAGNETITE_PLATE, "Magnetite Plate");
        builder.add(ModItems.MAGNETITE_SPHERE, "Magnetite Sphere");
        builder.add(ModItems.GRAVITIN_PARTICLE, "Gravitin Particle");
        builder.add(ModItems.COPPER_PLATE, "Copper Plate");
        builder.add(ModItems.COPPER_TUBE, "Copper Tube");
        builder.add(ModItems.IRON_PLATE, "Iron Plate");
        builder.add(ModItems.COPPER_TANK, "Copper Tank");
        builder.add(ModItems.IRON_LINING, "Iron Lining");
        builder.add(ModItems.RADIATOR_BACKPACK, "Radiator Backpack");
        builder.add("tooltip.numenology.radiator_backpack.water", "Water: %s / %s mB");
        builder.add("tooltip.numenology.radiator_backpack.desc", "Absorbs extreme heat and extinguishes open flames by evaporating water.");
        builder.add("tooltip.numenology.radiator_backpack.how_to_refill", "Right-click a water source or cauldron to refill");
        builder.add(ModItems.NUMEN_NODE_CORE, "Numen Node Core");
        builder.add("item.numenology.numen_item_group", "Numenology Icon");

        builder.add(ModItems.HEMATITE_PRESS_HEAD, "Hematite Press Head");
        builder.add(ModItems.IRON_PRESS_HEAD, "Iron Press Head");
        builder.add(ModItems.NUMEN_PRESS_HEAD, "Numen Press Head");
        builder.add(ModItems.PLATE_MOLD, "Press Mold (Plate)");
        builder.add(ModItems.TUBE_MOLD, "Press Mold (Tube)");

        // ==========================================
        // ITEMS: CONTAINERS & ALCHEMICAL FLUIDS
        // ==========================================
        builder.add(ModItems.CLAY_JUG, "Clay Jug");
        builder.add(ModItems.GLASS_FLASK, "Glass Flask");
        builder.add(ModItems.GLASS_VIAL, "Glass Vial");
        builder.add(ModItems.GLASS_BUEX, "Glass Buex");

        builder.add("item.numenology.apple_juice_jug", "Apple Juice Jug");
        builder.add("item.numenology.apple_mash_jug", "Apple Mash Jug");
        builder.add("item.numenology.apple_ether_flask", "Apple Ether Flask");
        builder.add("item.numenology.apple_alcohol_flask", "Apple Alcohol Flask");
        builder.add("item.numenology.apple_oil_flask", "Apple Oil Flask");

        builder.add(ModItems.FRUIT_JUICE_JUG, "Fruit Juice Jug");
        builder.add(ModItems.FRUIT_MASH_JUG, "Fruit Mash Jug");
        builder.add(ModItems.FRUIT_ETHER_FLASK, "Fruit Ether Flask");
        builder.add(ModItems.FRUIT_ALCOHOL_FLASK, "Fruit Alcohol Flask");
        builder.add(ModItems.FRUIT_OIL_FLASK, "Fruit Oil Flask");

        builder.add(ModItems.FIELD_NECTAR_JUG, "Field Nectar Jug");
        builder.add(ModItems.FIELD_MASH_JUG, "Field Mash Jug");
        builder.add(ModItems.FIELD_ETHER_FLASK, "Field Ether Flask");
        builder.add(ModItems.FIELD_ALCOHOL_FLASK, "Field Alcohol Flask");
        builder.add(ModItems.FIELD_OIL_FLASK, "Field Oil Flask");

        builder.add(ModItems.TURQUOISE_JUICE_JUG, "Turquoise Juice Jug");
        builder.add(ModItems.TURQUOISE_MASH_JUG, "Turquoise Mash Jug");
        builder.add(ModItems.TURQUOISE_ETHER_FLASK, "Turquoise Ether Flask");
        builder.add(ModItems.TURQUOISE_ALCOHOL_FLASK, "Turquoise Alcohol Flask");
        builder.add(ModItems.TURQUOISE_OIL_FLASK, "Turquoise Oil Flask");
        builder.add(ModItems.TURQUOISE_BREW, "Turquoise Brew");

        builder.add(ModItems.LIVING_SPARK_TINCTURE, "Living Spark Tincture");
        builder.add(ModItems.OWLS_GAZE_TINCTURE, "Owl's Gaze Tincture");
        builder.add(ModItems.NUMBNESS_POISON, "Numbness Poison");
        builder.add(ModItems.CLOUDED_GAZE_POISON, "Clouded Gaze Poison");
        builder.add(ModItems.RADIANT_MEADOWS_OIL, "Radiant Meadows Oil");
        builder.add(ModItems.BANE_OF_ARTHROPODS_OIL, "Bane of Arthropods Oil");

        // ==========================================
        // POISON TOOLTIPS & STATUSES
        // ==========================================
        builder.add("tooltip.numenology.poisoned", "▪ Coated: %s (%s charges)");
        builder.add("poison.numenology.numbness", "Numbness");
        builder.add("poison.numenology.clouded_gaze", "Clouded Gaze");

        // ==========================================
        // ORE RESONATOR & EFFECTS
        // ==========================================
        builder.add("effect.numenology.concussion", "Concussion");
        builder.add("effect.numenology.numbness", "Numbness");
        // Short names: full "Magnetic Anomaly" does not fit the status effect tooltip.
        builder.add("effect.numenology.magnetic_anomaly_i", "Magnetism I");
        builder.add("effect.numenology.magnetic_anomaly_ii", "Magnetism II");
        builder.add("effect.numenology.magnetic_anomaly_iii", "Magnetism III");
        builder.add("effect.numenology.graviton_i", "Graviton I");
        builder.add("effect.numenology.graviton_ii", "Graviton II");
        builder.add("effect.numenology.graviton_iii", "Graviton III");
        builder.add("message.numenology.resonator.uncalibrated", "The resonator is not calibrated to an ore frequency!");
        builder.add("message.numenology.resonator.overload", "Acoustic overload! The reflected wave struck you!");
        builder.add("message.numenology.resonator.calibrated", "Frequency tuned to: %s");
        builder.add("message.numenology.resonator.need_sample", "Hold a rock or ore sample in your off hand to tune");
        builder.add("message.numenology.resonator.invalid_sample", "The sample must be a rock or ore block!");
        builder.add("tooltip.numenology.resonator.tuned", "Frequency: %s");
        builder.add("tooltip.numenology.resonator.empty", "Not tuned");
        builder.add("tooltip.numenology.resonator.unknown", "Unknown frequency");
        builder.add("tooltip.numenology.resonator.how_to_calibrate", "Right-click a note block with a sample in your off hand to calibrate");

        // ==========================================
        // ITEMS: TOOLS, INSTRUMENTS & WEAPONS
        // ==========================================
        builder.add("item.numenology.numenometer", "Numenometer");
        builder.add(ModItems.FOCUSING_LENS, "Focusing Lens");
        builder.add("item.numenology.monocular", "Monocular");
        builder.add(ModItems.FOCUSING_GAUNTLET, "Focusing Gauntlet");
        builder.add("item.numenology.scriber_tools", "Scriber's Tools");
        builder.add("item.numenology.numen_codex", "Numen Codex");
        builder.add("item.numenology.research_note", "Researcher's Note");
        builder.add("item.numenology.research_note.named", "Note: %s");
        builder.add("item.numenology.research_note.named_page", "Note: %s — %s");
        builder.add("tooltip.numenology.research_note.draft", "Rough field entry");
        builder.add("tooltip.numenology.research_note.copy", "Copy of a research");
        builder.add("tooltip.numenology.research_note.page", "An addition to a research");
        builder.add("tooltip.numenology.research_note.loot", "Found in ancient ruins");
        builder.add(ModItems.NUMEN_PICKAXE, "Numen Steel Pickaxe");
        builder.add(ModItems.NUMEN_SHOVEL, "Numen Steel Shovel");
        builder.add(ModItems.NUMEN_AXE, "Numen Steel Axe");
        builder.add(ModItems.NUMEN_HOE, "Numen Steel Hoe");
        builder.add(ModItems.JEWELERY_CHISEL, "Chisel");
        builder.add(ModItems.JEWELERY_PLIERS, "Jewelry Pliers");
        builder.add(ModItems.JEWELERY_HAMMER, "Jewelry Hammer");
        builder.add(ModItems.JEWELERY_TOOLS, "Jewelry Tools");
        builder.add(ModItems.CUTTING_TOOLS, "Cutting Tools");
        builder.add(ModItems.NUMEN_SWORD, "Numen Steel Sword");
        builder.add(ModItems.ORE_RESONATOR, "Ore Resonator");
        builder.add(ModItems.ICE_AXE, "Ice Axe");
        builder.add("tooltip.numenology.ice_axe.climbing", "In off hand + Shift + Right-click: pull yourself up a sheer wall");

        // ==========================================
        // ITEMS: ARMOR
        // ==========================================
        builder.add(ModItems.NUMEN_STEEL_HELMET, "Numen Steel Helmet");
        builder.add(ModItems.NUMEN_STEEL_CHESTPLATE, "Numen Steel Chestplate");
        builder.add(ModItems.NUMEN_STEEL_LEGGINGS, "Numen Steel Leggings");
        builder.add(ModItems.NUMEN_STEEL_BOOTS, "Numen Steel Boots");
        builder.add(ModItems.LAMELLAR_HELMET, "Lamellar Helmet");
        builder.add(ModItems.LAMELLAR_CHESTPLATE, "Lamellar Chestplate");
        builder.add(ModItems.LAMELLAR_LEGGINGS, "Lamellar Leggings");
        builder.add(ModItems.LAMELLAR_BOOTS, "Lamellar Boots");
        builder.add("item.numenology.leather_lining", "Leather Lining");
        builder.add("trinkets.slot.chest.lining", "Lining");
        builder.add("trinkets.tooltip.slots.chest.lining", "Inner armor layer slot");

        // ==========================================
        // ITEMS: FOOD & BAGS
        // ==========================================
        builder.add(ModItems.TURQUOISE_BERRIES, "Turquoise Berries");
        builder.add(ModItems.JAM_JAR, "Jam Jar");
        builder.add(ModItems.TURQUOISE_JAM, "Turquoise Jam");
        builder.add(ModItems.BERRIES_JAM, "Berry Jam");
        builder.add(ModItems.JAM_SANDWICH, "Jam Sandwich");
        builder.add(ModItems.TURQUOISE_JAM_SANDWICH, "Turquoise Jam Sandwich");

        builder.add(ModItems.GARDEN_BAG, "Garden Bag");
        builder.add("item.numenology.garden_bag.full", "Contains: Turquoise Bush");
        builder.add("item.numenology.garden_bag.empty", "Empty");
        builder.add("item.numenology.duffel_bag", "Duffel Bag");

        // ==========================================
        // ASPECTS
        // ==========================================
        // Единица наполненности — плеро (Pl).
        builder.add("aspect.numenology.numen", "Numen");
        builder.add("aspect.numenology.umbra", "Umbra");
        builder.add("aspect.numenology.lumen", "Lumen");
        builder.add("aspect.numenology.potentia", "Kinesis");
        builder.add("aspect.numenology.mecha", "Mecha");
        builder.add("aspect.numenology.antiquus", "Relic");
        builder.add("aspect.numenology.vita", "Vita");
        builder.add("aspect.numenology.infungum", "Infungum");

        // ==========================================
        // CODEX: RESEARCH CIRCLES
        // ==========================================
        builder.add("research.numenology.category.circle_0", "Research Circle 0 - Natural Science");
        builder.add("research.numenology.category.circle_0.home", "A circle not included in the general list of research. This circle already existed when I found this book on the shelf; it is dedicated to the basics and survival in this world.");

        builder.add("research.numenology.category.circle_1", "Research Circle I - Fundamentals");
        builder.add("research.numenology.category.circle_1.home", "The first research circle is dedicated to a basic introduction to the power of Numen. Here I have recorded my first observations of how this energy exists and affects the world.");

        builder.add("research.numenology.category.circle_2", "Research Circle II - Alchemy");
        builder.add("research.numenology.category.circle_2.home", "The second circle will unveil the secrets of deeper interaction. True alchemy and transmutation of a higher order begin here, requiring stable catalysts.");

        builder.add("research.numenology.category.circle_3", "Research Circle III - Artifactoring");
        builder.add("research.numenology.category.circle_3.home", "The third research circle is Artifactoring. Metallurgy is its root: here I have written down how Numen energy interacts with and transforms materials under the influence of heat and catalysts. Two words: magical metallurgy.");

        // ==========================================
        // CODEX: CIRCLE 0 — NATURAL SCIENCE
        // ==========================================
        builder.add("research.numenology.natural_science.title", "Studies and Experiments");
        builder.add("research.numenology.natural_science.page1", "If you are reading this, my work was not in vain. For years I gazed upon the stars and understood: on a cosmic scale, the world is permeated by a force. An invisible galactic energy. I named it Numen. My first experiments with it were terrifying.");
        builder.add("research.numenology.natural_science.page2", "Alas, circumstances forced me to flee. I was unable to preserve my later discoveries — the valuable scrolls were burned, and my mind is clouded. But on these first pages I left the foundation. Fragments of simple observations of nature.");
        builder.add("research.numenology.natural_science.page3", "Let this natural science be your shield before you delve into true magic. The path will be long. To organize your thoughts and record your discoveries, you will need a Writing Desk. Its blueprint I have left below.");

        // ==========================================
        // CODEX: CIRCLE I — FUNDAMENTALS
        // ==========================================
        builder.add("research.numenology.first_contact_numen.title", "First Contact");
        builder.add("research.numenology.first_contact_numen.page1", "Holding this book in my hands, I finally dare to put into words what has troubled me these past days. The world around us is far more complex than it appears.");
        builder.add("research.numenology.first_contact_numen.page2", "I can clearly sense the presence of some invisible, supernatural force literally permeating the space around me.\nThis is not ordinary redstone, nor simply \"power\" for mechanisms in the conventional sense.");
        builder.add("research.numenology.first_contact_numen.page3", "This energy is tangible. Moreover, deep underground, within the stone and deepslate layers, it somehow crystallizes, forming something like a solid, dense resin. But what is strange... not all materials react to it.");
        builder.add("research.numenology.first_contact_numen.page4", "Some materials behave as though this force does not exist at all. They are completely inert, as if they isolate or repel its physical manifestation. I need to understand why.");

        builder.add("research.numenology.hematite_processing.title", "A New Material");
        builder.add("research.numenology.hematite_processing.page1", "While studying the properties of common deepslate combined with iron, I discovered a remarkable effect. Compressing them together on a crafting table yields a new material — Hematite.");
        builder.add("research.numenology.hematite_processing.page2", "This material shows a high degree of inertness toward Numen. For now it makes an excellent base for bricks, but its properties may prove useful in the future.");

        builder.add("research.numenology.crucible_basics.title", "First Steps of Alchemy");
        builder.add("research.numenology.crucible_basics.page1", "Having studied the structure of Hematite, I realized that its unique density is the key to taming Numen. Ordinary vessels cannot withstand the energy, but a hematite crucible can fully isolate the environment within.");
        builder.add("research.numenology.crucible_basics.page2", "Such perfect isolation makes it indispensable for delicate processes. My calculations show that this structure can withstand the temperature and pressure of Numen Resin, allowing it to be safely melted for alchemical purposes.");
        builder.add("research.numenology.crucible_basics.recipe_text", "Assembling the crucible requires hematite slabs and iron bands to hold the shape together. It must be placed over a fire to operate.");

        builder.add("research.numenology.numen_transmutation_tier1.title", "First Transmutation");
        builder.add("research.numenology.transmutation_tier1.page1", "The first experiment ended in failure — the material turned into useless slag. However, this failure led to a discovery: some materials react with Numen, altering their properties.");
        builder.add("research.numenology.transmutation_craft.page1", "My first attempt made one thing clear: you cannot throw just anything into the cauldron, or the material will simply turn to slag.");
        builder.add("research.numenology.transmutation_craft.page2", "When wool is submerged in the solution, the result is a material resembling magical fabric.");
        builder.add("research.numenology.transmutation_craft.page3", "Soaking leather in the solution, I noticed that the treated hide becomes stronger and more pliable.");
        builder.add("research.numenology.transmutation_craft.page4", "When stone is boiled in the solution, its properties change the most dramatically — it begins to pulse from within.");

        builder.add("research.numenology.heated_forge.title", "The Heated Forge");
        builder.add("research.numenology.heated_forge.page1", "Numen bricks turned out to be excellent energy conductors. If the energy is directed through a closed circuit within the forge, the melting temperature will exceed any known limit. This will allow metals and minerals to be alloyed with Numen resin,");
        builder.add("research.numenology.heated_forge.page2", "opening the path to entirely new materials. It is time to prepare a blueprint.");
        builder.add("research.numenology.heated_forge.page3", "This smeltery will require a special controller\ninto which I will load\nthe ingredients.");

        builder.add("research.numenology.molten_steel.title", "Molten Steel");
        builder.add("research.numenology.molten_steel.page1", "Having assembled the smeltery, I realized something astonishing: it requires no conventional fuel. The structure is powered by the pure energy of Numen that permeates this world, even though I cannot yet see it.");
        builder.add("research.numenology.molten_steel.page2", "The power of this invisible field allows metals and minerals to be melted together with the resin, granting the resulting alloys unique properties.");
        builder.add("craft.numenology.molten_steel.page1", "My first stable alloy! Magically infused iron, which I shall call Numen Steel.");
        builder.add("craft.numenology.molten_steel.page2", "An attempt to alloy copper with the resin produced a superconductor alloy.");
        builder.add("craft.numenology.molten_steel.page3", "The experiment with sand was a success, resulting in beautiful glass with focusing properties.");

        builder.add("research.numenology.research_tools.title", "Research Instruments");
        builder.add("research.numenology.research_tools.page1", "Obtaining Numen steel and glass with special properties opens incredible possibilities before me. Their combination will allow me to craft entirely new instruments.");
        builder.add("research.numenology.research_tools.page2", "These instruments will let me detect and measure the very invisible energy flows that permeate everything around us. The time has come to make the hidden visible.");
        builder.add("research.numenology.research_tools.lens_craft", "Focusing Lens — a basic optical element for future instruments.");
        builder.add("research.numenology.research_tools.numenometer_craft", "Numenometer — a crucial device for locating and analyzing Numen nodes in the surrounding world.");
        builder.add("research.numenology.research_tools.monocular_craft", "Monocular — allows visual observation of energy field boundaries from a distance.");
        builder.add("research.numenology.research_tools.gauntlet_craft", "Focusing Gauntlet — the first step toward directly manipulating and controlling energy.");
        builder.add("research.numenology.research_tools.ore_resonator", "My research will require many resources, so I invented a new tool for finding them — the Ore Resonator.");
        builder.add("research.numenology.research_tools.ore_resonator_page2", "To tune it, I will need a Note Block and the resource I am looking for, so that I can capture its resonant note");

        builder.add("research.numenology.nodes_and_aspects.title", "Nodes and Aspects");
        builder.add("research.numenology.nodes_and_aspects.desc", "Numen energy concentrates in special locations. These nodes vary in nature and influence the world around them.");

        builder.add("research.numenology.force_unleashed.title", "Untamed Force");
        builder.add("research.numenology.force_unleashed.desc", "Numen does not obey — it flows, depletes, and replenishes. To harness it, one must first understand its nature.");

        builder.add("research.numenology.magic_flora.title", "Magical Flora");
        builder.add("research.numenology.magic_flora.page_1", "The nature surrounding us holds far more secrets than it first appears. As I stripped the bark from this unusual tree, I felt a strange tingling at my fingertips.");
        builder.add("research.numenology.magic_flora.page_2", "This discovery proves that special magical trees and plants exist in this world. They have adapted to various biomes and developed unique properties that clearly depend on the currents of background energy.");
        builder.add("research.numenology.flora.numen_tree.desc", "Numen Tree — A magical tree suffused with Numen energy. It seems to directly influence the energetic flows of the world.");
        builder.add("research.numenology.flora.turquoise_bush.desc", "Turquoise Bush — A shrub that grows only near Numen trees. Its energy-filled fruits possess pronounced regenerative properties.");
        builder.add("research.numenology.flora.umbra_tree.desc", "Umbra Tree — A massive, awe-inspiring tree. It appears to actively absorb and filter the surrounding energy of the world.");
        builder.add("research.numenology.flora.lumen_tree.desc", "Lumen Tree — A bright and warm tree. The warmth radiating from it suggests it has a beneficial effect on the energy field around it.");

        // ==========================================
        // NODE TITLES AND DESCRIPTIONS (TOOLTIPS)
        // ==========================================
        builder.add("research.numenology.mechanical_pressing.title", "Mechanical Pressing");
        builder.add("research.numenology.mechanical_pressing.desc", "Primary extraction through mechanical pressure.");
        builder.add("research.numenology.mechanical_pressing.page1", "Not every secret of nature can be coaxed out by fire or blade. Some plants and fibers require only clean, even pressure. While pondering the problem, I turned my attention to the design of the piston.");
        builder.add("research.numenology.mechanical_pressing.page2", "Its pushing force proved the ideal solution. Mounting the mechanism over a sturdy support, I built a press for extracting juices and stamping.");
        builder.add("research.numenology.mechanical_pressing.page3", "For it to work I will need a counterpart for mounting molds and squeezing juices and nectars; a press platform will do perfectly.");
        builder.add("research.numenology.mechanical_pressing.page4", "For basic work with soft materials and crops, a hematite press head will do — rough and brittle, but cheap.");
        builder.add("research.numenology.mechanical_pressing.page5", "The next level of processing is iron, hard enough to handle most materials with high durability.");
        builder.add("research.numenology.mechanical_pressing.page6", "These tasks will require press molds; ordinary iron will not do — it is too soft and must be hardened in a furnace.");
        builder.add("research.numenology.mechanical_pressing.page7", "The first and main mold is the Plate Mold, with which I will flatten materials.");
        builder.add("research.numenology.mechanical_pressing.page8", "I will also need tubes for most of my inventions, for which I developed the Tube Mold.");
        builder.add("research.numenology.mechanical_pressing.page9", "For the first basic plate I chose iron; its hard properties will serve me well, for example in protection.");
        builder.add("research.numenology.mechanical_pressing.page10", "In the future, for alchemy and drinks I will need juice; fruit yields Fruit Juice.");
        builder.add("research.numenology.mechanical_pressing.page11", "Vegetables, root crops and grains yield starchy Field Nectar when pressed.");
        builder.add("research.numenology.mechanical_pressing.page12", "Rare Turquoise Berries press entirely into bright turquoise juice.");

        builder.add("research.numenology.defensive_equipment.title", "Defensive Equipment");
        builder.add("research.numenology.defensive_equipment.desc", "Crafting protective gear from processed metal.");
        builder.add("research.numenology.defensive_equipment.page1", "In my research and adventures I need reliable and varied equipment; in this section I have gathered the starting gear of an explorer.");
        builder.add("research.numenology.defensive_equipment.page2", "For exploring hot places, a heat distributor would come in handy, so I came up with the \"Radiator Backpack\",");
        builder.add("research.numenology.defensive_equipment.page3", "which will circulate water through its system to draw heat away from me, but it will still have to be refilled with water.");
        builder.add("research.numenology.defensive_equipment.page4", "To craft the heat-distributing backpack I will need a tank; a barrel clad in copper will do.");
        builder.add("research.numenology.defensive_equipment.page5", "Copper Plate");
        builder.add("research.numenology.defensive_equipment.page6", "Copper Tube");
        builder.add("research.numenology.defensive_equipment.page7", "I noticed that my protection is sometimes lacking, so I decided to make a defensive lining that I can install under my main armor.");

        builder.add("research.numenology.miraculous_cooking.title", "Miraculous Cooking");
        builder.add("research.numenology.miraculous_cooking.desc", "Infusing food and brews with magical energy.");
        builder.add("research.numenology.miraculous_cooking.page1", "Not all food merely fills the belly. Dishes imbued with Numen's power give that power to the body: they restore satiety, sharpen the eye, and close wounds. They can be made from various fruits, and each dish strengthens a traveller in its own way.");
        builder.add("research.numenology.miraculous_cooking.page2", "\"Turquoise Jam\" — a thick sweetness of turquoise berries. The light of the berries lingers in the blood: it sharpens sight in the dark and closes wounds.");
        builder.add("research.numenology.miraculous_cooking.page3", "\"Turquoise Jam Sandwich\" — four slices from one jar. The berries' light fades sooner, but it is a hearty meal on the road.");
        builder.add("research.numenology.miraculous_cooking.berries_jam.title", "Berry Jam");
        builder.add("research.numenology.miraculous_cooking.berries_jam.page1", "Sweet berries by the roadside stirred a forgotten memory: jam is not made from turquoise alone. Common berries, sugar and a jar yield a thick sweetness that keeps well on the road.");
        builder.add("research.numenology.miraculous_cooking.berries_jam.page2", "\"Berry Jam\" — a simple provision for a long journey. Sugar keeps the berries from spoiling, and the jar holds them until the right hour.");

        builder.add("research.numenology.intoxicating_aroma.title", "Intoxicating Aroma");
        builder.add("research.numenology.intoxicating_aroma.desc", "Natural barrel fermentation process.");
        builder.add("research.numenology.intoxicating_aroma.page1", "Juices from the press cloud and turn sharp-smelling in clay vessels. This is not spoilage but fermentation: yeast on the clay walls consumes sugar. To control the process, I built a fermentation barrel.");
        builder.add("research.numenology.intoxicating_aroma.page2", "Three juices — three mashes. Catalysts speed fermentation or alter properties; sugar and resin are only the first.");

        builder.add("research.numenology.fractional_distillation.title", "Fractional Distillation");
        builder.add("research.numenology.fractional_distillation.desc", "Separating mash into ethers, alcohols, and oils.");
        builder.add("research.numenology.fractional_distillation.page1", "Mash from the barrel is only the beginning. When heated, it separates into three fractions: light ethers rise first, then alcohol, while heavy fusel oils remain in the still. Separated, they give me pure substances for further work.");
        builder.add("research.numenology.fractional_distillation.page2", "The station grows from the bottom up: a heater, the still with mash, a tube to the coil, and the drain tap.");
        builder.add("research.numenology.fractional_distillation.page3", "The heart of the station is its heat: a gentle flame carries off ethers, moderate heat raises alcohol, a fierce fire drives out fusel oils. Heat decides what separates next.");
        builder.add("research.numenology.fractional_distillation.page4", "Mash is poured into the still: fruit, field, or turquoise. A single batch conceals all three fractions. Looking inside, I can always see what remains.");
        builder.add("research.numenology.fractional_distillation.page5", "Cools the vapour rising from the still and turns it back into liquid. Without the coil, hot vapour would simply escape into the air.");
        builder.add("research.numenology.fractional_distillation.page6", "The last link in the chain. With a flask, the tap releases the fraction. It searches for the still through the tubes behind it — the chain must stay unbroken.");
        builder.add("research.numenology.fractional_distillation.page7", "Connects the still, coil, and tap, automatically adapting to neighbouring parts. A break in the chain stops the distillation.");
        builder.add("research.numenology.fractional_distillation.page8", "Heat divides the mash into three fractions: ethers, alcohol, and fusel oils. By changing the temperature, I choose which one to drain next.");
        builder.add("research.numenology.fractional_distillation.page9", "The vessel for finished fractions. Without a Glass Flask, the tap will not release a single drop. Crafted from Numen Glass.");

        builder.add("research.numenology.magnetic_synthesis.title", "Magnetic Synthesis");
        builder.add("research.numenology.magnetic_synthesis.desc", "Contactless blending of distillates.");
        builder.add("research.numenology.magnetic_synthesis.page1", "Distillation gave me pure ethers, alcohols, and oils, but apart they are only blanks. Magnetic synthesis binds them with reagents: the device's field suspends the liquids, and they react without fire or vessel. Thus are aromas and poisons born.");
        builder.add("research.numenology.magnetic_synthesis.page2", "The Mixer holds two liquids in an invisible field and merges them without touch. It needs Numen energy from the chunk and a focusing gauntlet.");
        builder.add("research.numenology.magnetic_synthesis.page3", "An ether, alcohol, or oil is poured into the mixer's flask as a base, with a reagent placed beside it. Wearing the gauntlet, I start the field: the liquids begin to spin and in moments merge into a finished brew. The result is taken with a flask or vial, depending on what it is.");
        builder.add("research.numenology.magnetic_synthesis.page4", "\"Bane of Arthropods\" — a pungent aroma that drives spiders away. A single drop clears the area for several minutes.");
        builder.add("research.numenology.magnetic_synthesis.page5", "\"Radiant Meadows\" — the warm scent of a flowering meadow. Cattle and bees flock to it from all around.");
        builder.add("research.numenology.magnetic_synthesis.page6", "\"Numbness\" — a heavy poison: muscles stiffen, steps slow, blows weaken. One drop on the blade freezes a foe.");
        builder.add("research.numenology.magnetic_synthesis.page7", "\"Clouded Gaze\" — a poison that draws a veil over the eyes: the victim goes blind, loses its target, and slowly withers away.");

        builder.add("research.numenology.lethal_drinks.title", "Lethal Drinks");
        builder.add("research.numenology.lethal_drinks.desc", "Concentrated combat extracts.");
        builder.add("research.numenology.lethal_drinks.page1", "The alcohol fraction is a base for drinks that draw power from reagents. A sip of tincture or brew briefly strengthens the body: quickens the step, sharpens the eye, closes wounds. They are drunk before battle and long journeys. The empty vial stays in hand.");
        builder.add("research.numenology.lethal_drinks.page2", "\"Turquoise Brew\" — a thick drink of turquoise juice. Numen resin quickens the step and the strike, and closes wounds.");
        builder.add("research.numenology.lethal_drinks.page3", "\"Living Spark\" — a tincture of fruit alcohol and redstone. The blood runs faster, and the step turns light.");
        builder.add("research.numenology.lethal_drinks.page4", "\"Owl's Gaze\" — a tincture with glowstone dust. The pupils widen, darkness recedes: I see at night like an owl.");
    }
}