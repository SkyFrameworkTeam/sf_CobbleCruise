package com.javi.cobblecruise.fabric;

import com.javi.cobblecruise.CobbleCruise;
import com.javi.cobblecruise.client.CruiseKeys;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.loader.api.FabricLoader;

public class CobbleCruiseFabric implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		CobbleCruise.init(FabricLoader.getInstance().getConfigDir());
		KeyBindingHelper.registerKeyBinding(CruiseKeys.TOGGLE);
	}
}
