package com.javi.cobblecruise.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

/** La tecla se crea aqui; cada loader solo la registra (KeyBindingHelper en Fabric, RegisterKeyMappingsEvent en NeoForge). */
public final class CruiseKeys {
	public static final String CATEGORY = "key.categories.sf_cobblecruise";

	/** Por defecto U: libre en los modpacks de Cobblemon revisados (la R es "lanzar Pokemon" de Cobblemon). */
	public static final KeyMapping TOGGLE = new KeyMapping("key.sf_cobblecruise.toggle", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_U, CATEGORY);

	private CruiseKeys() {
	}
}
