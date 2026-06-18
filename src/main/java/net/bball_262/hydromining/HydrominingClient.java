package net.bball_262.hydromining;

import net.bball_262.hydromining.blocks.entity.ModBlockEntities;
import net.bball_262.hydromining.blocks.entity.renderer.SieveBlockEntityRenderer;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = Hydromining.MOD_ID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = Hydromining.MOD_ID, value = Dist.CLIENT)
public class HydrominingClient {
    public HydrominingClient(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {

    }

    @SubscribeEvent
    static void registerBER(EntityRenderersEvent.RegisterRenderers event) {
        System.out.println("registering ber");
        event.registerBlockEntityRenderer(ModBlockEntities.SIEVE_BLOCK_ENTITY.get(), SieveBlockEntityRenderer::new);
    }
}