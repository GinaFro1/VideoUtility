package com.github.ginafro1.videoutility;

import com.github.ginafro1.videoutility.config.VUConfig;
import com.github.ginafro1.videoutility.init.EventRegistrar;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

import java.util.logging.Logger;

@Mod(modid = "videoutility", useMetadata=true)
public class VideoUtility {

    public static Logger logger = Logger.getLogger(VideoUtility.class.getName());

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        EventRegistrar.registerAll();
        VUConfig.init();
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
    }
}
