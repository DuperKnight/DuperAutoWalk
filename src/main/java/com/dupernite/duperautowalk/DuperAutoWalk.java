package com.dupernite.duperautowalk;

import com.dupernite.duperautowalk.config.AutoWalkConfig;
//? if fabric {
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
//?} else {
/*import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
*///?}
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

//? if fabric {
public class DuperAutoWalk implements ModInitializer {
    public static final String MOD_ID = "duperautowalk";
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        AutoWalkConfig.load(FabricLoader.getInstance().getConfigDir());
    }
}
//?} else {
/*@Mod(DuperAutoWalk.MOD_ID)
public class DuperAutoWalk {
    public static final String MOD_ID = "duperautowalk";
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    public DuperAutoWalk(IEventBus modEventBus, ModContainer modContainer) {
        AutoWalkConfig.load(FMLPaths.CONFIGDIR.get());
        modContainer.registerExtensionPoint(
                IConfigScreenFactory.class,
                (container, parent) -> AutoWalkConfig.createScreen(parent)
        );
    }
}
*///?}
