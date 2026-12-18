package com.creemboo.deepslatefracture;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class GlitchWindow {
	/** How many ticks you have to place the sticky piston after the boom (20 ticks = 1 second). */
	public static final int WINDOW_TICKS = 5;

	private record Armed(long tick, Direction originalFacing) {}

	private static final Map<ServerLevel, Map<BlockPos, Armed>> ARMED = new WeakHashMap<>();

	private GlitchWindow() {}

	public static List<BlockPos> findCandidates(ServerLevel level, List<BlockPos> targets) {
		List<BlockPos> found = new ArrayList<>();
		for (BlockPos pos : targets) {
			BlockState state = level.getBlockState(pos);
			if (state.getBlock() == Blocks.STICKY_PISTON
					&& state.getValue(PistonBaseBlock.EXTENDED)
					&& level.getBlockState(pos.relative(DeepslateBreaker.REQUIRED_FACING)).getBlock() == Blocks.REINFORCED_DEEPSLATE) {
				found.add(pos.immutable());
			}
		}
		return found;
	}

	public static void armDestroyed(ServerLevel level, List<BlockPos> candidates, List<BlockState> before) {
		long now = level.getGameTime();
		Map<BlockPos, Armed> map = ARMED.computeIfAbsent(level, l -> new HashMap<>());
		map.values().removeIf(a -> now - a.tick() > WINDOW_TICKS);
		for (int i = 0; i < candidates.size(); i++) {
			BlockPos pos = candidates.get(i);
			if (level.getBlockState(pos).getBlock() != Blocks.STICKY_PISTON) {
				map.put(pos, new Armed(now, before.get(i).getValue(PistonBaseBlock.FACING)));
			}
		}
	}

	public static void onStickyPistonPlaced(ServerLevel level, BlockPos pos, BlockState state) {
		Map<BlockPos, Armed> map = ARMED.get(level);
		if (map == null) return;
		Armed armed = map.get(pos);
		if (armed == null) return;
		if (level.getGameTime() - armed.tick() > WINDOW_TICKS) {
			map.remove(pos);
			return;
		}
		if (state.getBlock() != Blocks.STICKY_PISTON) return;
		if (state.getValue(PistonBaseBlock.FACING) != DeepslateBreaker.REQUIRED_FACING) return;
		map.remove(pos);
		level.blockEvent(pos, Blocks.STICKY_PISTON, 1, armed.originalFacing().get3DDataValue());
	}
}
