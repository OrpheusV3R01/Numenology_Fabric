package numenology.block.custom;

import net.minecraft.block.*;
import net.minecraft.entity.ai.pathing.NavigationType;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;
import numenology.block.ModBlocks;

import java.util.HashMap;
import java.util.Map;

/**
 * Класс алхимической трубы, теперь официально являющийся частью
 * алхимической цепи благодаря интерфейсу AlchemicalComponent.
 */
public class AlchemicalPipeBlock extends Block implements AlchemicalComponent {
    public static final BooleanProperty NORTH = Properties.NORTH;
    public static final BooleanProperty EAST = Properties.EAST;
    public static final BooleanProperty SOUTH = Properties.SOUTH;
    public static final BooleanProperty WEST = Properties.WEST;
    public static final BooleanProperty UP = Properties.UP;
    public static final BooleanProperty DOWN = Properties.DOWN;

    public static final Map<Direction, BooleanProperty> FACING_PROPERTIES = new HashMap<>() {{
        put(Direction.NORTH, NORTH);
        put(Direction.EAST, EAST);
        put(Direction.SOUTH, SOUTH);
        put(Direction.WEST, WEST);
        put(Direction.UP, UP);
        put(Direction.DOWN, DOWN);
    }};

    private static final VoxelShape CORE_SHAPE = Block.createCuboidShape(5, 5, 5, 11, 11, 11);
    private static final VoxelShape NORTH_SHAPE = Block.createCuboidShape(5, 5, 0, 11, 11, 5);
    private static final VoxelShape EAST_SHAPE = Block.createCuboidShape(11, 5, 5, 16, 11, 11);
    private static final VoxelShape SOUTH_SHAPE = Block.createCuboidShape(5, 5, 11, 11, 11, 16);
    private static final VoxelShape WEST_SHAPE = Block.createCuboidShape(0, 5, 5, 5, 11, 11);
    private static final VoxelShape UP_SHAPE = Block.createCuboidShape(5, 11, 5, 11, 16, 11);
    private static final VoxelShape DOWN_SHAPE = Block.createCuboidShape(5, 0, 5, 11, 5, 11);

    private final VoxelShape[] shapeCache;

    public AlchemicalPipeBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.stateManager.getDefaultState()
                .with(NORTH, false)
                .with(EAST, false)
                .with(SOUTH, false)
                .with(WEST, false)
                .with(UP, false)
                .with(DOWN, false));
        this.shapeCache = this.makeShapeCache();
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(NORTH, EAST, SOUTH, WEST, UP, DOWN);
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        return this.getCurrentState(ctx.getWorld(), ctx.getBlockPos());
    }

    public BlockState getCurrentState(WorldView world, BlockPos pos) {
        return this.getDefaultState()
                .with(NORTH, this.canConnectTo(world, pos.north(), Direction.NORTH))
                .with(EAST, this.canConnectTo(world, pos.east(), Direction.EAST))
                .with(SOUTH, this.canConnectTo(world, pos.south(), Direction.SOUTH))
                .with(WEST, this.canConnectTo(world, pos.west(), Direction.WEST))
                .with(UP, this.canConnectTo(world, pos.up(), Direction.UP))
                .with(DOWN, this.canConnectTo(world, pos.down(), Direction.DOWN));
    }

    private boolean canConnectTo(WorldView world, BlockPos pos, Direction direction) {
        BlockState state = world.getBlockState(pos);
        // Труба может соединяться с ЛЮБЫМ блоком, реализующим интерфейс AlchemicalComponent
        return state.getBlock() instanceof AlchemicalComponent;
    }

    @Override
    public BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState neighborState, WorldAccess world, BlockPos pos, BlockPos neighborPos) {
        BooleanProperty property = FACING_PROPERTIES.get(direction);
        if (property != null) {
            return state.with(property, this.canConnectTo(world, neighborPos, direction));
        }
        return super.getStateForNeighborUpdate(state, direction, neighborState, world, pos, neighborPos);
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return this.shapeCache[this.getShapeIndex(state)];
    }

    private int getShapeIndex(BlockState state) {
        int index = 0;
        if (state.get(NORTH)) index |= 1;
        if (state.get(EAST)) index |= 2;
        if (state.get(SOUTH)) index |= 4;
        if (state.get(WEST)) index |= 8;
        if (state.get(UP)) index |= 16;
        if (state.get(DOWN)) index |= 32;
        return index;
    }

    private VoxelShape[] makeShapeCache() {
        VoxelShape[] cache = new VoxelShape[64];
        for (int i = 0; i < 64; ++i) {
            VoxelShape shape = CORE_SHAPE;
            if ((i & 1) != 0) shape = VoxelShapes.union(shape, NORTH_SHAPE);
            if ((i & 2) != 0) shape = VoxelShapes.union(shape, EAST_SHAPE);
            if ((i & 4) != 0) shape = VoxelShapes.union(shape, SOUTH_SHAPE);
            if ((i & 8) != 0) shape = VoxelShapes.union(shape, WEST_SHAPE);
            if ((i & 16) != 0) shape = VoxelShapes.union(shape, UP_SHAPE);
            if ((i & 32) != 0) shape = VoxelShapes.union(shape, DOWN_SHAPE);
            cache[i] = shape;
        }
        return cache;
    }

}