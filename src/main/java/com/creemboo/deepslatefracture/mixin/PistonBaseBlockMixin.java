package com.creemboo.deepslatefracture.mixin;

import com.creemboo.deepslatefracture.DeepslateBreaker;
import com.creemboo.deepslatefracture.GlitchWindow;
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
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PistonBaseBlock.class)
public abstract class PistonBaseBlockMixin {
	@Shadow
	private boolean getNeighborSignal(SignalGetter level, BlockPos pos, Direction pushDirection) {
		throw new AssertionError();
	}

	@Inject(method = "triggerEvent", at = @At("HEAD"), cancellable = true)
	private void deepslateFracture$glitchedRetract(BlockState state, Level level, BlockPos pos, int b0, int b1,
			CallbackInfoReturnable<Boolean> cir) {
		if (level.isClientSide() || !(level instanceof ServerLevel serverLevel)) return;
		if (b0 != 1 && b0 != 2) return;

		Direction facing = state.getValue(PistonBaseBlock.FACING);
		BlockPos target = pos.relative(facing);
		if (level.getBlockState(target).getBlock() != Blocks.REINFORCED_DEEPSLATE) return;

		if (this.getNeighborSignal(level, pos, facing)) return;

		if (!DeepslateBreaker.isValidMachine(state, facing)) {
			cir.setReturnValue(false);
			return;
		}

		level.removeBlock(target, false);
		DeepslateBreaker.dropDeepslate(serverLevel, target);
		cir.setReturnValue(state.triggerEvent(level, pos, 2, b1));
	}

	@Inject(method = "onPlace", at = @At("HEAD"))
	private void deepslateFracture$placedInWindow(BlockState state, Level level, BlockPos pos, BlockState oldState,
			boolean movedByPiston, CallbackInfo ci) {
		if (!movedByPiston && level instanceof ServerLevel serverLevel) {
			GlitchWindow.onStickyPistonPlaced(serverLevel, pos, state);
		}
	}
}
