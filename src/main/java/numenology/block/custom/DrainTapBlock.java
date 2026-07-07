package numenology.block.custom;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;

public class DrainTapBlock extends Block implements AlchemicalComponent {
    public static final DirectionProperty FACING = HorizontalFacingBlock.FACING;

    // Примерные хитбоксы краника в зависимости от направления крепления
    private static final VoxelShape NORTH_SHAPE = Block.createCuboidShape(5, 4, 10, 11, 11, 16);
    private static final VoxelShape EAST_SHAPE = Block.createCuboidShape(0, 4, 5, 6, 11, 11);
    private static final VoxelShape SOUTH_SHAPE = Block.createCuboidShape(5, 4, 0, 11, 11, 6);
    private static final VoxelShape WEST_SHAPE = Block.createCuboidShape(10, 4, 5, 16, 11, 11);

    public DrainTapBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.stateManager.getDefaultState().with(FACING, Direction.NORTH));
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        switch (state.get(FACING)) {
            case EAST -> { return EAST_SHAPE; }
            case SOUTH -> { return SOUTH_SHAPE; }
            case WEST -> { return WEST_SHAPE; }
            default -> { return NORTH_SHAPE; }
        }
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        // Установка краника лицом к игроку
        return this.getDefaultState().with(FACING, ctx.getHorizontalPlayerFacing().getOpposite());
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
        builder.add(FACING);
    }
}