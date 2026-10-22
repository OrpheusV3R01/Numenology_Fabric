package numenology.block.custom;

import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.util.ItemScatterer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.Direction;

import numenology.research.KnowledgeManager;
import numenology.block.entity.ResearchTableBlockEntity;

public class ResearchTableBlock extends BlockWithEntity {

    public static final EnumProperty<ResearchTableState> STATE =
            EnumProperty.of("state", ResearchTableState.class);

    public static final DirectionProperty FACING = Properties.HORIZONTAL_FACING;

    public ResearchTableBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.getStateManager().getDefaultState()
                .with(STATE, ResearchTableState.EMPTY)
                .with(FACING, Direction.NORTH));
    }

    @Override
    protected void appendProperties(StateManager.Builder<net.minecraft.block.Block, BlockState> builder) {
        builder.add(STATE, FACING);
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new ResearchTableBlockEntity(pos, state);
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        return this.getDefaultState()
                .with(FACING, ctx.getHorizontalPlayerFacing().getOpposite());
    }

    @Override
    public net.minecraft.block.BlockRenderType getRenderType(BlockState state) {
        return net.minecraft.block.BlockRenderType.MODEL;
    }

    @Override
    public void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState newState, boolean moved) {
        // При разрушении/замене стола выбрасываем содержимое слотов
        if (!state.isOf(newState.getBlock())) {
            BlockEntity blockEntity = world.getBlockEntity(pos);
            if (blockEntity instanceof ResearchTableBlockEntity table) {
                ItemScatterer.spawn(world, pos, (Inventory) table);
                world.updateComparators(pos, this);
            }
            super.onStateReplaced(state, world, pos, newState, moved);
        }
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos,
                              PlayerEntity player, Hand hand, BlockHitResult hit) {

        // =========================
        // DEBUG
        // =========================
        if (!world.isClient && player.isSneaking()) {

            ServerPlayerEntity serverPlayer = (ServerPlayerEntity) player;
            var data = KnowledgeManager.get(serverPlayer);

            var msg = Text.translatable("message.numenology.research.debug_header");
            for (String id : data.getAllSuspected().keySet()) {
                msg.append("\n- ").append(id);
            }

            player.sendMessage(msg, false);

            return ActionResult.SUCCESS;
        }

        if (world.isClient) return ActionResult.SUCCESS;

        BlockEntity be = world.getBlockEntity(pos);
        if (!(be instanceof ResearchTableBlockEntity table)) {
            return ActionResult.PASS;
        }

        // Вставка предметов и закрепление знаний выполняются через GUI
        player.openHandledScreen(table);
        return ActionResult.SUCCESS;
    }
}