package numenology.block.custom;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class HeatingStationBlock extends Block implements AlchemicalComponent {
    public static final DirectionProperty FACING = HorizontalFacingBlock.FACING;
    public static final EnumProperty<HeatingLevel> HEAT_LEVEL = EnumProperty.of("heat_level", HeatingLevel.class);

    public HeatingStationBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.stateManager.getDefaultState()
                .with(FACING, Direction.NORTH)
                .with(HEAT_LEVEL, HeatingLevel.LOW));
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        // Выполняем логику только на стороне сервера, чтобы избежать дублирования сообщений
        if (!world.isClient && hand == Hand.MAIN_HAND) {
            HeatingLevel currentLevel = state.get(HEAT_LEVEL);

            if (player.isSneaking()) {
                // Логика SHIFT + ПКМ: Переключение режимов по кругу
                HeatingLevel nextLevel = switch (currentLevel) {
                    case LOW -> HeatingLevel.MEDIUM;
                    case MEDIUM -> HeatingLevel.HIGH;
                    case HIGH -> HeatingLevel.LOW;
                };

                // Обновляем состояние блока в мире
                world.setBlockState(pos, state.with(HEAT_LEVEL, nextLevel), Block.NOTIFY_ALL);

                // Отправляем сообщение в хотбар (actionBar = true) об изменении режима
                String translationKey = "message.numenology.heating_station.changed." + nextLevel.asString();
                player.sendMessage(Text.translatable(translationKey), true);
            } else {
                // Логика просто ПКМ: Оповещение о текущем режиме
                String translationKey = "message.numenology.heating_station.current." + currentLevel.asString();
                player.sendMessage(Text.translatable(translationKey), true);
            }
            return ActionResult.SUCCESS;
        }
        return ActionResult.SUCCESS;
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        return this.getDefaultState()
                .with(FACING, ctx.getHorizontalPlayerFacing().getOpposite())
                .with(HEAT_LEVEL, HeatingLevel.LOW);
    }

    @Override
    public BlockState rotate(BlockState state, BlockRotation rotation) {
        return state.with(FACING, rotation.rotate(state.get(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, BlockMirror mirror) {
        return state.rotate(mirror.getRotation(state.get(FACING)));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING, HEAT_LEVEL);
    }
}