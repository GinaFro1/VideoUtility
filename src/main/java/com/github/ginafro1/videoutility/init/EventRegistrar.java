/**
 * This file contains code derived from Aetheria (JEF), originally licensed
 * under the Aetheria Mod License (AML-1.0).
 * Original source: https://github.com/[your-org]/[your-repo]
 *<p>
 * Copyright (C) [year] Hamlock and Contributors
 * Licensed under AML-1.0
 */
package com.github.ginafro1.videoutility.init;

import com.github.ginafro1.videoutility.VideoUtility;
import net.minecraft.command.ICommand;
import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.common.MinecraftForge;

import java.lang.reflect.Constructor;
import java.util.List;

/**
 * Auto-discovers all classes in the {@code io.hamlook.aetheria} package at mod
 * initialization and registers them based on annotations:
 * <ul>
 *   <li>{@link RegisterEvents {@code @RegisterEvents}} → {@link
 *       MinecraftForge#EVENT_BUS}</li>
 *   <li>{@link RegisterCommand {@code @RegisterCommand}} → {@link
 *       ClientCommandHandler}</li>
 * </ul>
 */
public class EventRegistrar {

    private static final String BASE_PACKAGE = "io.hamlook.aetheria";

    /**
     * Scans the classpath, loads every discovered class, and attempts each of the
     * four registration paths on it.
     */
    public static void registerAll() {
        List<String> classNames = ClasspathScanner.findClassNames(EventRegistrar.class, BASE_PACKAGE);
        List<Class<?>> classes = ClasspathScanner.loadClasses(classNames, EventRegistrar.class.getClassLoader());
        for (Class<?> clazz : classes) {
            tryRegisterEvents(clazz);
            tryRegisterCommand(clazz);
        }
    }

    /**
     * If {@code clazz} is annotated with {@code @RegisterEvents}, instantiate it
     * and subscribe it to {@link MinecraftForge#EVENT_BUS}.
     */
    private static void tryRegisterEvents(Class<?> clazz) {
        if (!clazz.isAnnotationPresent(RegisterEvents.class)) return;
        try {
            MinecraftForge.EVENT_BUS.register(newInstance(clazz));
        } catch (Throwable t) {
            VideoUtility.logger.severe("[VU] Failed to register events for " + clazz.getName() + ": " + t.getMessage());
        }
    }

    /**
     * If {@code clazz} is annotated with {@code @RegisterCommand} and implements
     * {@link ICommand}, instantiate and register it with
     * {@link ClientCommandHandler}.
     */
    private static void tryRegisterCommand(Class<?> clazz) {
        if (!clazz.isAnnotationPresent(RegisterCommand.class)) return;
        if (!ICommand.class.isAssignableFrom(clazz)) {
            VideoUtility.logger.severe("[VU] @RegisterCommand class does not implement ICommand: " + clazz.getName());
            return;
        }
        try {
            ClientCommandHandler.instance.registerCommand((ICommand) newInstance(clazz));
        } catch (Throwable t) {
            VideoUtility.logger.severe("[VU] Failed to register command: " + clazz.getName() + ": " + t.getMessage());
        }
    }

    /**
     * For every {@code @RegisterInstance} static field in {@code clazz}, read the
     * field value and register it, as a command if it implements {@link ICommand},
     * otherwise as an event-bus listener.
     */

    private static Object newInstance(Class<?> clazz) throws Exception {
        Constructor<?> c = clazz.getDeclaredConstructor();
        c.setAccessible(true);
        return c.newInstance();
    }
}
