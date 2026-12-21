package com.serilum.snowballsfreezemobs.events;

import com.serilum.collective.functions.EntityFunctions;
import com.serilum.snowballsfreezemobs.config.ConfigHandler;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.WeakHashMap;

public class SnowEvent {
	private static final Map<LivingEntity, Vec3> frozenPositions = new WeakHashMap<>();

	public static float onEntityHurt(Level level, Entity entity, DamageSource damageSource, float damageAmount) {
		if (level.isClientSide()) {
			return damageAmount;
		}

		if (!(damageSource.getDirectEntity() instanceof Snowball)) {
			return damageAmount;
		}

		if (entity instanceof Player) {
			return damageAmount;
		}

		EntityFunctions.addPotionEffect(entity, MobEffects.BLINDNESS, ConfigHandler.freezeTimeMs);
		frozenPositions.put((LivingEntity)entity, entity.position());
		return 0.0F;
	}

	public static void onLivingUpdate(Level level, Entity entity) {
		if (level.isClientSide()) {
			return;
		}

		if (!(entity instanceof LivingEntity livingEntity)) {
			return;
		}

		if (livingEntity.getEffect(MobEffects.BLINDNESS) != null) {
			if (frozenPositions.containsKey(livingEntity)) {
				Vec3 frozenPosition = frozenPositions.get(livingEntity);
				livingEntity.teleportTo(frozenPosition.x, livingEntity.getY(), frozenPosition.z);
			}
		}
		else if (frozenPositions.containsKey(livingEntity)) {
			frozenPositions.remove(livingEntity);
		}
	}
}
