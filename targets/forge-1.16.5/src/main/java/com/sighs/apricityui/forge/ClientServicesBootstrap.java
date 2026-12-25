package com.sighs.apricityui.forge;

import com.sighs.apricityui.ApricityUI;
import com.sighs.apricityui.media.openal.OpenAlAudioService;
import com.sighs.apricityui.model.ModelRenderService;
import com.sighs.apricityui.registry.ApricityUIRegistry;
import com.sighs.apricityui.spi.AuiServices;
import com.sighs.apricityui.startup.StartupHooks;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.resources.ReloadableResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

import static com.sighs.apricityui.spi.DeveloperTools.TOOLS;

/**
 * Client-only service wiring.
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
                () -> Minecraft.getInstance().options.getSoundSourceVolume(SoundSource.MASTER)));
        StartupHooks.dispatch();
        modEventBus.addListener((FMLClientSetupEvent event) ->
                event.enqueueWork(() -> ((ReloadableResourceManager) Minecraft.getInstance().getResourceManager())
                        .registerReloadListener((ResourceManagerReloadListener)
                                resources -> ModelRenderService.invalidate())));
        TOOLS.installLogBridge(ApricityUI.LOGGER);
        ApricityUIRegistry.register();
    }
}
