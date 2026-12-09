package numenology.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import numenology.block.ModBlocks;
import numenology.item.ModItems;

public class ModRussianLanguageProvider extends FabricLanguageProvider {

    public ModRussianLanguageProvider(FabricDataOutput dataOutput) {
        super(dataOutput, "ru_ru");
    }

    @Override
    public void generateTranslations(TranslationBuilder builder) {
        // ==========================================
        // ИССЛЕДОВАНИЯ И ЗНАНИЯ
        // ==========================================
        builder.add("message.numenology.research.suspected", "Ты замечаешь странные свойства...");
        builder.add("message.numenology.research.missing_reqs", "Хмм... Чего-то не хватает для понимания");
        builder.add("message.numenology.research.completed", "Знание закреплено.");
        builder.add("message.numenology.research.forgotten", "Кажется, я забыл что-то важное...");
        builder.add("message.numenology.research.tools_empty", "Чернила в инструментах писаря закончились.");
        builder.add("message.numenology.research.note_created", "Записка готова.");
        builder.add("message.numenology.research.note_copied", "Копия исследования готова.");
        builder.add("message.numenology.research.note_no_paper", "Для записи нужна бумага.");
        builder.add("message.numenology.research.note_need_codex", "Без Нумен Кодекса записку некуда вписать.");
        builder.add("message.numenology.research.note_invalid", "Записка повреждена — ничего не разобрать.");
        builder.add("message.numenology.research.note_missing_base", "Кажется, чего-то не хватает...");
        builder.add("message.numenology.research.note_already_known", "Это знание уже вписано в Кодекс.");
        builder.add("message.numenology.research.note_learned", "Знание из записки вписано в Кодекс.");
        builder.add("message.numenology.research.note_page_learned", "В Кодексе появилась новая страница.");
        builder.add("message.numenology.research.page_suspected", "В записях мелькнуло что-то новое...");
        builder.add("message.numenology.research.debug_header", "=== Исследования (отладка) ===");
        builder.add("container.numenology.research_table", "Стол исследований");
        builder.add("container.numenology.numenologists_workbench", "Артефакторий");

        builder.add("message.numenology.reward.hematite_processing", "Теперь я понимаю, как работать с гематитом...");
        builder.add("message.numenology.reward.crucible_basics", "Теперь я могу создать тигель...");
        builder.add("message.numenology.reward.numen_transmutation_tier1", "Я начинаю понимать трансмутацию...");
        builder.add("message.numenology.reward.defensive_equipment", "Теперь я знаю, как собрать защитную экипировку...");
        builder.add("message.numenology.reward.natural_science", "Пора записывать наблюдения...");
        builder.add("message.numenology.reward.mechanical_pressing", "Теперь я могу собрать механический пресс...");
        builder.add("message.numenology.reward.first_contact_numen", "Нумен существует — и он отзывается...");
        builder.add("message.numenology.reward.magic_flora", "Деревья этого края пропитаны Нуменом...");
        builder.add("message.numenology.reward.heated_forge", "Теперь я знаю, как сложить плавильню...");
        builder.add("message.numenology.reward.molten_steel", "Жидкий металл слушается Нумена...");
        builder.add("message.numenology.reward.research_tools", "Теперь я могу собрать инструменты исследователя...");
        builder.add("message.numenology.reward.miraculous_cooking", "Кулинария — тоже алхимия...");
        builder.add("message.numenology.reward.intoxicating_aroma", "Брожение открывает новые грани...");
        builder.add("message.numenology.reward.fractional_distillation", "Теперь я умею разделять смеси на фракции...");
        builder.add("message.numenology.reward.magnetic_synthesis", "Магнитное поле сводит реагенты вместе...");
        builder.add("message.numenology.reward.lethal_drinks", "Теперь я умею готовить не только лекарства...");

        builder.add("command.numenology.research.completed", "Выполненные исследования: ");
        builder.add("command.numenology.research.suspected", "Подозрительные исследования: ");
        builder.add("command.numenology.research.pages_completed", "Изученные страницы: ");
        builder.add("command.numenology.research.pages_suspected", "Подозреваемые страницы: ");
        builder.add("command.numenology.research.granted", "Выдано: %s");
        builder.add("command.numenology.research.granted_page", "Выдана страница: %s");
        builder.add("command.numenology.research.granted_all", "Выдано исследований: %s");
        builder.add("command.numenology.research.unknown", "Неизвестный id: %s");
        builder.add("command.numenology.research.reset", "Прогресс исследований сброшен.");

        // ==========================================
        // ВКЛАДКИ ТВОРЧЕСКОГО РЕЖИМА
        // ==========================================
        builder.add("itemgroup.numenology", "Нуменология");
        builder.add("itemgroup.numenology_alchemy", "Нуменология: Алхимия");

        // ==========================================
        // СООБЩЕНИЯ И ОПОВЕЩЕНИЯ (ОБОРУДОВАНИЕ)
        // ==========================================
        builder.add("message.numenology.heating_station.changed.low", "§6[Нагреватель] §aУстановлен слабый нагрев");
        builder.add("message.numenology.heating_station.changed.medium", "§6[Нагреватель] §eУстановлен средний нагрев");
        builder.add("message.numenology.heating_station.changed.high", "§6[Нагреватель] §cУстановлен высокий нагрев!");
        builder.add("message.numenology.heating_station.current.low", "§6Текущий режим: §aСлабый нагрев");
        builder.add("message.numenology.heating_station.current.medium", "§6Текущий режим: §eСредний нагрев");
        builder.add("message.numenology.heating_station.current.high", "§6Текущий режим: §cВысокий нагрев");

        builder.add("message.numenology.distillation_still.filled", "§6[Куб] §a%s брага залита. Доступно 3 фракции.");
        builder.add("message.numenology.distillation_still.full", "§6[Куб] §cКуб ещё перерабатывает старое сырьё!");
        builder.add("message.numenology.distillation_still.empty", "§6[Куб] §cВнутри: Пусто");
        builder.add("message.numenology.distillation_still.info", "§6[Куб] §7Содержимое: §a%s §8[ %s %s %s §8]");

        builder.add("message.numenology.drain_tap.disconnected", "§c[Краник] §7Краник не подключён к алхимической системе.");
        builder.add("message.numenology.drain_tap.cold_still", "§b[Краник] §7Система подключена, но перегонный куб остыл.");
        builder.add("message.numenology.drain_tap.empty_still", "§6[Краник] §7Главная камера пуста. В кубе нет сырья для дистилляции.");
        builder.add("message.numenology.drain_tap.need_flask", "§6[Краник] §7Для сбора фракции нужна Стеклянная колба.");
        builder.add("message.numenology.drain_tap.already_drained", "§6[Краник] §cЭта фракция (%s) уже была полностью слита!");
        builder.add("message.numenology.drain_tap.flowing", "%s стекает в колбу...");

        builder.add("message.numenology.crucible.mixed_resin", "§6[Тигель] §cВ тигле уже другая смола — смешивать растворы нельзя.");
        builder.add("message.numenology.crucible.busy", "§6[Тигель] §cТигель не пуст — сначала освободите его.");

        builder.add("message.numenology.barrel_accelerated", "§aПроцесс брожения ускорен сахаром!");
        builder.add("message.numenology.barrel_already_boosted", "§cБрожение уже было ускорено или модифицировано!");
        builder.add("message.numenology.barrel_resin_added", "§bДобавлен усиливающий катализатор. Сусло насыщается Нуменом...");
        builder.add("message.numenology.barrel_need_vial", "§cДля сбора этого напитка требуется Стеклянный флакон!");
        builder.add("message.numenology.barrel_need_jug", "§cДля сбора браги требуется Глиняный кувшин!");

        builder.add("message.numenology.mixer_empty", "§cНедостаточно ингредиентов для реакции!");
        builder.add("message.numenology.need_gauntlet", "§cДля активации требуется Фокусировочная перчатка!");
        builder.add("message.numenology.mixer_invalid_recipe", "§cЭти компоненты не вступают в реакцию!");

        builder.add("numenology.hint.resonance_discovered", "§3§oВы чувствуете странный резонанс энергии в этом мире... Стоит изучить эту силу. Для этого необходимо создать §3§n§oинструменты писаря§r§3§o для записей и поискать соответствующие знания на старых §3§n§oкнижных полках§r");

        // ==========================================
        // НАЗВАНИЯ СЫРЬЯ И ФРАКЦИЙ
        // ==========================================
        builder.add("raw.numenology.apple", "Яблочная");
        builder.add("fraction.numenology.apple.head", "Яблочный эфир");
        builder.add("fraction.numenology.apple.body", "Яблочный спирт");
        builder.add("fraction.numenology.apple.tails", "Яблочное масло");

        builder.add("raw.numenology.wheat", "Пшеничная");
        builder.add("fraction.numenology.wheat.head", "Пшеничный первач");
        builder.add("fraction.numenology.wheat.body", "Пшеничный дистиллят");
        builder.add("fraction.numenology.wheat.tails", "Пшеничные сивушные масла");

        builder.add("raw.numenology.fruit", "Плодовая брага");
        builder.add("fraction.numenology.fruit.head", "Плодовый эфир");
        builder.add("fraction.numenology.fruit.body", "Плодовый спирт");
        builder.add("fraction.numenology.fruit.tails", "Плодовое масло");

        builder.add("raw.numenology.field", "Полевая брага");
        builder.add("fraction.numenology.field.head", "Полевой эфир");
        builder.add("fraction.numenology.field.body", "Полевой спирт");
        builder.add("fraction.numenology.field.tails", "Полевое масло");

        builder.add("raw.numenology.turquoise", "Бирюзовая брага");
        builder.add("fraction.numenology.turquoise.head", "Бирюзовый эфир");
        builder.add("fraction.numenology.turquoise.body", "Бирюзовый спирт");
        builder.add("fraction.numenology.turquoise.tails", "Бирюзовое масло");

        // ==========================================
        // HUD, GUI И УПРАВЛЕНИЕ
        // ==========================================
        builder.add("hud.numenology.chunk.title", "Анализ территории");
        builder.add("hud.numenology.chunk.energy", "Энергия");
        builder.add("hud.numenology.chunk.miasma", "Уровень Миазм");
        builder.add("hud.numenology.chunk.stability", "Стабильность");

        builder.add("numenology.numen_field", "Нумен поле");
        builder.add("numenology.energy", "Энергия: %s");
        builder.add("numenology.miasma", "Миазма: %s");
        builder.add("numenology.stability", "Стабильность: %s");

        builder.add("gui.numenology.drying_table.title", "Сушильный стол");
        builder.add("gui.numenology.smeltery.line1", "Нуменовая");
        builder.add("gui.numenology.smeltery.line2", "плавильня");
        builder.add("gui.numenology.research_table.button.research", "Изучить");
        builder.add("gui.numenology.research_table.button.note", "Записка");
        builder.add("gui.numenology.research_table.button.copy", "Копия");

        builder.add("gui.numenology.numenologists_workbench.energy", "Энергия чанка");
        builder.add("gui.numenology.numenologists_workbench.energy.value", "%s / %s");
        builder.add("gui.numenology.numenologists_workbench.accumulator", "Накопитель: %s / %s");
        builder.add("gui.numenology.numenologists_workbench.mode.chunk", "От чанка");
        builder.add("gui.numenology.numenologists_workbench.mode.autonomous", "Автономно");
        builder.add("gui.numenology.numenologists_workbench.mode.tooltip",
                "Переключает режим питания Артефактория: от чанка / автономно");
        builder.add("tooltip.numenology.numen_accumulator.stored", "Заряд: %s / %s Плеро");
        builder.add("gui.numenology.note_screen.title", "Записки исследователя");
        builder.add("gui.numenology.note_screen.copy_title", "Копирование исследований");
        builder.add("gui.numenology.note_screen.empty", "Нечего записывать");
        builder.add("gui.numenology.note_screen.need_paper", "Нужна бумага");
        builder.add("gui.numenology.note_screen.no_ink", "Чернила закончились");
        builder.add("gui.numenology.note_screen.close", "Закрыть");
        builder.add("container.inventory", "Инвентарь");

        builder.add("key.numenology.open_duffel_bag", "Открыть вещмешок");
        builder.add("category.numenology.keys", "Нуменология");

        builder.add("emi.category.numenology.drying", "Сушильный стол");

        // ==========================================
        // УЗЛЫ НУМЕНА И ПРИБОРЫ
        // ==========================================
        builder.add("nodetype.numenology.normal", "ЕСТЕСТВЕННЫЙ УЗЕЛ");
        builder.add("nodetype.numenology.pure", "ЧИСТЫЙ УЗЕЛ");
        builder.add("nodetype.numenology.fading", "УВЯДАЮЩИЙ УЗЕЛ");
        builder.add("nodetype.numenology.hungry", "ГОЛОДНЫЙ УЗЕЛ");
        builder.add("nodetype.numenology.collapsing", "КОЛЛАПСИРУЮЩИЙ УЗЕЛ");
        builder.add("nodetype.numenology.infected", "ЗАРАЖЁННЫЙ УЗЕЛ");
        builder.add("nodetype.numenology.stabilized", "СТАБИЛИЗИРОВАННЫЙ УЗЕЛ");

        builder.add("chat.numenology.numenometer.nodeempty", "Аспекты иссякли, \nиспользуется чистый \nNumen");
        builder.add("chat.numenology.numenometer.nodepure", "Чистый узел");
        builder.add("chat.numenology.numenometer.aspects", "Аспекты:");

        // ==========================================
        // БЛОКИ: РУДЫ И СПЕЦИАЛЬНЫЕ УСТРОЙСТВА
        // ==========================================
        builder.add(ModBlocks.NUMEN_ORE, "Нуменовая руда");
        builder.add(ModBlocks.DEEPSLATE_NUMEN_ORE, "Глубинная нуменовая руда");

        builder.add(ModBlocks.NUMEN_NODE, "Нумен узел");
        builder.add(ModBlocks.NUMEN_CLUSTER, "Смоляной кластер");
        builder.add(ModBlocks.NUMEN_CRUCIBLE, "Алхимический тигель");
        builder.add(ModBlocks.DRYING_TABLE, "Сушильный стол");
        builder.add(ModBlocks.RESEARCH_TABLE, "Стол исследований");
        builder.add(ModBlocks.NUMENOLOGISTS_WORKBENCH, "Артефакторий");
        builder.add(ModBlocks.MAGNETITE_SOIL, "Магнетитовая почва");
        builder.add(ModBlocks.MAGNETITE_ROCK, "Магнетитовая порода");
        builder.add(ModBlocks.GRAVITIN, "Гравитин");
        builder.add(ModBlocks.COMPRESSED_ROCK, "Спрессованная порода");
        builder.add(ModBlocks.NUMEN_SMELTERY, "Нуменовая плавильня");
        builder.add(ModBlocks.NUMEN_STEEL_BLOCK, "Блок нуменовой стали");
        builder.add(ModBlocks.NUMEN_GLASS, "Нуменовое стекло");
        builder.add(ModBlocks.CANVAS_BED, "Холщовая лежанка");
        builder.add(ModBlocks.RUNIC_TABLE, "Рунщик");
        builder.add(ModBlocks.DISTILLATION_STILL, "Перегонный куб");
        builder.add(ModBlocks.COOLING_COIL, "Охлаждающий змеевик");
        builder.add(ModBlocks.ALCHEMICAL_PIPE, "Перегонная трубка");
        builder.add(ModBlocks.DRAIN_TAP, "Сливной краник");
        builder.add(ModBlocks.HEATING_STATION, "Нагревательная станция");
        builder.add(ModBlocks.PRESS_DRIVE, "Механический привод");
        builder.add(ModBlocks.PRESS_PLATFORM, "Пресс платформа");
        builder.add(ModBlocks.FERMENTATION_BARREL, "Бродильная бочка");
        builder.add(ModBlocks.MAGNETIC_MIXER, "Магнитный смеситель");

        // ==========================================
        // БЛОКИ: ДРЕВЕСИНА (NUMEN, UMBRA, LUMEN)
        // ==========================================
        builder.add(ModBlocks.NUMEN_LOG, "Нуменовое бревно");
        builder.add(ModBlocks.NUMEN_RESIN_LOG, "Смоляное нуменовое бревно");
        builder.add(ModBlocks.STRIPPED_NUMEN_LOG, "Обтёсанное нуменовое бревно");
        builder.add(ModBlocks.NUMEN_PLANKS, "Нуменовые доски");
        builder.add(ModBlocks.NUMEN_SAPLING, "Саженец нуменового древа");
        builder.add(ModBlocks.NUMEN_LEAVES, "Листва Нумен");
        builder.add(ModBlocks.NUMEN_SLAB, "Нуменовая плита");
        builder.add(ModBlocks.NUMEN_STAIRS, "Нуменовые ступени");
        builder.add(ModBlocks.NUMEN_FENCE, "Нуменовый забор");
        builder.add(ModBlocks.NUMEN_FENCE_GATE, "Нуменовые ворота");
        builder.add("block.numenology.numen_door", "Нуменовая дверь");
        builder.add("item.numenology.numen_boat", "Нуменовая лодка");

        builder.add(ModBlocks.UMBRA_LOG, "Бревно Умбра");
        builder.add(ModBlocks.UMBRA_RESIN_LOG, "Смоляное бревно Умбра");
        builder.add(ModBlocks.STRIPPED_UMBRA_LOG, "Обтёсанное бревно Умбра");
        builder.add(ModBlocks.UMBRA_PLANKS, "Доски Умбра");
        builder.add(ModBlocks.UMBRA_SAPLING, "Саженец Умбра");
        builder.add(ModBlocks.UMBRA_LEAVES, "Листва Умбра");
        builder.add(ModBlocks.UMBRA_SLAB, "Плита Умбра");
        builder.add(ModBlocks.UMBRA_STAIRS, "Ступени Умбра");
        builder.add(ModBlocks.UMBRA_FENCE, "Забор Умбра");
        builder.add(ModBlocks.UMBRA_FENCE_GATE, "Ворота Умбра");
        builder.add("block.numenology.umbra_door", "Умбра дверь");
        builder.add("item.numenology.umbra_boat", "Лодка Умбра");

        builder.add(ModBlocks.LUMEN_LOG, "Бревно Люмен");
        builder.add(ModBlocks.LUMEN_RESIN_LOG, "Смоляное бревно Люмен");
        builder.add(ModBlocks.STRIPPED_LUMEN_LOG, "Обтёсанное бревно Люмен");
        builder.add(ModBlocks.LUMEN_PLANKS, "Доски Люмен");
        builder.add(ModBlocks.LUMEN_SAPLING, "Саженец Люмен");
        builder.add(ModBlocks.LUMEN_LEAVES, "Листва Люмен");
        builder.add(ModBlocks.LUMEN_SLAB, "Плита Люмен");
        builder.add(ModBlocks.LUMEN_STAIRS, "Ступени Люмен");
        builder.add(ModBlocks.LUMEN_FENCE, "Забор Люмен");
        builder.add(ModBlocks.LUMEN_FENCE_GATE, "Ворота Люмен");
        builder.add("block.numenology.lumen_door", "Люмен дверь");
        builder.add("item.numenology.lumen_boat", "Лодка Люмен");

        // ==========================================
        // БЛОКИ: ГЕМАТИТ, НУМЕН-КАМЕНЬ И КИРПИЧИ
        // ==========================================
        builder.add(ModBlocks.HEMATITE_BLOCK, "Гематит");
        builder.add(ModBlocks.HEMATITE_SLAB, "Гематитовая плита");
        builder.add(ModBlocks.HEMATITE_STAIRS, "Гематитовые ступени");
        builder.add(ModBlocks.HEMATITE_BRICKS, "Гематитовые кирпичи");
        builder.add(ModBlocks.HEMATITE_BRICK_SLAB, "Плита из гематитовых кирпичей");
        builder.add(ModBlocks.HEMATITE_BRICK_STAIRS, "Ступени из гематитовых кирпичей");
        builder.add(ModBlocks.HEMATITE_BRICK_WALL, "Ограда из гематитовых кирпичей");
        builder.add(ModBlocks.HEMATITE_WALL, "Ограда из гематита");

        builder.add(ModBlocks.NUMEN_STONE, "Нумен-камень");
        builder.add(ModBlocks.NUMEN_STONE_SLAB, "Плита из нумен-камня");
        builder.add(ModBlocks.NUMEN_STONE_STAIRS, "Ступени из нумен-камня");
        builder.add(ModBlocks.NUMEN_BRICKS, "Нуменовые кирпичи");
        builder.add(ModBlocks.NUMEN_BRICK_SLAB, "Плита из нуменовых кирпичей");
        builder.add(ModBlocks.NUMEN_BRICK_STAIRS, "Ступени из нуменовых кирпичей");
        builder.add("block.numenology.runic_numen_bricks", "Рунические нуменовые кирпичи");
        builder.add(ModBlocks.NUMEN_BRICK_WALL, "Ограда из нуменовых кирпичей");
        builder.add(ModBlocks.NUMEN_STONE_WALL, "Ограда из нуменового камня");

        builder.add("block.numenology.turquoise_bush", "Куст Бирюзы");

        // ==========================================
        // ПРЕДМЕТЫ: МАТЕРИАЛЫ, СТАЛЬ И МЕТАЛЛУРГИЯ
        // ==========================================
        builder.add(ModItems.NUMEN_ACCUMULATOR, "Накопитель Нумена");
        builder.add(ModItems.NUMEN_RESIN, "Нуменовая смола");
        builder.add(ModItems.UMBRA_RESIN, "Смола Умбра");
        builder.add(ModItems.LUMEN_RESIN, "Смола Люмен");
        builder.add(ModItems.NUMEN_RESIN_SOLUTION, "Раствор нуменовой смолы");
        builder.add(ModItems.UMBRA_RESIN_SOLUTION, "Раствор смолы Умбра");
        builder.add(ModItems.LUMEN_RESIN_SOLUTION, "Раствор смолы Люмен");
        builder.add(ModItems.AURAMORESIN, "Аураморезин");
        builder.add(ModItems.GRAVITIN_COMPOSITE, "Гравитиновый композит");
        builder.add(ModItems.SLAG, "Шлак");
        builder.add(ModItems.IMBUED_LEATHER, "Пропитанная кожа");
        builder.add(ModItems.NUMEN_FABRIC, "Нуменовая ткань");
        builder.add(ModItems.CANVAS_FABRIC, "Холщовая ткань");
        builder.add(ModItems.NUMEN_STEEL_INGOT, "Слиток нуменовой стали");
        builder.add(ModItems.HARDENED_IRON_INGOT, "Слиток закалённого железа");
        builder.add(ModItems.SUPERCONDUCTOR, "Сверхпроводник");
        builder.add(ModItems.COPPER_PLATE, "Медная пластина");
        builder.add(ModItems.COPPER_TUBE, "Медная трубка");
        builder.add(ModItems.COPPER_TANK, "Медный резервуар");
        builder.add(ModItems.SUPERCONDUCTOR_PLATE, "Сверхпроводящая пластина");
        builder.add(ModItems.SUPERCONDUCTOR_TUBE, "Сверхпроводящая трубка");
        builder.add(ModItems.LAMELLAR_PLATE, "Ламеллярная пластина");
        builder.add(ModItems.MAGNETITE_CHUNK, "Магнетитовый кусочек");
        builder.add(ModItems.MAGNETITE_PLATE, "Магнетитовая пластина");
        builder.add(ModItems.MAGNETITE_SPHERE, "Магнетитовая сфера");
        builder.add(ModItems.GRAVITIN_PARTICLE, "Гравитиновая частица");
        builder.add(ModItems.NUMEN_NODE_CORE, "Ядро Нумен-узла");
        builder.add("item.numenology.numen_item_group", "Иконка Нуменологии");

        builder.add(ModItems.HEMATITE_PRESS_HEAD, "Гематитовая пресс-головка");
        builder.add(ModItems.IRON_PRESS_HEAD, "Железная пресс-головка");
        builder.add(ModItems.NUMEN_PRESS_HEAD, "Нуменовая пресс-головка");
        builder.add(ModItems.PLATE_MOLD, "Пресс-форма (Пластина)");
        builder.add(ModItems.TUBE_MOLD, "Пресс-форма (Трубка)");

        // ==========================================
        // ПРЕДМЕТЫ: ТАРА И АЛХИМИЧЕСКИЕ ЖИДКОСТИ
        // ==========================================
        builder.add(ModItems.CLAY_JUG, "Глиняный кувшин");
        builder.add(ModItems.GLASS_FLASK, "Стеклянная колба");
        builder.add(ModItems.GLASS_VIAL, "Стеклянный флакон");
        builder.add(ModItems.GLASS_BUEX, "Стеклянный бюкс");

        builder.add("item.numenology.apple_juice_jug", "Кувшин яблочного сока");
        builder.add("item.numenology.apple_mash_jug", "Яблочная брага");
        builder.add("item.numenology.apple_ether_flask", "Яблочный эфир");
        builder.add("item.numenology.apple_alcohol_flask", "Яблочный спирт");
        builder.add("item.numenology.apple_oil_flask", "Яблочное сивушное масло");

        builder.add(ModItems.FRUIT_JUICE_JUG, "Кувшин с плодовым соком");
        builder.add(ModItems.FRUIT_MASH_JUG, "Кувшин с плодовой брагой");
        builder.add(ModItems.FRUIT_ETHER_FLASK, "Колба плодового эфира");
        builder.add(ModItems.FRUIT_ALCOHOL_FLASK, "Колба плодового спирта");
        builder.add(ModItems.FRUIT_OIL_FLASK, "Колба плодового масла");

        builder.add(ModItems.FIELD_NECTAR_JUG, "Кувшин с полевым нектаром");
        builder.add(ModItems.FIELD_MASH_JUG, "Кувшин с полевой брагой");
        builder.add(ModItems.FIELD_ETHER_FLASK, "Колба полевого эфира");
        builder.add(ModItems.FIELD_ALCOHOL_FLASK, "Колба полевого спирта");
        builder.add(ModItems.FIELD_OIL_FLASK, "Колба полевого масла");

        builder.add(ModItems.TURQUOISE_JUICE_JUG, "Кувшин с бирюзовым соком");
        builder.add(ModItems.TURQUOISE_MASH_JUG, "Кувшин с бирюзовой брагой");
        builder.add(ModItems.TURQUOISE_ETHER_FLASK, "Колба бирюзового эфира");
        builder.add(ModItems.TURQUOISE_ALCOHOL_FLASK, "Колба бирюзового спирта");
        builder.add(ModItems.TURQUOISE_OIL_FLASK, "Колба бирюзового масла");
        builder.add(ModItems.TURQUOISE_BREW, "Бирюзовое варево");

        // ==========================================
        // ПРЕДМЕТЫ: ИНСТРУМЕНТЫ, ПРИБОРЫ И ОРУЖИЕ
        // ==========================================
        builder.add("item.numenology.numenometer", "Нуменометр");
        builder.add(ModItems.FOCUSING_LENS, "Фокусировочная линза");
        builder.add("item.numenology.monocular", "Монокуляр");
        builder.add(ModItems.FOCUSING_GAUNTLET, "Фокусировочная перчатка");
        builder.add("item.numenology.scriber_tools", "Инструменты писаря");
        builder.add("item.numenology.numen_codex", "Нумен Кодекс");
        builder.add("item.numenology.research_note", "Записка исследователя");
        builder.add("item.numenology.research_note.named", "Записка: %s");
        builder.add("item.numenology.research_note.named_page", "Записка: %s — %s");
        builder.add("tooltip.numenology.research_note.draft", "Черновая полевая запись");
        builder.add("tooltip.numenology.research_note.copy", "Копия исследования");
        builder.add("tooltip.numenology.research_note.page", "Дополнение к исследованию");
        builder.add("tooltip.numenology.research_note.loot", "Найдена в древних руинах");
        builder.add(ModItems.NUMEN_PICKAXE, "Нуменово-стальная кирка");
        builder.add(ModItems.NUMEN_SHOVEL, "Нуменово-стальная лопата");
        builder.add(ModItems.NUMEN_AXE, "Нуменово-стальной топор");
        builder.add(ModItems.NUMEN_HOE, "Нуменово-стальная мотыга");
        builder.add(ModItems.JEWELERY_CHISEL, "Стамеска");
        builder.add(ModItems.JEWELERY_PLIERS, "Ювелирные клещи");
        builder.add(ModItems.JEWELERY_HAMMER, "Ювелирный молоток");
        builder.add(ModItems.JEWELERY_TOOLS, "Ювелирные инструменты");
        builder.add(ModItems.CUTTING_TOOLS, "Инструменты для резки");
        builder.add(ModItems.NUMEN_SWORD, "Нуменово-стальной меч");
        builder.add(ModItems.ORE_RESONATOR, "Рудный резонатор");
        builder.add(ModItems.ICE_AXE, "Ледоруб");
        builder.add("tooltip.numenology.ice_axe.climbing", "В левой руке + Shift + ПКМ: подтягивание по отвесной стене");

        // ==========================================
        // ПРЕДМЕТЫ: БРОНЯ
        // ==========================================
        builder.add(ModItems.NUMEN_STEEL_HELMET, "Шлем из нуменовой стали");
        builder.add(ModItems.NUMEN_STEEL_CHESTPLATE, "Кираса из нуменовой стали");
        builder.add(ModItems.NUMEN_STEEL_LEGGINGS, "Поножи из нуменовой стали");
        builder.add(ModItems.NUMEN_STEEL_BOOTS, "Ботинки из нуменовой стали");
        builder.add(ModItems.LAMELLAR_HELMET, "Ламеллярный шлем");
        builder.add(ModItems.LAMELLAR_CHESTPLATE, "Ламеллярная кираса");
        builder.add(ModItems.LAMELLAR_LEGGINGS, "Ламеллярные поножи");
        builder.add(ModItems.LAMELLAR_BOOTS, "Ламеллярные сапоги");

        // ==========================================
        // РАДИАТОРНЫЙ РАНЕЦ И МАТЕРИАЛЫ
        // ==========================================

        builder.add(ModItems.RADIATOR_BACKPACK, "Радиаторный ранец");
        builder.add("tooltip.numenology.radiator_backpack.water", "Запас воды: %s / %s мВ");
        builder.add("tooltip.numenology.radiator_backpack.desc", "Поглощает экстремальный жар и гасит открытое пламя за счёт испарения воды.");
        builder.add("tooltip.numenology.radiator_backpack.how_to_refill", "ПКМ по источнику воды или котлу для заправки");

        // ==========================================
        // ПРЕДМЕТЫ: ЕДА И СУМКИ
        // ==========================================
        builder.add(ModItems.TURQUOISE_BERRIES, "Ягоды Бирюзы");
        builder.add(ModItems.JAM_JAR, "Банка для варенья");
        builder.add(ModItems.TURQUOISE_JAM, "Бирюзовое варенье");
        builder.add(ModItems.BERRIES_JAM, "Ягодное варенье");
        builder.add(ModItems.JAM_SANDWICH, "Бутерброд с вареньем");
        builder.add(ModItems.TURQUOISE_JAM_SANDWICH, "Бутерброд с  бирюзовым вареньем");

        builder.add(ModItems.GARDEN_BAG, "Садовый мешок");
        builder.add("item.numenology.garden_bag.full", "Содержит: Куст Бирюзы");
        builder.add("item.numenology.garden_bag.empty", "Пусто");
        builder.add("item.numenology.duffel_bag", "Вещмешок");

        builder.add(ModItems.LIVING_SPARK_TINCTURE, "Настой «Живая искра»");
        builder.add(ModItems.OWLS_GAZE_TINCTURE, "Настой «Совиный взор»");
        builder.add(ModItems.NUMBNESS_POISON, "Яд «Оцепенение»");
        builder.add(ModItems.CLOUDED_GAZE_POISON, "Яд «Туманный взор»");
        builder.add(ModItems.RADIANT_MEADOWS_OIL, "Арома-масло «Лучистые луга»");
        builder.add(ModItems.BANE_OF_ARTHROPODS_OIL, "Арома-масло «Бич членистоногих»");


        // ==========================================
        // ТУЛТИПЫ И СТАТУСЫ ЯДОВ
        // ==========================================
        builder.add("tooltip.numenology.poisoned", "▪ Смазано: %s (%s зар.)");
        builder.add("poison.numenology.numbness", "Оцепенение");
        builder.add("poison.numenology.clouded_gaze", "Туманный взор");

        // ==========================================
        // РУДНЫЙ РЕЗОНАТОР И ЭФФЕКТЫ
        // ==========================================
        builder.add("effect.numenology.concussion", "Контузия");
        builder.add("effect.numenology.numbness", "Оцепенение");
        // Короткие названия: полное «Магнитная аномалия» не помещается
        // в плашку статус-эффекта. Развёрнутое имя живёт в тексте исследования.
        builder.add("effect.numenology.magnetic_anomaly_i", "Магнетизм I");
        builder.add("effect.numenology.magnetic_anomaly_ii", "Магнетизм II");
        builder.add("effect.numenology.magnetic_anomaly_iii", "Магнетизм III");
        builder.add("effect.numenology.graviton_i", "Гравитон I");
        builder.add("effect.numenology.graviton_ii", "Гравитон II");
        builder.add("effect.numenology.graviton_iii", "Гравитон III");
        builder.add("message.numenology.resonator.uncalibrated", "Резонатор не откалиброван под частоту руды!");
        builder.add("message.numenology.resonator.overload", "Акустический перегруз! Отражённая волна ударила по вам!");

        // Новые строки для калибровки и тултипов:
        builder.add("message.numenology.resonator.calibrated", "Частота настроена на: %s");
        builder.add("message.numenology.resonator.need_sample", "Возьмите образец породы или руды во вторую руку для настройки");
        builder.add("message.numenology.resonator.invalid_sample", "Образец должен быть блоком породы или руды!");
        builder.add("tooltip.numenology.resonator.tuned", "Частота: %s");
        builder.add("tooltip.numenology.resonator.empty", "Не настроен");
        builder.add("tooltip.numenology.resonator.unknown", "Неизвестная частота");
        builder.add("tooltip.numenology.resonator.how_to_calibrate", "ПКМ по нотному блоку с образцом в левой руке для калибровки");

        // ==========================================
        // ПРЕДМЕТЫ: МАТЕРИАЛЫ, СТАЛЬ И МЕТАЛЛУРГИЯ
        // ==========================================
        builder.add("item.numenology.iron_plate", "Железная пластина");

        // ==========================================
        // ПРЕДМЕТЫ: БРОНЯ И ПОДДОСПЕШНИКИ
        // ==========================================

        builder.add("item.numenology.iron_lining", "Железный поддоспешник");
        builder.add("item.numenology.leather_lining", "Кожаный поддоспешник");

        // ==========================================
        // СЛОТЫ TRINKETS
        // ==========================================
        builder.add("trinkets.slot.chest.lining", "Поддоспешник");
        builder.add("trinkets.tooltip.slots.chest.lining", "Слот внутреннего слоя брони");

        // ==========================================
        // АСПЕКТЫ
        // ==========================================
        // Единица наполненности — плеро (Pl).
        builder.add("aspect.numenology.numen", "Нумен");
        builder.add("aspect.numenology.umbra", "Умбра");
        builder.add("aspect.numenology.lumen", "Люмен");
        builder.add("aspect.numenology.potentia", "Кинезис");
        builder.add("aspect.numenology.mecha", "Меха");
        builder.add("aspect.numenology.antiquus", "Реликт");
        builder.add("aspect.numenology.vita", "Вита");
        builder.add("aspect.numenology.infungum", "Инфунгум");

        // ==========================================
        // КОДЕКС: КАТЕГОРИИ КРУГОВ
        // ==========================================
        builder.add("research.numenology.category.circle_0", "Круг исследований 0 - Естествознание");
        builder.add("research.numenology.category.circle_0.home", "Не включённый в общий перечень исследований круг. Этот круг исследований уже был, когда я нашёл эту книгу на полке, он посвящён основам и выживанию в мире.");

        builder.add("research.numenology.category.circle_1", "Круг исследований I - Основы");
        builder.add("research.numenology.category.circle_1.home", "Первый круг исследований посвящен базовому знакомству с силой Нумена. Здесь я зафиксировал свои первые наблюдения за тем, как энергия существует и воздействует на мир.");

        builder.add("research.numenology.category.circle_2", "Круг исследований II - Алхимия");
        builder.add("research.numenology.category.circle_2.home", "Второй круг откроет тайны более глубокого взаимодействия. Здесь начнется истинная алхимия и трансмутация высшего порядка, требующая стабильных катализаторов.");

        builder.add("research.numenology.category.circle_3", "Круг исследований III - Артефакторика");
        builder.add("research.numenology.category.circle_3.home", "Третий круг исследований — Артефакторика. Металлургия — его корень: здесь я записал, как энергия Нумена взаимодействует с материалами и изменяет их под воздействием жара и катализаторов. Два слова — магическая металлургия.");

        // ==========================================
        // КОДЕКС: КРУГ 0 — ЕСТЕСТВОЗНАНИЕ
        // ==========================================
        builder.add("research.numenology.natural_science.title", "Изучения и эксперименты");
        builder.add("research.numenology.natural_science.page1", "Если ты читаешь это, мой труд не пропал. Годами я созерцал звёзды и понял: на космическом уровне мир пронизан силой. Невидимой галактической энергией. Я назвал её Нумен. Мои первые опыты с ней были пугающими.,");
        builder.add("research.numenology.natural_science.page2", "Увы, обстоятельства вынудили меня бежать. Я не смог сохранить поздние открытия — ценные свитки сожжены, а мой разум затуманен. Но на этих первых страницах я оставил основу. Крупицы простых наблюдений за природой.");
        builder.add("research.numenology.natural_science.page3", "Пусть это естествознание станет твоим щитом перед погружением в истинную магию. Путь будет долгим. Чтобы упорядочить мысли и фиксировать открытия, тебе понадобится Стол для записей. Его чертеж я оставил ниже.");


        builder.add("research.numenology.mechanical_pressing.page1", "Не всякую тайну природы можно выведать огнём или клинком. Некоторые растения и волокна требуют лишь чистого, равномерного давления. Размышляя над задачей, я обратил внимание на конструкцию поршня.");
        builder.add("research.numenology.mechanical_pressing.page2", "Его толкающая сила оказалась идеальным решением. Закрепив механизм над прочной опорой, я получил пресс для извлечения соков и штамповки.");
        builder.add("research.numenology.mechanical_pressing.page3", "Для работы мне понадобится ответная часть для установки форм и выжимки соков с нектарами, для этого отлично подойдёт пресс-платформа.");
        builder.add("research.numenology.mechanical_pressing.page4", "Для базовой работы с мягкими материалами и агрокультурами подойдёт гематитовая пресс-головка, грубая, хрупкая но дешёвая.");
        builder.add("research.numenology.mechanical_pressing.page5", "Следующий уровень в обработке - это железо, достаточно твёрдое для обработки большинства материалов с высокой прочностью.");
        builder.add("research.numenology.mechanical_pressing.page6", "Для задач понадобятся пресс-формы, обычное железо не подойдёт, оно слишком мягкое, его нужно закалить в плавильной печи");
        builder.add("research.numenology.mechanical_pressing.page7", "Первой и основной формой выступает Форма: Пластина, с помощью которой я буду расплющивать материалы.");
        builder.add("research.numenology.mechanical_pressing.page8", "Также для большинства изобретений мне могут понадобится трубки, для чего я разработал Форму: Трубка.");
        builder.add("research.numenology.mechanical_pressing.page9", "Для первой базовой пластины я выбрал железо, её твёрдые свойства мне пригодятся, например в защите.");
        builder.add("research.numenology.mechanical_pressing.page10", "В будущем для алхимии и напитков мне нужен сок, из фруктов получается Плодовый сок.");
        builder.add("research.numenology.mechanical_pressing.page11", "Овощи, корнеплоды и злаковые при выжимке дают крахмалистый Полевой нектар.");
        builder.add("research.numenology.mechanical_pressing.page12", "Редкие Бирюзовые ягоды выжимаются полностью в яркий, бирюзовый сок.");


        // ==========================================
        // КОДЕКС: КРУГ I — ОСНОВЫ
        // ==========================================
        builder.add("research.numenology.first_contact_numen.title", "Первый контакт");
        builder.add("research.numenology.first_contact_numen.page1", "Держа эту книгу в руках, я наконец решаюсь зафиксировать то, что не давало мне покоя последние дни. Мир вокруг устроен гораздо сложнее, чем кажется.");
        builder.add("research.numenology.first_contact_numen.page2", "Я отчётливо ощущаю присутствие какой-то невидимой, сверхъестественной силы, буквально пронизывающей пространство вокруг.\nЭто не привычный редстоун и не просто «питание» для механизмов в привычном понимании.");
        builder.add("research.numenology.first_contact_numen.page3", "Эта энергия осязаема. Более того, под землёй, в глубоких каменных и сланцевых пластах, она умудряется кристаллизоваться, превращаясь во что-то вроде твёрдой, плотной смолы. Но что странно... Не все материалы реагируют с ней. ");
        builder.add("research.numenology.first_contact_numen.page4", "Некоторые материалы ведут себя так, будто этой силы вообще не существует. Они абсолютно инертны, словно изолируют или отталкивают её физическое проявление. Мне нужно понять, почему так происходит.");

        builder.add("research.numenology.hematite_processing.title", "Новый материал");
        builder.add("research.numenology.hematite_processing.page1", "Изучая свойства обычного глубинного сланца в сочетании с железом, я обнаружил удивительный эффект. Если спрессовать их вместе на верстаке, получается новый материал - Гематит");
        builder.add("research.numenology.hematite_processing.page2", "Этот материал обладает высокой инертностью к Нумену. Пока что это отличная основа для кирпичей, но его свойства могут пригодится в будущем.");

        builder.add("research.numenology.crucible_basics.title", "Первые шаги алхимии");
        builder.add("research.numenology.crucible_basics.page1", "Изучив структуру Гематита, я понял, что его уникальная плотность — ключ к обузданию Нумена. Обычные сосуды не выдерживают энергию, но гематитовый тигель способен полностью изолировать среду внутри себя.");
        builder.add("research.numenology.crucible_basics.page2", "Такая идеальная изоляция делает его незаменимым для деликатных процессов. Мои расчёты показывают: эта структура, способна выдержать температуру и натиск Нуменовой смолы, позволяя безопасно растопить её для алхимических нужд.");
        builder.add("research.numenology.crucible_basics.recipe_text", "Для сборки тигеля потребуются гематитовые плиты и железные обода для удержания формы. Для работы нужно установить над огнём.");

        builder.add("research.numenology.numen_transmutation_tier1.title", "Первая трансмутация");
        builder.add("research.numenology.transmutation_tier1.page1", "Первый опыт обернулся неудачей — материал превратился в бесполезный шлак. Однако эта неудача сделала открытие: некоторые материалы вступают в реакцию с Нуменом, изменяя свои свойства.");
        builder.add("research.numenology.transmutation_craft.page1", "Мой первый опыт показал, нельзя кидать всё подряд в котёл, иначе материал просто превращается в шлак.");
        builder.add("research.numenology.transmutation_craft.page2", "Если в раствор окунуть овечью шерсть, у меня получается материал похожий на магическую ткань.");
        builder.add("research.numenology.transmutation_craft.page3", "При вымачиваннии кожи в растворе, я заметил, что вываренная кожа становится прочнее и податливее.");
        builder.add("research.numenology.transmutation_craft.page4", "При варке камня в растворе, он меняет свои свойства сильнее всего, он начинает пульсировать изнутри.");

        builder.add("research.numenology.heated_forge.title", "Раскалённая кузня");
        builder.add("research.numenology.heated_forge.page1", "Нуменовые кирпичи оказались отличным проводником энергии. Если пустить её по замкнутому контуру кузни, температура плавления превысит любые пределы. Это позволит сплавлять металлы и минералы с нуменовой смолой,");
        builder.add("research.numenology.heated_forge.page2", "открывая путь к созданию принципиально новых материалов. Стоит подготовить чертёж.");
        builder.add("research.numenology.heated_forge.page3", "Для этой плавильни понадобится специальный контроллер \nв который я буду загружать \nингридиенты.");

        builder.add("research.numenology.molten_steel.title", "Жидкая сталь");
        builder.add("research.numenology.molten_steel.page1", "Собрав плавильню, я осознал нечто поразительное: она не требует привычного топлива. Конструкция подпитывается чистой энергией Нумена, которая пронизывает этот мир, хоть я пока и не способен её увидеть.");
        builder.add("research.numenology.molten_steel.page2", "Сила, этого невидимого поля позволяет плавить металлы и минералы вместе со смолой, наделяя сплавы уникальными свойствами.");
        builder.add("craft.numenology.molten_steel.page1", "Мой первый стабильный сплав! Магически наполненное железо, которое я назову Нуменовая сталь.");
        builder.add("craft.numenology.molten_steel.page2", "Попытка сплавлять медь со смолой привела к появлению сплава-сверхпроводника.");
        builder.add("craft.numenology.molten_steel.page3", "Эксперимент с песком прошёл удачно, итогом стало прекрасное стекло с фокусирующими свойствами.");

        builder.add("research.numenology.research_tools.title", "Инструменты исследования");
        builder.add("research.numenology.research_tools.page1", "Получение нуменовых стали и стекла с особыми свойствами открывает передо мной невероятные перспективы. Их комбинация позволит мне создать совершенно новые приборы.");
        builder.add("research.numenology.research_tools.page2", "Они позволят уловить и зафиксировать те самые невидимые энергетические потоки, что пронизывают всё вокруг. Пришло время материализовать скрытое.");
        builder.add("research.numenology.research_tools.lens_craft", "Фокусировочная линза — базовый оптический элемент для будущих приборов.");
        builder.add("research.numenology.research_tools.numenometer_craft", "Нуменометр — важнейшее устройство для поиска и анализа Нумен-узлов в окружающем мире.");
        builder.add("research.numenology.research_tools.monocular_craft", "Монокуляр — позволяет визуально наблюдать за границами энергетических полей на расстоянии.");
        builder.add("research.numenology.research_tools.gauntlet_craft", "Фокусировочная перчатка — первый шаг к прямому манипулированию и управлению энергией.");
        builder.add("research.numenology.research_tools.ore_resonator", "В моих исследования мне понадобится много ресурсов для их поиска я придумал новый инструмент - Рудный Резонатор.");
        builder.add("research.numenology.research_tools.ore_resonator_page2", "Для его настройки мне понадобится Нотный блок и искомый мной ресурс, чтобы я мог снять с него ноту звучания");



        builder.add("research.numenology.nodes_and_aspects.title", "Узлы и аспекты");
        builder.add("research.numenology.nodes_and_aspects.desc", "Энергия Нумена концентрируется в особых местах. Эти узлы бывают разными и влияют на окружающий мир.");

        builder.add("research.numenology.force_unleashed.title", "Необузданная сила");
        builder.add("research.numenology.force_unleashed.desc", "Нумен не подчиняется — он течёт, истощается и восстанавливается. Чтобы использовать его, нужно понять его природу.");

        builder.add("research.numenology.magic_flora.title", "Магическая флора");
        builder.add("research.numenology.magic_flora.page_1", "Окружающая нас природа таит в себе гораздо больше тайн, чем кажется на первый взгляд. Срезав кору этого необычного дерева, я ощутил странное, покалывание на кончиках пальцев.");
        builder.add("research.numenology.magic_flora.page_2", "Это открытие доказывает, что в мире существуют особые магические деревья и растения. Они приспособились к различным биомам и развили уникальные свойства, которые явно зависят от токов фоновой энергии.");
        builder.add("research.numenology.flora.numen_tree.desc", "Нуменовое древо - Волшебное древо, пронизанное энергией Нумен. Создается ощущение, что оно напрямую влияет на энергетические потоки в мире.");
        builder.add("research.numenology.flora.turquoise_bush.desc", "Куст Бирюзы - Кустарник, произрастающий только вблизи нуменовых деревьев. Наполненные энергией плоды обладают выраженными регенерирующими свойствами.");
        builder.add("research.numenology.flora.umbra_tree.desc", "Умбра древо - Массивное, внушающее трепет древо. Похоже, что оно активно поглощает и фильтрует окружающую энергию мира.");
        builder.add("research.numenology.flora.lumen_tree.desc", "Люмен древо - Светлое и теплое дерево. Ощущение тепла от него говорит о том, что оно благоприятно воздействует на энергетическое поле вокруг себя.");

        // ==========================================
        // НАЗВАНИЯ И ОПИСАНИЯ НОД (ДЛЯ ТУЛТИПОВ В КОДЕКСЕ)
        // ==========================================
        builder.add("research.numenology.mechanical_pressing.title", "Механическая прессовка");
        builder.add("research.numenology.mechanical_pressing.desc", "Первичная обработка сырья силой давления.");

        builder.add("research.numenology.defensive_equipment.title", "Защитная экипировка");
        builder.add("research.numenology.defensive_equipment.desc", "Создание защитного снаряжения из обработанного металла.");
        builder.add("research.numenology.defensive_equipment.page1", "В моих исследованиях и приключениях мне необходима надёжная и разная экипировка, в этом разделе я собрал начальную экипировку исследователя.");
        builder.add("research.numenology.defensive_equipment.page2", "Для исследований жарких мест, мне пригодился бы теплораспределитель, для этого я придумал \"Радиаторный ранец\",");
        builder.add("research.numenology.defensive_equipment.page3", "который будет гонять воду по своей системе для отвода тепла от меня, но его всё равно придётся заправлять водой.");
        builder.add("research.numenology.defensive_equipment.page4", "Для создания распределяющего тепло ранца мне понадобится резервуар, для этого подойдёт бочка обитая медью");
        builder.add("research.numenology.defensive_equipment.page5", "Медная пластина");
        builder.add("research.numenology.defensive_equipment.page6", "Медная трубка");
        builder.add("research.numenology.defensive_equipment.page7", "Я заметил, что мне бывает не хватает защиты и я решил сделать защитную подкладку, которую я могу установить под основную броню.");

        builder.add("research.numenology.miraculous_cooking.title", "Чудотворная кулинария");
        builder.add("research.numenology.miraculous_cooking.desc", "Создание насыщенных энергией блюд и варева.");
        builder.add("research.numenology.miraculous_cooking.page1", "Не всякая еда лишь утоляет голод. Блюда, насыщенные силой Нумена, отдают эту силу телу: возвращают сытость, обостряют взор, затягивают раны. Готовить их можно из разных плодов, и каждое блюдо усилит путника по-своему.");
        builder.add("research.numenology.miraculous_cooking.page2", "Бирюзовое варенье — густая сладость из бирюзовых ягод. Свет ягод держится в крови: обостряет взор в темноте и затягивает раны.");
        builder.add("research.numenology.miraculous_cooking.page3", "Бутерброд с бирюзовым вареньем — четыре ломтя из одной банки. Свет ягод держится недолго, зато это сытный перекус в пути.");
        builder.add("research.numenology.miraculous_cooking.berries_jam.title", "Ягодное варенье");
        builder.add("research.numenology.miraculous_cooking.berries_jam.page1", "У дороги попались сладкие ягоды — и в памяти всплыло забытое: варенье варят не только из бирюзы. Обычные ягоды, сахар и банка дают густую сладость, что долго не портится в пути.");
        builder.add("research.numenology.miraculous_cooking.berries_jam.page2", "Ягодное варенье — простая заготовка на дальнюю дорогу. Сахар удерживает ягоды от порчи, а банка хранит их до нужного часа.");

        builder.add("research.numenology.intoxicating_aroma.title", "Опьяняющий аромат");
        builder.add("research.numenology.intoxicating_aroma.desc", "Естественное брожение в бочке.");
        builder.add("research.numenology.intoxicating_aroma.page1", "Соки из-под пресса в глиняной таре мутнеют и начинают резко пахнуть. Это не порча — брожение: дрожжи на стенках глины поедают сахар. Чтобы управлять процессом, я собрал бродильную бочку.");
        builder.add("research.numenology.intoxicating_aroma.page2", "Три сока — три браги. Катализаторы ускоряют брожение или меняют свойства; сахар и смола — лишь первые.");

        builder.add("research.numenology.fractional_distillation.title", "Фракционная перегонка");
        builder.add("research.numenology.fractional_distillation.desc", "Разделение сусла на эфиры, спирты и масла.");
        builder.add("research.numenology.fractional_distillation.page1", "Брага из бочки — только начало. При нагреве она распадается на три фракции: первыми уходят лёгкие эфиры, за ними спирт, а в котле остаются тяжёлые сивушные масла. Разделив их, я получу чистые вещества для дальнейшей работы.");
        builder.add("research.numenology.fractional_distillation.page2", "Станция растёт снизу вверх: нагреватель, куб с брагой, труба к змеевику и сливной краник.");
        builder.add("research.numenology.fractional_distillation.page3", "Сердце станции — её жар: слабое пламя уносит эфиры, умеренное — спирт, сильное — сивушные масла. Жар решает, что отделится следующим.");
        builder.add("research.numenology.fractional_distillation.page4", "В куб заливается брага: плодовая, полевая или бирюзовая. В одной порции скрыты все три фракции. Заглянув внутрь, я вижу, что ещё осталось.");
        builder.add("research.numenology.fractional_distillation.page5", "Охлаждает пары, поднимающиеся из куба, и снова превращает их в жидкость. Без змеевика горячий пар просто уйдёт в воздух.");
        builder.add("research.numenology.fractional_distillation.page6", "Последнее звено цепи. С колбой краник отдаёт фракцию. Он ищет куб по трубам позади себя — цепь должна быть непрерывной.");
        builder.add("research.numenology.fractional_distillation.page7", "Соединяет куб, змеевик и краник, автоматически подстраиваясь под соседние детали. Разрыв цепи остановит перегонку.");
        builder.add("research.numenology.fractional_distillation.page8", "Температура делит брагу на три фракции: эфиры, спирт и сивушные масла. Меняя нагрев, я выбираю, какую слить следующей.");
        builder.add("research.numenology.fractional_distillation.page9", "Тара для готовых фракций. Без стеклянной колбы краник не прольёт ни капли. Делается из нуменового стекла.");

        builder.add("research.numenology.magnetic_synthesis.title", "Магнитный синтез");
        builder.add("research.numenology.magnetic_synthesis.desc", "Бесконтактное смешивание дистиллятов.");
        builder.add("research.numenology.magnetic_synthesis.page1", "Перегонка дала мне чистые эфиры, спирты и масла, но врозь они лишь заготовки. Магнитный синтез сводит их с реагентами: поле держит жидкости на весу, и они реагируют без огня и сосуда. Так рождаются ароматы и яды.");
        builder.add("research.numenology.magnetic_synthesis.page2", "Смеситель удерживает жидкости в невидимом поле, сливая их. Ему нужны энергия Нумена из чанка и фокусировочная перчатка.");
        builder.add("research.numenology.magnetic_synthesis.page3", "В колбу смесителя заливается основа — эфир, спирт или масло, — а рядом кладётся реагент. В перчатке я запускаю поле: жидкости начинают вращаться и через несколько мгновений сливаются в готовое варево. Забрать его можно колбой или флаконом — смотря что получилось.");
        builder.add("research.numenology.magnetic_synthesis.page4", "«Бич членистоногих» — резкий аромат: пауки бегут прочь. Капля на землю очистит округу на пару минут.");
        builder.add("research.numenology.magnetic_synthesis.page5", "«Лучистые луга» — тёплый запах цветущего луга. Скот и пчёлы слетаются к нему со всей округи.");
        builder.add("research.numenology.magnetic_synthesis.page6", "«Оцепенение» — тяжёлый яд: мышцы каменеют, шаг замедляется, удар слабеет. Капля на клинок заставит врага застыть.");
        builder.add("research.numenology.magnetic_synthesis.page7", "«Туманный взор» — яд, застилающий взгляд пеленой: жертва слепнет, теряет цель и медленно тает от порчи.");

        builder.add("research.numenology.lethal_drinks.title", "Убойные напитки");
        builder.add("research.numenology.lethal_drinks.desc", "Концентрированные боевые экстракты.");
        builder.add("research.numenology.lethal_drinks.page1", "Спиртовая фракция — основа для напитков, что вытягивают силу из реагентов. Глоток настойки или варева на время усиливает тело: ускоряет шаг, обостряет взор, затягивает раны. Их пьют перед боем и дальним походом. Пустой флакон остаётся в руке.");
        builder.add("research.numenology.lethal_drinks.page2", "«Бирюзовое варево» — густой напиток из бирюзового сока. Смола Нумена ускоряет шаг, удар и затягивает раны.");
        builder.add("research.numenology.lethal_drinks.page3", "«Живая искра» — настой на плодовом спирте с редстоуном. Кровь бежит быстрее, шаг становится лёгким.");
        builder.add("research.numenology.lethal_drinks.page4", "«Совиный взор» — настой со светопылью. Зрачки расширяются, и тьма отступает: я вижу ночью, как сова.");
    }
}