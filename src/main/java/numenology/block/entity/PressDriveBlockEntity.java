package numenology.block.entity;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;
import numenology.block.custom.PressHeadType;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;
import numenology.block.ModBlockEntities;

public class PressDriveBlockEntity extends BlockEntity implements GeoBlockEntity {

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    // Анимация удара
    private static final RawAnimation STRIKE_ANIM = RawAnimation.begin().thenPlay("animation.press.strike");

    public PressDriveBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PRESS_DRIVE_BE, pos, state);
    }

    // Метод, который мы вызываем из блока при редстоун-сигнале
    public void triggerStrike() {
        // triggerAnim автоматически синхронизирует анимацию с клиентом
        triggerAnim("controller", "strike");
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "controller", 0, state -> {
            // Базовое состояние - ничего не делаем, ждем триггера
            return state.setAndContinue(RawAnimation.begin());
        }).triggerableAnim("strike", STRIKE_ANIM)); // Регистрируем триггер "strike"
    }

    // --- ДОБАВЛЯЕМ СЮДА ПЕРЕМЕННУЮ ---
    private PressHeadType headType = PressHeadType.NONE;

    public PressHeadType getHeadType() {
        return headType;
    }

    public void setHeadType(PressHeadType headType) {
        this.headType = headType;
        this.markDirty(); // Говорим игре, что данные изменились и их нужно сохранить
    }

    // --- СОХРАНЕНИЕ И ЗАГРУЗКА ИЗ ПАМЯТИ (NBT) ---
    @Override
    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putString("HeadType", this.headType.name());
    }

    @Override
    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("HeadType")) {
            this.headType = PressHeadType.valueOf(nbt.getString("HeadType"));
        }
    }

    // --- СИНХРОНИЗАЦИЯ С КЛИЕНТОМ (ДЛЯ РЕНДЕРА) ---
    @Nullable
    @Override
    public net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket toUpdatePacket() {
        return net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket.create(this);
    }

    @Override
    public net.minecraft.nbt.NbtCompound toInitialChunkDataNbt() {
        return createNbt();
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}