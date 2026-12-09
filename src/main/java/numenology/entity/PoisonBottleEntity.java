package numenology.entity;

import net.minecraft.entity.AreaEffectCloudEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.Item;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import numenology.effect.ModEffects;
import numenology.item.ModItems;
import numenology.item.custom.PoisonVialItem;

public class PoisonBottleEntity extends ThrownItemEntity {
    private static final String POISON_TYPE_KEY = "PoisonType";
    private static final int CLOUD_DURATION = 160;      // 8 секунд
    private static final float CLOUD_RADIUS = 4.5F;

    private PoisonVialItem.PoisonType poisonType = PoisonVialItem.PoisonType.NUMBNESS;

    public PoisonBottleEntity(EntityType<? extends ThrownItemEntity> entityType, World world) {
        super(entityType, world);
    }

    public PoisonBottleEntity(World world, LivingEntity owner, PoisonVialItem.PoisonType type) {
        super(ModEntities.POISON_BOTTLE, owner, world);
        this.poisonType = type;
    }

    public PoisonVialItem.PoisonType getPoisonType() {
        return this.poisonType;
    }

    @Override
    protected Item getDefaultItem() {
        // Всегда NUMBNESS: для CLOUDED_GAZE трекер предмета обновится через setItem(),
        // а клиент не должен зависеть от серверного poisonType при отрисовке.
        return ModItems.NUMBNESS_POISON;
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putString(POISON_TYPE_KEY, this.poisonType.getId());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.contains(POISON_TYPE_KEY)) {
            this.poisonType = PoisonVialItem.byId(nbt.getString(POISON_TYPE_KEY));
        }
    }

    @Override
    protected void onCollision(HitResult hitResult) {
        super.onCollision(hitResult);
        if (this.getWorld().isClient) {
            return;
        }

        World world = this.getWorld();

        // 1. Звук разбития склянки
        world.playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.BLOCK_GLASS_BREAK, SoundCategory.NEUTRAL, 1.0F, 0.9F);

        // 2. Прямое попадание: мгновенно накрываем всех, кто оказался в радиусе
        Box splashArea = new Box(this.getBlockPos()).expand(CLOUD_RADIUS, 1.5, CLOUD_RADIUS);
        for (LivingEntity entity : world.getNonSpectatingEntities(LivingEntity.class, splashArea)) {
            this.applyDirectHitEffects(entity);
        }

        // 3. Лужа живёт всё время действия облака и травит каждого, кто в неё входит.
        //    AreaEffectCloudEntity сам переприменяет эффекты (reapplicationDelay),
        //    поэтому ранее эффект срабатывал только в момент разбития склянки.
        AreaEffectCloudEntity cloud = new AreaEffectCloudEntity(world, this.getX(), this.getY(), this.getZ());
        cloud.setRadius(CLOUD_RADIUS);
        cloud.setDuration(CLOUD_DURATION);
        // У облака по умолчанию waitTime = 20 тиков: первую секунду оно «спит»
        // и не травит вошедших. Для лужи яда это выглядит как баг.
        cloud.setWaitTime(0);
        cloud.setColor(0x3B3923); // Грязно-масляный оттенок
        cloud.setParticleType(ParticleTypes.ENTITY_EFFECT);
        if (this.getOwner() instanceof LivingEntity owner) {
            cloud.setOwner(owner);
        }
        this.addCloudEffects(cloud);
        world.spawnEntity(cloud);

        this.discard();
    }

    /** Эффекты прямого попадания — чуть дольше, чем у лужи. */
    private void applyDirectHitEffects(LivingEntity entity) {
        if (this.poisonType == PoisonVialItem.PoisonType.NUMBNESS) {
            // «Оцепенение» — свой эффект: замедление и запрет прыжка, плюс Слабость.
            entity.addStatusEffect(new StatusEffectInstance(ModEffects.NUMBNESS, 160, 0));
            entity.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 200, 1));
        } else {
            // «Туманный взор» — слепота и иссушение, оцепенения у него нет.
            entity.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 120, 0));
            entity.addStatusEffect(new StatusEffectInstance(StatusEffects.WITHER, 160, 0));
        }
    }

    /** Эффекты лужи: короткие, потому что переприменяются, пока цель стоит в облаке. */
    private void addCloudEffects(AreaEffectCloudEntity cloud) {
        if (this.poisonType == PoisonVialItem.PoisonType.NUMBNESS) {
            cloud.addEffect(new StatusEffectInstance(ModEffects.NUMBNESS, 60, 0));
            cloud.addEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 80, 1));
        } else {
            cloud.addEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 60, 0));
            cloud.addEffect(new StatusEffectInstance(StatusEffects.WITHER, 80, 0));
        }
    }
}
