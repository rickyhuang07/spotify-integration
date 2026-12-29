package dev.spotifyintegration;

import dev.spotifyintegration.config.ModConfig;
import dev.spotifyintegration.compat.HudBridge;
import dev.spotifyintegration.compat.KeyBindings;
import dev.spotifyintegration.media.AlbumArt;
import dev.spotifyintegration.media.MediaController;
import dev.spotifyintegration.ui.MediaCard;
import dev.spotifyintegration.ui.HudEditorScreen;
import dev.spotifyintegration.ui.SpotifyScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;
import org.polyfrost.mediasession.MediaCommand;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class SpotifyIntegration implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("spotify-integration");
    private static SpotifyIntegration instance;
    private ModConfig config;
    private MediaController media;
    private AlbumArt art;
    private MediaCard card;

    public static SpotifyIntegration getInstance() {
        if (instance == null) throw new IllegalStateException("Spotify Integration has not initialized yet");
        return instance;
    }

    public ModConfig config() { return config; }
    public MediaController media() { return media; }
    public AlbumArt art() { return art; }
    public MediaCard card() { return card; }

    private static KeyMapping key(String name, int code) {
        return KeyBindings.register("key.spotify_integration." + name, code);
    }

    @Override public void onInitializeClient() {
        Minecraft client = Minecraft.getInstance();
        config = ModConfig.load(LOGGER);
        media = new MediaController(LOGGER);
        art = new AlbumArt(client, LOGGER);
        card = new MediaCard(this);
        instance = this;
        KeyMapping open = key("open", GLFW.GLFW_KEY_M);
        KeyMapping toggle = key("toggle", GLFW.GLFW_KEY_UNKNOWN);
        KeyMapping next = key("next", GLFW.GLFW_KEY_UNKNOWN);
        KeyMapping previous = key("previous", GLFW.GLFW_KEY_UNKNOWN);

        ClientLifecycleEvents.CLIENT_STARTED.register(mc -> media.start(config.spotifyOnly));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (open.consumeClick()) {
                if (!(mc.screen instanceof SpotifyScreen)) mc.setScreen(new SpotifyScreen(this, mc.screen));
            }
            while (toggle.consumeClick()) media.send(MediaCommand.Toggle);
            while (next.consumeClick()) media.send(MediaCommand.Next);
            while (previous.consumeClick()) media.send(MediaCommand.Previous);
            art.update(media.artwork());
        });
        HudBridge.register(context -> {
            var info = media.current();
            if (!config.enabled || client.options.hideGui || client.screen instanceof SpotifyScreen
                    || client.screen instanceof HudEditorScreen || info == null) return;
            if (config.hideWhenPaused && !info.getPlaying()) return;
            card.draw(context, card.layout(context.guiWidth(), context.guiHeight()), -1, -1, false);
        });
        ScreenEvents.AFTER_INIT.register((mc, screen, width, height) -> {
            if (!config.menuButton || !(screen instanceof TitleScreen || screen instanceof PauseScreen)) return;
            Screens.getWidgets(screen).add(Button.builder(Component.literal("Spotify"), b ->
                    mc.setScreen(new SpotifyScreen(this, screen))).bounds(width - 88, 6, 82, 20).build());
        });
        ClientLifecycleEvents.CLIENT_STOPPING.register(mc -> {
            config.save(LOGGER);
            media.close();
            art.close();
        });
    }
}
