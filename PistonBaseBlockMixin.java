package com.creemboo.deepslatefracture.mixin;

import com.creemboo.deepslatefracture.DeepslateBreaker;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.SignalGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The bedrock-breaking glitch works because a piston's queued "retract" block event
 * runs on whatever piston is standing in that spot when the event fires, using the
 * NEW piston's facing, and a retracting piston deletes the block in front of it.
 *
 * This hooks that exact moment. When the block being deleted is reinforced deepslate:
 *  - sticky piston facing DOWN onto it  -> it breaks (like bedrock) and drops itself
 *  - anything else (normal pistons, sideways, from below) -> the deepslate holds
 */
@Mixin(PistonBaseBlock.class)
public abstract class PistonBaseBlockMixin {
	@Shadow
	private boolean getNeighborSignal(SignalGetter level, BlockPos pos, Direction pushDirection) {
		throw new AssertionError();
	}

	// 26.3: protected boolean triggerEvent(BlockState state, Level level, BlockPos pos, int b0, int b1)
	@Inject(method = "triggerEvent", at = @At("HEAD"), cancellable = true)
	private void deepslateFracture$glitchedRetract(BlockState state, Level level, BlockPos pos, int b0, int b1,
			CallbackInfoReturnable<Boolean> cir) {
		if (level.isClientSide() || !(level instanceof ServerLevel serverLevel)) return;
		if (b0 != 1 && b0 != 2) return; // only retractions delete the block in front

		Direction facing = state.getValue(PistonBaseBlock.FACING);
		BlockPos target = pos.relative(facing);
		if (level.getBlockState(target).getBlock() != Blocks.REINFORCED_DEEPSLATE) return;

		// A powered piston just goes "headless" here in vanilla and deletes nothing. Leave it alone.
		if (this.getNeighborSignal(level, pos, facing)) return;

		if (!DeepslateBreaker.isValidMachine(state, facing)) {
			// Wrong machine (e.g. the normal-piston bedrock breaker): reinforced deepslate holds.
			cir.setReturnValue(false);
			return;
		}

		// Right machine: the deepslate breaks exactly like bedrock does, but drops itself.
		level.removeBlock(target, false);
		DeepslateBreaker.dropDeepslate(serverLevel, target);

		// Finish the vanilla glitch (the original piston "glitches back" into place).
		// Re-run it as a type-2 retract so the sticky piston doesn't also yank up the block under the deepslate.
		cir.setReturnValue(state.triggerEvent(level, pos, 2, b1));
	}
}
