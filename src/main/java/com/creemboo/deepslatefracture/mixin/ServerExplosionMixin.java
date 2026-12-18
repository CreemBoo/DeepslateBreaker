package com.creemboo.deepslatefracture.mixin;

import com.creemboo.deepslatefracture.GlitchWindow;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerExplosion.class)
public abstract class ServerExplosionMixin {
	@Unique private List<BlockPos> deepslateFracture$candidates;
	@Unique private List<BlockState> deepslateFracture$before;

	@Inject(method = "interactWithBlocks", at = @At("HEAD"))
	private void deepslateFracture$before(List<BlockPos> targetBlocks, CallbackInfo ci) {
		ServerExplosion self = (ServerExplosion) (Object) this;
		List<BlockPos> found = GlitchWindow.findCandidates(self.level(), targetBlocks);
		List<BlockState> states = new ArrayList<>();
		for (BlockPos pos : found) states.add(self.level().getBlockState(pos));
		this.deepslateFracture$candidates = found;
		this.deepslateFracture$before = states;
	}

	@Inject(method = "interactWithBlocks", at = @At("RETURN"))
	private void deepslateFracture$after(List<BlockPos> targetBlocks, CallbackInfo ci) {
		List<BlockPos> found = this.deepslateFracture$candidates;
		List<BlockState> states = this.deepslateFracture$before;
		this.deepslateFracture$candidates = null;
		this.deepslateFracture$before = null;
		if (found != null && !found.isEmpty()) {
			GlitchWindow.armDestroyed(((ServerExplosion) (Object) this).level(), found, states);
		}
	}
}
