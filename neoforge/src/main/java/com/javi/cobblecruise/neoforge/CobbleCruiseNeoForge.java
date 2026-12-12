package com.javi.cobblecruise.neoforge;

import com.javi.cobblecruise.CobbleCruise;
import com.javi.cobblecruise.client.CruiseKeys;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;

@Mod(value = CobbleCruise.MOD_ID, dist = Dist.CLIENT)
public class CobbleCruiseNeoForge {
	public CobbleCruiseNeoForge(IEventBus modBus) {
		CobbleCruise.init(FMLPaths.CONFIGDIR.get());
		modBus.addListener((RegisterKeyMappingsEvent event) -> event.register(CruiseKeys.TOGGLE));
	}
}
