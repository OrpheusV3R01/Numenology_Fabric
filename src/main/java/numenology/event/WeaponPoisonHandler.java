package numenology.event;

import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import numenology.effect.ModEffects;

public class WeaponPoisonHandler {
    public static void register() {
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClient() || !(entity instanceof LivingEntity target)) {
                return ActionResult.PASS;
            }

            // Не травим мёртвую или неуязвимую цель — иначе заряд сгорает впустую.
            if (target.isDead() || target.isInvulnerable()) {
                return ActionResult.PASS;
            }

            ItemStack weapon = player.getMainHandStack();
            if (weapon.hasNbt() && weapon.getNbt().contains("NumenologyPoison")) {
                var poisonNbt = weapon.getNbt().getCompound("NumenologyPoison");
                String type = poisonNbt.getString("Type");
                int charges = poisonNbt.getInt("Charges");

                // Защита от старых сохранений с нулевым зарядом.
                if (charges <= 0) {
                    weapon.getNbt().remove("NumenologyPoison");
                    return ActionResult.PASS;
                }

                // Применяем эффекты в зависимости от типа яда
                applyPoisonToTarget(target, type);

                // Звук шлепка/разъедания при ударе отравленным клинком
                world.playSound(null, target.getX(), target.getY(), target.getZ(),
                        SoundEvents.ENTITY_SLIME_ATTACK, SoundCategory.PLAYERS, 0.5F, 0.8F);

                // Расход зарядов
                charges--;
                if (charges <= 0) {
                    weapon.getNbt().remove("NumenologyPoison");
                    // Звук полного истощения яда с клинка
                    world.playSound(null, player.getX(), player.getY(), player.getZ(),
                            SoundEvents.ITEM_BUCKET_EMPTY, SoundCategory.PLAYERS, 0.6F, 1.4F);
                } else {
                    poisonNbt.putInt("Charges", charges);
                }
            }

            return ActionResult.PASS;
        });
    }

    private static void applyPoisonToTarget(LivingEntity target, String type) {
        if ("numbness".equals(type)) {
            // Яд «Оцепенение»: эффект Numbness (замедление + запрет прыжка) + Слабость
            target.addStatusEffect(new StatusEffectInstance(ModEffects.NUMBNESS, 140, 0));
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 140, 1));
        } else if ("clouded_gaze".equals(type)) {
            // Яд «Туманный взор»: Слепота (сбрасывает агро через миксин) + Иссушение (обход иммунитета нежити)
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 100, 0));
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.WITHER, 100, 0));
        }
    }
}
