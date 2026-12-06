package com.alteredstates;

import com.alteredstates.compat.CompatManager;
import com.alteredstates.compat.CuriosCompat;
import com.alteredstates.compat.DynamicLightsCompat;
import com.alteredstates.compat.FarmersDelightCompat;
import com.alteredstates.compat.fd.FDRecipes;
import com.alteredstates.event.ClientEvents;
import com.alteredstates.registry.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;
import com.mojang.logging.LogUtils;
import software.bernie.geckolib.GeckoLib;

@Mod(AlteredStates.MOD_ID)
public class AlteredStates {

    public static final String MOD_ID = "alteredstates";
    public static final Logger LOGGER  = LogUtils.getLogger();

    public AlteredStates(IEventBus modEventBus, ModContainer modContainer) {

        ModDataComponentTypes.register(modEventBus);
        ModFluids.FLUID_TYPES.register(modEventBus);
        ModFluids.FLUIDS.register(modEventBus);
        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModEffects.register(modEventBus);
        ModCreativeTabs.CREATIVE_TABS.register(modEventBus);
        ModAttachments.ATTACHMENT_TYPES.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModSounds.SOUND_EVENTS.register(modEventBus);
        ModRecipes.SERIALIZERS.register(modEventBus);
        ModGasoline.register(modEventBus);
        modContainer.registerConfig(net.neoforged.fml.config.ModConfig.Type.COMMON, Config.SPEC);

        modEventBus.addListener(this::commonSetup);

        modEventBus.addListener(this::registerCaps);

        if (CompatManager.FARMERS_DELIGHT) {
            FDRecipes.register(); // Esto registra las recetas custom de FD sin petar si no está
        }

        if (CompatManager.CURIOS) {
            CuriosCompat.init();
        }

        if (net.neoforged.fml.loading.FMLEnvironment.dist.isClient()) {
            modEventBus.addListener(ClientEvents::registerRenderers);
        }

        if (FMLEnvironment.dist.isClient() && CompatManager.DYNAMIC_LIGHTS) {
            modEventBus.addListener((FMLClientSetupEvent event) ->
                    event.enqueueWork(DynamicLightsCompat::init));
        }

        LOGGER.info("[AlteredStates] Initializing — stay chill.");
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            if (CompatManager.FARMERS_DELIGHT) {
                FarmersDelightCompat.init();
                LOGGER.info("[AlteredStates] Farmer's Delight compat loaded.");
            }
            // Create y Serene Seasons se registran via sus propios eventos
        });
    }

    private void registerCaps(final RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK,
                ModBlockEntities.INDUSTRIAL_CAULDRON.get(),
                (be, side) -> be.getFluidHandler());

        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK,
                ModBlockEntities.INDUSTRIAL_CAULDRON.get(),
                (be, side) -> be.getItemHandler(side));

        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK,
                ModBlockEntities.LAB_FURNACE.get(),
                (be, side) -> be.getItemHandler(side));
    }
}