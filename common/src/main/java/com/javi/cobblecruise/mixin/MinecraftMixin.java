package com.javi.cobblecruise.mixin;

import com.javi.cobblecruise.client.CruiseController;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Tick del cliente comun a los dos loaders (en vez de ClientTickEvents / ClientTickEvent). */
@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
	@Inject(method = "tick", at = @At("TAIL"))
	private void sf_cobblecruise$tick(CallbackInfo ci) {
		CruiseController.onClientTick((Minecraft) (Object) this);
	}
}
