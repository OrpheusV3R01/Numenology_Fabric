package numenology.block.entity;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.mob.SpiderEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.BeeEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import numenology.block.ModBlockEntities;
import numenology.item.custom.AromaOilItem;
import org.jetbrains.annotations.Nullable;

public class AromaOilBlockEntity extends BlockEntity {
    private AromaOilItem.AromaType aromaType = AromaOilItem.AromaType.RADIANT_MEADOWS;
    private int lifetime = 3600; // 3 минуты (3600 тиков)

    public AromaOilBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.AROMA_OIL_BE, pos, state);
    }

    public void setAromaType(AromaOilItem.AromaType type) {
        this.aromaType = type;
        markDirty();
        if (this.world != null) {
            this.world.updateListeners(this.pos, getCachedState(), getCachedState(), Block.NOTIFY_LISTENERS);
        }
    }

    public AromaOilItem.AromaType getAromaType() {
        return this.aromaType;
    }

    public static void tick(World world, BlockPos pos, BlockState state, AromaOilBlockEntity entity) {
        // Клиентская часть: отображение частиц в зоне нанесения
        if (world.isClient) {
            double x = pos.getX() + 0.5;
            double y = pos.getY() + 0.1;
            double z = pos.getZ() + 0.5;

            if (entity.aromaType == AromaOilItem.AromaType.RADIANT_MEADOWS) {
                if (world.random.nextFloat() < 0.25F) {
                    world.addParticle(
                            ParticleTypes.HAPPY_VILLAGER,
                            x + (world.random.nextDouble() - 0.5) * 0.8,
                            y,
                            z + (world.random.nextDouble() - 0.5) * 0.8,
                            0.0, 0.02, 0.0
                    );
                }
            } else if (entity.aromaType == AromaOilItem.AromaType.BANE_OF_ARTHROPODS) {
                if (world.random.nextFloat() < 0.25F) {
                    world.addParticle(
                            ParticleTypes.ENTITY_EFFECT,
                            x + (world.random.nextDouble() - 0.5) * 0.8,
                            y,
                            z + (world.random.nextDouble() - 0.5) * 0.8,
                            0.1, 0.02, 0.1
                    );
                }
            }
            return;
        }

        // Серверная часть: отсчет времени действия
        entity.lifetime--;
        if (entity.lifetime <= 0) {
            world.removeBlock(pos, false);
            return;
        }

        // Сканирование мобов раз в секунду (каждые 20 тиков)
        if (entity.lifetime % 20 == 0) {
            Box box = new Box(pos).expand(16.0); // Радиус 16 блоков

            if (entity.aromaType == AromaOilItem.AromaType.RADIANT_MEADOWS) {
                // Приманивание скота и пчёл к точке нанесения
                for (AnimalEntity animal : world.getNonSpectatingEntities(AnimalEntity.class, box)) {
                    animal.getNavigation().startMovingTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 1.25);
                }
                for (BeeEntity bee : world.getNonSpectatingEntities(BeeEntity.class, box)) {
                    bee.getNavigation().startMovingTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 1.25);
                }
            } else if (entity.aromaType == AromaOilItem.AromaType.BANE_OF_ARTHROPODS) {
                // Отпугивание пауков со сбросом боевого агро
                for (SpiderEntity spider : world.getNonSpectatingEntities(SpiderEntity.class, box)) {
                    spider.setTarget(null); // Прерываем преследование игрока
                    double dx = spider.getX() - (pos.getX() + 0.5);
                    double dz = spider.getZ() - (pos.getZ() + 0.5);
                    spider.getNavigation().startMovingTo(spider.getX() + dx * 2.0, spider.getY(), spider.getZ() + dz * 2.0, 1.4);
                }
            }
        }
    }

    @Override
    public void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putString("AromaType", this.aromaType.name());
        nbt.putInt("Lifetime", this.lifetime);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("AromaType")) {
            try {
                this.aromaType = AromaOilItem.AromaType.valueOf(nbt.getString("AromaType"));
            } catch (IllegalArgumentException ignored) {}
        }
        if (nbt.contains("Lifetime")) {
            this.lifetime = nbt.getInt("Lifetime");
        }
    }

    @Nullable
    @Override
    public Packet<ClientPlayPacketListener> toUpdatePacket() {
        return BlockEntityUpdateS2CPacket.create(this);
    }

    @Override
    public NbtCompound toInitialChunkDataNbt() {
        return createNbt();
    }
}