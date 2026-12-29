/**
 * Copyright (c) TheBreakery by MrBreakNFix
 *
 * @file Capes.java
 */
package com.mrbreaknfix.ui_utils.utils;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.mrbreaknfix.ui_utils.UiUtils;

import org.jetbrains.annotations.Nullable;

public final class Capes {
    private static final String REPO_URL =
            "https://raw.githubusercontent.com/ui-utils/capes/refs/heads/main/";
    private static final String CUSTOM_CAPES_URL = REPO_URL + "capes.json";
    private static final String SPONSORS_URL = REPO_URL + "sponsors.json";
    private static final String SPONSOR_CAPE_URL = REPO_URL + "basicsponsor.png";

    private static volatile Map<String, String> customCapes = Map.of();
    private static volatile Set<String> sponsors = Set.of();

    private Capes() {}

    public static void fetchAsync() {
        Thread.ofVirtual().name("UI-Utils Capes").start(Capes::fetch);
    }

    public static @Nullable String capeUrlFor(UUID uuid) {
        String key = uuid.toString();
        String customCape = customCapes.get(key);
        if (customCape != null) return customCape;
        return sponsors.contains(key) ? SPONSOR_CAPE_URL : null;
    }

    private static void fetch() {
        Gson gson = new Gson();
        try {
            Map<String, String> fetchedCapes =
                    gson.fromJson(
                            ApiUtils.getRequest(CUSTOM_CAPES_URL),
                            new TypeToken<Map<String, String>>() {}.getType());
            if (fetchedCapes != null) customCapes = Map.copyOf(fetchedCapes);

            Set<String> fetchedSponsors =
                    gson.fromJson(
                            ApiUtils.getRequest(SPONSORS_URL),
                            new TypeToken<Set<String>>() {}.getType());
            if (fetchedSponsors != null) sponsors = Set.copyOf(fetchedSponsors);
        } catch (Exception e) {
            UiUtils.LOGGER.warn("Failed to fetch UI-Utils capes", e);
        }
    }
}
