package numenology.block.entity;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.mob.EndermiteEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.SilverfishEntity;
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
            Box box = new Box(pos).expand(16.0); // Широкий куб для поиска…
            double centerX = pos.getX() + 0.5;
            double centerY = pos.getY() + 0.5;
            double centerZ = pos.getZ() + 0.5;
            double radiusSq = 16.0 * 16.0;       // …и точная сфера радиусом 16

            if (entity.aromaType == AromaOilItem.AromaType.RADIANT_MEADOWS) {
                // Приманивание скота и пчёл к точке нанесения.
                // BeeEntity наследует AnimalEntity, поэтому отдельный проход по пчёлам
                // обрабатывал их дважды — убран.
                for (AnimalEntity animal : world.getNonSpectatingEntities(AnimalEntity.class, box)) {
                    if (animal.squaredDistanceTo(centerX, centerY, centerZ) > radiusSq) {
                        continue;
                    }
                    animal.getNavigation().startMovingTo(centerX, pos.getY(), centerZ, 1.25);
                }
            } else if (entity.aromaType == AromaOilItem.AromaType.BANE_OF_ARTHROPODS) {
                // Отпугивание членистоногих со сбросом боевого агро.
                for (MobEntity arthropod : world.getNonSpectatingEntities(MobEntity.class, box)) {
                    if (!isArthropod(arthropod)) {
                        continue;
                    }
                    if (arthropod.squaredDistanceTo(centerX, centerY, centerZ) > radiusSq) {
                        continue;
                    }

                    arthropod.setTarget(null); // Прерываем преследование игрока

                    double dx = arthropod.getX() - centerX;
                    double dz = arthropod.getZ() - centerZ;
                    // Стоящего ровно в центре уводим в случайную сторону,
                    // иначе цель совпадёт с текущей позицией и моб замрёт.
                    if (dx * dx + dz * dz < 0.01D) {
                        dx = 1.0D;
                        dz = 0.0D;
                    }

                    arthropod.getNavigation().startMovingTo(
                            arthropod.getX() + dx * 2.0,
                            arthropod.getY(),
                            arthropod.getZ() + dz * 2.0,
                            1.4
                    );
                }
            }
        }
    }

    /**
     * Членистоногие, на которых действует «Бич членистоногих».
     * В 1.20.1 нет тега EntityTypeTags.ARTHROPOD, поэтому перечисляем классы явно.
     * CaveSpiderEntity покрывается через SpiderEntity.
     */
    private static boolean isArthropod(MobEntity mob) {
        return mob instanceof SpiderEntity
                || mob instanceof SilverfishEntity
                || mob instanceof EndermiteEntity
                || mob instanceof BeeEntity;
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