package com.javi.cobblecruise;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** config/sf_cobblecruise.json. Se lee al arrancar y cada vez que se activa el modo (los cambios se aplican sin reiniciar). */
public final class CruiseConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final String FILE_NAME = CobbleCruise.MOD_ID + ".json";

	private static volatile CruiseConfig instance = new CruiseConfig();

	/** Si es false, el piloto automatico se pausa al andar por tierra (sigue activo al volar, nadar o bucear). */
	public boolean allowOnLand = true;

	public static CruiseConfig get() {
		return instance;
	}

	public static void load() {
		Path path = CobbleCruise.configDir().resolve(FILE_NAME);
		CruiseConfig loaded = null;
		if (Files.exists(path)) {
			try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
				loaded = GSON.fromJson(reader, CruiseConfig.class);
			} catch (IOException | JsonParseException e) {
				CobbleCruise.LOGGER.error("No se pudo leer {}; se usan los valores por defecto", path, e);
			}
		}
		instance = loaded == null ? new CruiseConfig() : loaded;
		// Se reescribe para que aparezcan las opciones nuevas tras actualizar el mod.
		try {
			Files.createDirectories(path.getParent());
			try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
				GSON.toJson(instance, writer);
			}
		} catch (IOException e) {
			CobbleCruise.LOGGER.error("No se pudo escribir {}", path, e);
		}
	}
}
