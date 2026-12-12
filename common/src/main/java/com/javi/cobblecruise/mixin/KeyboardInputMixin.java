package com.javi.cobblecruise.mixin;

import com.javi.cobblecruise.client.CruiseController;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.KeyboardInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Despues de leer el teclado, aplica la direccion fijada por el piloto automatico (adelante/atras/lados).
 * Minecraft copia forwardImpulse/leftImpulse a LocalPlayer#zza/xxa, que es lo que leen todos los RidingBehaviour de
 * Cobblemon (y lo que el LocalPlayerMixin de Cobblemon envia al servidor en ServerboundUpdateDriverInputPacket).
 */
@Mixin(KeyboardInput.class)
public abstract class KeyboardInputMixin {
	@Inject(method = "tick", at = @At("TAIL"))
	private void sf_cobblecruise$applyCruise(boolean isSneaking, float sneakingSpeedMultiplier, CallbackInfo ci) {
		CruiseController.applyTo((Input) (Object) this);
	}
}
