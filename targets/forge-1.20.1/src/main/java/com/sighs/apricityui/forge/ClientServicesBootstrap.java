package com.sighs.apricityui.forge;

import com.sighs.apricityui.ApricityUI;
import com.sighs.apricityui.media.openal.OpenAlAudioService;
import com.sighs.apricityui.model.ModelRenderService;
import com.sighs.apricityui.registry.ApricityUIRegistry;
import com.sighs.apricityui.spi.AuiServices;
import com.sighs.apricityui.startup.StartupHooks;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.eventbus.api.IEventBus;

import java.io.IOException;

import static com.sighs.apricityui.spi.DeveloperTools.TOOLS;

/**
 * Client-only service and shader wiring.
 */
public final class ClientServicesBootstrap {
    public static void init(IEventBus modEventBus) {
        AuiServices.setClient(ClientService.INSTANCE);
        AuiServices.setResources(ResourceService.INSTANCE);
        AuiServices.setKeys(KeyService.INSTANCE);
        AuiServices.setRender(RenderService.INSTANCE);
        AuiServices.setItems(ItemRenderService.INSTANCE);
        AuiServices.setModels(ModelRenderService.INSTANCE);
        AuiServices.setAudio(OpenAlAudioService.create(
                () -> Minecraft.getInstance().options
                        .getSoundSourceVolume(SoundSource.MASTER)));
        StartupHooks.dispatch();
        TOOLS.installLogBridge(ApricityUI.LOGGER);
        ApricityUIRegistry.register();
        modEventBus.addListener(ClientServicesBootstrap::onRegisterShaders);
        modEventBus.addListener((RegisterClientReloadListenersEvent event) ->
                event.registerReloadListener((ResourceManagerReloadListener)
                        resources -> ModelRenderService.invalidate()));
    }

    private static void onRegisterShaders(RegisterShadersEvent event) {
        try {
            ShaderRegistry.register(event);
        } catch (IOException ignored) {
        }
    }
}
