package net.bball_262.hydromining.items;

import net.bball_262.hydromining.Hydromining;
import net.bball_262.hydromining.blocks.ModBlocks;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModCreativeModeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(
            BuiltInRegistries.CREATIVE_MODE_TAB, Hydromining.MOD_ID);
    public static final Supplier<CreativeModeTab> HYDROMINING = TABS.register("hydromining",
            () -> CreativeModeTab.builder().title(Component.translatable("tab.hydromining"))
                    .icon(() -> new ItemStack(ModBlocks.SIEVE.asItem()))
                    .displayItems((itemDisplayParameters, output) -> {
                        output.accept(ModBlocks.SIEVE);
                        output.accept(ModBlocks.DIRT_LAYER);
                    }).build());
}
