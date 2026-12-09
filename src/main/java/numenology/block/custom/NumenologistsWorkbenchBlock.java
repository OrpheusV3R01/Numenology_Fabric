package numenology.block.custom;

import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

import numenology.block.ModBlockEntities;
import numenology.block.entity.NumenologistsWorkbenchBlockEntity;

public class NumenologistsWorkbenchBlock extends BlockWithEntity {

    public static final DirectionProperty FACING = Properties.HORIZONTAL_FACING;

    // Видимость условных частей модели: колбы растворов и накопитель.
    // Значения выставляются блок-энтити в tick() по содержимому слотов.
    public static final BooleanProperty NUMEN = BooleanProperty.of("numen");
    public static final BooleanProperty LUMEN = BooleanProperty.of("lumen");
    public static final BooleanProperty UMBRA = BooleanProperty.of("umbra");
    public static final BooleanProperty ACCUMULATOR = BooleanProperty.of("accumulator");

    public NumenologistsWorkbenchBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.stateManager.getDefaultState()
                .with(FACING, Direction.NORTH)
                .with(NUMEN, false)
                .with(LUMEN, false)
                .with(UMBRA, false)
                .with(ACCUMULATOR, false));
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos,
                              PlayerEntity player, Hand hand, BlockHitResult hit) {

        if (!world.isClient) {
            BlockEntity be = world.getBlockEntity(pos);
            if (be instanceof NumenologistsWorkbenchBlockEntity workbench) {
                ((ServerPlayerEntity) player).openHandledScreen(workbench);
            }
        }

        return ActionResult.SUCCESS;
    }

    @Override
    protected void appendProperties(StateManager.Builder<net.minecraft.block.Block, BlockState> builder) {
        builder.add(FACING, NUMEN, LUMEN, UMBRA, ACCUMULATOR);
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        return this.getDefaultState()
                .with(FACING, ctx.getHorizontalPlayerFacing().getOpposite());
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new NumenologistsWorkbenchBlockEntity(pos, state);
    }

    @Override
    public net.minecraft.block.BlockRenderType getRenderType(BlockState state) {
        return net.minecraft.block.BlockRenderType.MODEL;
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            World world,
            BlockState state,
            BlockEntityType<T> type
    ) {
        return world.isClient ? null : checkType(
                type,
                ModBlockEntities.NUMENOLOGISTS_WORKBENCH_BE,
                NumenologistsWorkbenchBlockEntity::tick
        );
    }

    @Override
    public void onStateReplaced(BlockState state, World world, BlockPos pos,
                                BlockState newState, boolean moved) {
        if (!state.isOf(newState.getBlock())
                && world.getBlockEntity(pos) instanceof NumenologistsWorkbenchBlockEntity workbench) {
            workbench.dropContents(world, pos);
        }
        super.onStateReplaced(state, world, pos, newState, moved);
    }
}
