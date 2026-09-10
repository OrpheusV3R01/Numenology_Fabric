package numenology.block.entity;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import numenology.block.ModBlockEntities;
import numenology.block.custom.CubeState;
import numenology.block.custom.DistillationStillBlock;
import numenology.block.custom.HeatingLevel;
import numenology.block.custom.HeatingStationBlock;

public class DistillationStillBlockEntity extends BlockEntity {

    // Хранит тип сырья. "none" - пусто, "apple" - яблочная брага и т.д.
    private String inputType = "none";

    // Флаги наличия фракций в текущей порции сырья
    private boolean hasHead = false;
    private boolean hasBody = false;
    private boolean hasTails = false;

    public DistillationStillBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DISTILLATION_STILL_BE, pos, state);
    }

    public boolean isProcessing() {
        return !this.inputType.equals("none");
    }

    public String getInputType() {
        return this.inputType;
    }

    public void fillStill(String type) {
        this.inputType = type;
        if (type.equals("none")) {
            this.hasHead = false;
            this.hasBody = false;
            this.hasTails = false;
        } else {
            this.hasHead = true;
            this.hasBody = true;
            this.hasTails = true;
        }
        this.markDirty();
        sync();
    }

    public boolean hasFraction(CubeState phase) {
        return switch (phase) {
            case HEAD -> this.hasHead;
            case BODY -> this.hasBody;
            case TAILS -> this.hasTails;
            default -> false;
        };
    }

    public void consumeFraction(CubeState phase) {
        switch (phase) {
            case HEAD -> this.hasHead = false;
            case BODY -> this.hasBody = false;
            case TAILS -> this.hasTails = false;
        }

        // Если выкачали все три фракции — куб пустеет
        if (!this.hasHead && !this.hasBody && !this.hasTails) {
            this.inputType = "none";
        }

        this.markDirty();
        sync();
    }

    private void sync() {
        if (world != null && !world.isClient) {
            world.updateListeners(pos, getCachedState(), getCachedState(), 3);
        }
    }

    public boolean hasHead() { return hasHead; }
    public boolean hasBody() { return hasBody; }
    public boolean hasTails() { return hasTails; }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putString("InputType", this.inputType);
        nbt.putBoolean("HasHead", this.hasHead);
        nbt.putBoolean("HasBody", this.hasBody);
        nbt.putBoolean("HasTails", this.hasTails);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.inputType = nbt.getString("InputType");
        this.hasHead = nbt.getBoolean("HasHead");
        this.hasBody = nbt.getBoolean("HasBody");
        this.hasTails = nbt.getBoolean("HasTails");
    }

    public void updateCubeState(World world, BlockPos pos, BlockState currentCubeState) {
        if (world == null || world.isClient) return;

        BlockPos belowPos = pos.down();
        BlockState belowState = world.getBlockState(belowPos);
        CubeState targetState = CubeState.OFF;

        if (belowState.getBlock() instanceof HeatingStationBlock) {
            HeatingLevel heatLevel = belowState.get(HeatingStationBlock.HEAT_LEVEL);
            targetState = switch (heatLevel) {
                case LOW -> CubeState.HEAD;
                case MEDIUM -> CubeState.BODY;
                case HIGH -> CubeState.TAILS;
            };
        }

        if (currentCubeState.get(DistillationStillBlock.CUBE_STATE) != targetState) {
            world.setBlockState(pos, currentCubeState.with(DistillationStillBlock.CUBE_STATE, targetState), 3);
        }
    }
}