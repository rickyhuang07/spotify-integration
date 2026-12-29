package dev.spotifyintegration.compat;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import dev.spotifyintegration.SpotifyIntegration;
import dev.spotifyintegration.ui.SpotifyScreen;

/** Loaded by Mod Menu only when it is installed. Reuses the live mod settings. */
public final class ModMenuIntegration implements ModMenuApi {
    @Override public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> new SpotifyScreen(SpotifyIntegration.getInstance(), parent);
    }
}
