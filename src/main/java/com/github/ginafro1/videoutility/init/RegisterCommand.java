/**
 * This file contains code derived from Aetheria (JEF), originally licensed
 * under the Aetheria Mod License (AML-1.0).
 * Original source: https://github.com/[your-org]/[your-repo]
 *<p>
 * Copyright (C) [year] Hamlock and Contributors
 * Licensed under AML-1.0
 */
package com.github.ginafro1.videoutility.init;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface RegisterCommand {}
