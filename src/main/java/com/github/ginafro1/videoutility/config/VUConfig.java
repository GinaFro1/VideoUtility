package com.github.ginafro1.videoutility.config;

import java.io.File;

public class VUConfig {

    public static File configDir = new File("config/VideoUtility");
    public static File config;

    public static void init() {
        if (!configDir.exists()){
            configDir.mkdirs();
        }
        config = new File(configDir, "config.json");
    }

}
