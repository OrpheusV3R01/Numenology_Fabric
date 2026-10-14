package numenology.entity;

import net.minecraft.entity.AreaEffectCloudEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.Item;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import numenology.item.ModItems;
import numenology.item.custom.PoisonVialItem;

public class PoisonBottleEntity extends ThrownItemEntity {
    private PoisonVialItem.PoisonType poisonType = PoisonVialItem.PoisonType.NUMBNESS;

    public PoisonBottleEntity(EntityType<? extends ThrownItemEntity> entityType, World world) {
        super(entityType, world);
    }

    public PoisonBottleEntity(World world, LivingEntity owner, PoisonVialItem.PoisonType type) {
        super(EntityType.SNOWBALL, owner, world); // Или твой кастомный EntityType
        this.poisonType = type;
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.NUMBNESS_POISON;
    }

    @Override
    protected void onCollision(HitResult hitResult) {
        super.onCollision(hitResult);
        if (!this.getWorld().isClient) {
            World world = this.getWorld();

            // 1. Звук разбития склянки
            world.playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.BLOCK_GLASS_BREAK, SoundCategory.NEUTRAL, 1.0F, 0.9F);

            // 2. Вязкая лужа (замедление + запрет прыжков в радиусе 4.5 блоков)
            Box splashArea = new Box(this.getBlockPos()).expand(4.5, 1.5, 4.5);
            for (LivingEntity entity : world.getNonSpectatingEntities(LivingEntity.class, splashArea)) {
                // Прямой эффект как от блока мёда (жесткое замедление)
                entity.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 160, 3)); // Slowness IV
                entity.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 160, 128)); // Уровень 128 в MC полностью отключает прыжок!

                // Специфический эффект состава
                if (this.poisonType == PoisonVialItem.PoisonType.NUMBNESS) {
                    entity.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 200, 1));
                } else if (this.poisonType == PoisonVialItem.PoisonType.CLOUDED_GAZE) {
                    entity.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 120, 0));
                    entity.addStatusEffect(new StatusEffectInstance(StatusEffects.WITHER, 160, 0));
                }
            }

            // 3. Визуальное стелющееся оседающее облако сивушных масел
            AreaEffectCloudEntity cloud = new AreaEffectCloudEntity(world, this.getX(), this.getY(), this.getZ());
            cloud.setRadius(4.5F);
            cloud.setDuration(160); // 8 секунд
            cloud.setColor(0x3B3923); // Грязно-масляный оттенок
            world.spawnEntity(cloud);

            this.discard();
        }
    }
}