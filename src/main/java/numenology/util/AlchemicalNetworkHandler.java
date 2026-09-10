package numenology.util;

import net.minecraft.block.BlockState;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import numenology.block.custom.AlchemicalComponent;
import numenology.block.custom.AlchemicalPipeBlock;
import numenology.block.custom.CubeState;
import numenology.block.custom.DistillationStillBlock;
import numenology.block.custom.DrainTapBlock;

import java.util.HashSet;
import java.util.Set;

public class AlchemicalNetworkHandler {

    public static BlockPos findActiveStill(World world, BlockPos tapPos, BlockState tapState) {
        if (world.isClient) return null;

        // Краник забирает жидкость СЗАДИ своего направления FACING
        Direction connectDir = tapState.get(DrainTapBlock.FACING).getOpposite();
        BlockPos startSearch = tapPos.offset(connectDir);

        Set<BlockPos> visited = new HashSet<>();
        return scanNext(world, startSearch, visited, connectDir.getOpposite());
    }

    private static BlockPos scanNext(World world, BlockPos currentPos, Set<BlockPos> visited, Direction cameFrom) {
        // Ограничение длины цепи и защита от петель
        if (visited.contains(currentPos) || visited.size() > 64) {
            return null;
        }
        visited.add(currentPos);

        BlockState state = world.getBlockState(currentPos);

        if (!(state.getBlock() instanceof AlchemicalComponent)) {
            return null;
        }

        // ИЗМЕНЕНИЕ: Если дошли до куба — возвращаем его позицию ВСЕГДА!
        // Мы проверим его состояние (нагрев и сырьё) позже прямо в кранике.
        if (state.getBlock() instanceof DistillationStillBlock) {
            return currentPos;
        }

        // Проверка соединений трубы
        if (state.getBlock() instanceof AlchemicalPipeBlock) {
            BooleanProperty cameFromProp = AlchemicalPipeBlock.FACING_PROPERTIES.get(cameFrom);
            if (cameFromProp != null && state.contains(cameFromProp)) {
                if (!state.get(cameFromProp)) {
                    return null;
                }
            }
        }

        // Проверяем выходы в другие стороны
        for (Direction dir : Direction.values()) {
            if (dir == cameFrom) continue;

            if (state.getBlock() instanceof AlchemicalPipeBlock) {
                BooleanProperty dirProp = AlchemicalPipeBlock.FACING_PROPERTIES.get(dir);
                if (dirProp != null && state.contains(dirProp)) {
                    if (!state.get(dirProp)) continue;
                }
            }

            BlockPos neighborPos = currentPos.offset(dir);
            BlockState neighborState = world.getBlockState(neighborPos);

            if (neighborState.getBlock() instanceof AlchemicalComponent) {
                BlockPos foundStill = scanNext(world, neighborPos, visited, dir.getOpposite());
                if (foundStill != null) {
                    return foundStill;
                }
            }
        }

        return null;
    }
}