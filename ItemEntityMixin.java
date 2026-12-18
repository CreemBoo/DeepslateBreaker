package com.creemboo.deepslatefracture.mixin;

import com.creemboo.deepslatefracture.DeepslateBreaker;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The reinforced deepslate dropped by a detonation can't be destroyed by explosions. */
@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin {
	// 26.3: public final boolean hurtServer(ServerLevel, DamageSource, float)
	@Inject(method = "hurtServer", at = @At("HEAD"), cancellable = true)
	private void deepslateFracture$blastproof(ServerLevel level, DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir) {
		ItemEntity self = (ItemEntity) (Object) this;
		if (source.is(DamageTypeTags.IS_EXPLOSION) && self.entityTags().contains(DeepslateBreaker.BLASTPROOF_TAG)) {
			cir.setReturnValue(false);
		}
	}
}
