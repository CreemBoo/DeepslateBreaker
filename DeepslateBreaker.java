package com.creemboo.deepslatefracture;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;

/**
 * Reinforced deepslate breaker.
 *
 * Same trick and same timing as the bedrock-breaking glitch, different machine:
 *  - it only works with STICKY pistons (the normal-piston bedrock breaker does nothing), and
 *  - only from on top: the sticky piston you swap in must face DOWN into the reinforced deepslate.
 */
public final class DeepslateBreaker {
	/** Which way the swapped-in piston has to face. DOWN = machine is built on top of the block. */
	public static final Direction REQUIRED_FACING = Direction.DOWN;
	/** Item-entity tag that makes the dropped block immune to explosions. */
	public static final String BLASTPROOF_TAG = "deepslate_fracture.blastproof";

	private DeepslateBreaker() {}

	public static boolean isValidMachine(BlockState piston, Direction facing) {
		return piston.getBlock() == Blocks.STICKY_PISTON && facing == REQUIRED_FACING;
	}

	/** Drops the block like a normal block drop, but leftover TNT can't blow the item up. */
	public static void dropDeepslate(ServerLevel level, BlockPos pos) {
		if (!level.getGameRules().get(GameRules.BLOCK_DROPS)) return;
		double x = pos.getX() + 0.5D + (level.getRandom().nextDouble() - 0.5D) * 0.5D;
		double y = pos.getY() + 0.25D;
		double z = pos.getZ() + 0.5D + (level.getRandom().nextDouble() - 0.5D) * 0.5D;
		ItemEntity drop = new ItemEntity(level, x, y, z, new ItemStack(Items.REINFORCED_DEEPSLATE));
		drop.setDefaultPickUpDelay();
		drop.addTag(BLASTPROOF_TAG);
		level.addFreshEntity(drop);
	}
}
