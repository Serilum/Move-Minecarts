package com.serilum.moveminecarts.events;

import com.serilum.moveminecarts.config.ConfigHandler;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.ContainerEntity;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;

public class MinecartEvent {
	private static final HashMap<String, Entity> pickedUpMinecarts = new HashMap<String, Entity>();
	private static final HashMap<String, Boolean> playerStoodUp = new HashMap<String, Boolean>();

	public static void onPlayerTick(ServerLevel serverLevel, ServerPlayer player) {
		String playerName = player.getName().getString();
		if (!pickedUpMinecarts.containsKey(playerName)) {
			return;
		}

		Entity pickedUpMinecart = pickedUpMinecarts.get(playerName);
		for (Entity passenger : pickedUpMinecart.getPassengers()) {
			if (passenger.is(player)) {
				pickedUpMinecarts.remove(playerName);
				return;
			}
		}

		boolean stoodUp = playerStoodUp.getOrDefault(playerName, false);
		if (!stoodUp) {
			if (!player.isCrouching()) {
				playerStoodUp.put(playerName, true);
			}
		}
		else {
			if (player.isCrouching()) {
				pickedUpMinecarts.remove(playerName);
				playerStoodUp.remove(playerName);
				return;
			}
		}

		Vec3 look = player.getLookAngle();
		float distance = 2.0F;
		double dx = player.getX() + (look.x * distance);
		double dy = player.getY() + player.getEyeHeight();
		if (ConfigHandler.carriedMinecartFollowsLookPitch) {
			dy = Math.max(player.getY(), dy + (look.y * distance));
		}

		double dz = player.getZ() + (look.z * distance);
		pickedUpMinecart.setPos(dx, dy, dz);
		pickedUpMinecart.setDeltaMovement(Vec3.ZERO);
		pickedUpMinecart.resetFallDistance();
	}

	public static InteractionResult onMinecartClick(Player player, Level level, InteractionHand hand, Entity target, EntityHitResult hitResult) {
		if (!(target instanceof AbstractMinecart)) {
			return InteractionResult.PASS;
		}

		if (level.isClientSide() || !hand.equals(InteractionHand.MAIN_HAND)) {
			return InteractionResult.PASS;
		}

		String playerName = player.getName().getString();
		if (target.equals(pickedUpMinecarts.get(playerName))) {
			return InteractionResult.SUCCESS;
		}

		if (!player.isCrouching()) {
			return InteractionResult.PASS;
		}

		boolean isStorageMinecart = target instanceof ContainerEntity;
		if (isStorageMinecart && ConfigHandler.onlyCarryStorageMinecartsWithEmptyHand && !player.getMainHandItem().isEmpty()) {
			return InteractionResult.PASS;
		}

		pickedUpMinecarts.put(playerName, target);
		playerStoodUp.put(playerName, false);

		return InteractionResult.SUCCESS;
	}
}
