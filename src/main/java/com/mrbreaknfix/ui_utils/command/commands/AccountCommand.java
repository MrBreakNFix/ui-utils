/**
 * Copyright (c) TheBreakery by MrBreakNFix
 *
 * @file AccountCommand.java
 */
package com.mrbreaknfix.ui_utils.command.commands;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import com.mojang.authlib.exceptions.AuthenticationException;
import com.mojang.authlib.minecraft.UserApiService;
import com.mojang.authlib.services.FriendsService;
import com.mojang.authlib.services.MinecraftServicesDiscoveryService;
import com.mojang.authlib.services.ServicesKeyType;
import com.mojang.util.UndashedUuid;
import com.mrbreaknfix.ui_utils.command.ArgumentNode;
import com.mrbreaknfix.ui_utils.command.BaseCommand;
import com.mrbreaknfix.ui_utils.command.CommandResult;
import com.mrbreaknfix.ui_utils.mixin.FileCacheAccessor;
import com.mrbreaknfix.ui_utils.mixin.MinecraftClientAccessor;
import com.mrbreaknfix.ui_utils.mixin.PlayerSkinProviderAccessor;

import net.minecraft.client.User;
import net.minecraft.client.gui.screens.social.PlayerSocialManager;
import net.minecraft.client.gui.screens.social.RemoteFriendListUpdateHandler;
import net.minecraft.client.multiplayer.ProfileKeyPairManager;
import net.minecraft.client.multiplayer.chat.report.ReportEnvironment;
import net.minecraft.client.multiplayer.chat.report.ReportingContext;
import net.minecraft.client.renderer.texture.SkinTextureDownloader;
import net.minecraft.client.resources.SkinManager;
import net.minecraft.server.Services;
import net.minecraft.util.SignatureValidator;
import net.minecraft.util.Util;

import static com.mrbreaknfix.ui_utils.UiUtils.LOGGER;
import static com.mrbreaknfix.ui_utils.UiUtils.mc;

public class AccountCommand extends BaseCommand {
    @Override
    protected CommandResult<?> executeParsed(List<Object> parsedArgs) {
        if (parsedArgs.isEmpty() || !(parsedArgs.get(0) instanceof String args0)) {
            return CommandResult.of(false, "Invalid usage. See `help account` for details.");
        }

        switch (args0) {
            case "get" -> {
                if (parsedArgs.size() < 2) {
                    return CommandResult.of(false, "Usage: account get <uuid|username|session>");
                }
                String type = (String) parsedArgs.get(1);
                User session = mc.getUser();
                UUID uuid = session.getProfileId();
                switch (type) {
                    case "uuid" -> {
                        return CommandResult.of(true, uuid != null ? uuid.toString() : "N/A");
                    }
                    case "username" -> {
                        return CommandResult.of(true, session.getName());
                    }
                    case "session" -> {
                        return CommandResult.of(true, session.getAccessToken());
                    }
                    default -> {
                        return CommandResult.of(
                                false,
                                "Invalid account part: "
                                        + type
                                        + ". Use 'uuid', 'username', or 'session'.");
                    }
                }
            }
            case "set" -> {
                if (parsedArgs.size() < 3) {
                    return CommandResult.of(
                            false, "Usage: account set <uuid|username|session> <value>");
                }
                String type = (String) parsedArgs.get(1);
                String value = (String) parsedArgs.get(2);
                User currentSession = mc.getUser();
                User newSession;
                switch (type) {
                    case "uuid" ->
                            newSession =
                                    new User(
                                            currentSession.getName(),
                                            UndashedUuid.fromStringLenient(value),
                                            currentSession.getAccessToken(),
                                            Optional.empty(),
                                            Optional.empty());
                    case "username" ->
                            newSession =
                                    new User(
                                            value,
                                            currentSession.getProfileId(),
                                            currentSession.getAccessToken(),
                                            Optional.empty(),
                                            Optional.empty());
                    case "session" ->
                            newSession =
                                    new User(
                                            currentSession.getName(),
                                            currentSession.getProfileId(),
                                            value,
                                            Optional.empty(),
                                            Optional.empty());
                    default -> {
                        return CommandResult.of(false, "Invalid account type: " + type);
                    }
                }
                setSession(newSession);
                return CommandResult.of(true, "Account part updated successfully.");
            }
            case "dump" -> {
                User session = mc.getUser();
                UUID uuid = session.getProfileId();
                return CommandResult.of(
                        true,
                        """
                        Account dump:
                        UUID: %s
                        Username: %s
                        Access Token: %s
                        """
                                .formatted(uuid, session.getName(), session.getAccessToken()));
            }
            case "export" -> {
                if (parsedArgs.size() < 2) {
                    return CommandResult.of(false, "Usage: account export <file_path>");
                }
                Path path = Paths.get((String) parsedArgs.get(1));
                JsonObject jsonBody = getSessionAsJson();
                try {
                    String jsonContent =
                            new GsonBuilder().setPrettyPrinting().create().toJson(jsonBody);
                    Files.writeString(path, jsonContent);
                    return CommandResult.of(
                            true, "Session exported successfully to " + path.toAbsolutePath());
                } catch (IOException e) {
                    return CommandResult.of(false, "Failed to export session: " + e.getMessage());
                }
            }
            case "import" -> {
                if (parsedArgs.size() < 2) {
                    return CommandResult.of(false, "Usage: account import <file_path>");
                }
                return setSessionFromJson(Paths.get((String) parsedArgs.get(1)));
            }
            case "dump-json" -> {
                return CommandResult.of(
                        true, new Gson().toJson(getSessionAsJson()), getSessionAsJson());
            }
            case "set-json" -> {
                if (parsedArgs.size() < 2) {
                    return CommandResult.of(false, "Usage: account set-json <json_string>");
                }
                return setSessionFromJson((String) parsedArgs.get(1));
            }
            default -> {
                return CommandResult.of(false, "Unknown subcommand: " + args0);
            }
        }
    }

    private JsonObject getSessionAsJson() {
        User session = mc.getUser();
        UUID uuid = session.getProfileId();
        JsonObject jsonBody = new JsonObject();
        jsonBody.addProperty("uuid", uuid != null ? uuid.toString() : null);
        jsonBody.addProperty("username", session.getName());
        jsonBody.addProperty("accessToken", session.getAccessToken());
        return jsonBody;
    }

    private CommandResult<?> setSessionFromJson(String jsonContent) {
        try {
            LOGGER.info("Received JSON string for session update: {}", jsonContent);
            JsonObject json = new Gson().fromJson(jsonContent, JsonObject.class);
            if (!json.has("username") || !json.has("uuid") || !json.has("accessToken")) {
                return CommandResult.of(
                        false,
                        "Invalid JSON format. Must include 'username', 'uuid', and 'accessToken'.");
            }
            String username = json.get("username").getAsString();
            String uuidStr = json.get("uuid").getAsString();
            String accessToken = json.get("accessToken").getAsString();

            User newSession =
                    new User(
                            username,
                            UndashedUuid.fromStringLenient(uuidStr),
                            accessToken,
                            Optional.empty(),
                            Optional.empty());

            setSession(newSession);
            return CommandResult.of(true, "Session set successfully from JSON string.");
        } catch (JsonSyntaxException | IllegalStateException e) {
            return CommandResult.of(false, "Failed to parse JSON string: " + e.getMessage());
        }
    }

    private CommandResult<?> setSessionFromJson(Path path) {
        if (!Files.exists(path)) {
            return CommandResult.of(false, "File not found: " + path.toAbsolutePath());
        }
        try {
            String jsonContent = Files.readString(path);
            return setSessionFromJson(jsonContent);
        } catch (IOException e) {
            return CommandResult.of(false, "Failed to read file: " + e.getMessage());
        }
    }

    @Override
    public ArgumentNode getArgumentSchema() {
        return ArgumentNode.literal("account", "Manage user account settings.")
                .then(
                        ArgumentNode.literal("dump", "Dump current session info."),
                        ArgumentNode.literal(
                                "dump-json", "Dump current session info as a raw JSON string."),
                        ArgumentNode.literal("get", "Get a single part of the session.")
                                .then(
                                        ArgumentNode.literal("uuid", "Get the current UUID."),
                                        ArgumentNode.literal(
                                                "username", "Get the current username."),
                                        ArgumentNode.literal(
                                                "session", "Get the current session token.")),
                        ArgumentNode.literal("set", "Set a new account detail.")
                                .then(
                                        ArgumentNode.literal("uuid", "Set UUID.")
                                                .then(
                                                        ArgumentNode.argument(
                                                                "<uuid>", "The new UUID.")),
                                        ArgumentNode.literal("username", "Set username.")
                                                .then(
                                                        ArgumentNode.argument(
                                                                "<username>", "The new username.")),
                                        ArgumentNode.literal("session", "Set session token.")
                                                .then(
                                                        ArgumentNode.argument(
                                                                "<session_token>",
                                                                "The new session token."))),
                        ArgumentNode.literal("set-json", "Set session from a raw JSON string.")
                                .then(ArgumentNode.argument("<json_string>", "The session JSON.")),
                        ArgumentNode.literal("export", "Export current session to a JSON file.")
                                .then(
                                        ArgumentNode.argument(
                                                "<file_path>", "Path to save the file.")),
                        ArgumentNode.literal("import", "Import session from a JSON file.")
                                .then(
                                        ArgumentNode.argument(
                                                "<file_path>", "Path to the file to load.")));
    }

    @Override
    public String manual() {
        return """
                NAME
                    account - Manage user account settings

                SYNOPSIS
                    account <command> [args]

                DESCRIPTION
                    A full-featured utility to manage the player session. Allows for manual setting, file-based import/export, and raw JSON string manipulation for scripting.

                COMMANDS
                    get <uuid|username|session>
                        Gets a single part of the current session and returns it.
                    dump
                        Dump the current account information in a readable format.
                    set <uuid|username|session> <value>
                        Set a single part of the account session.

                    export <file_path>
                        Export the current session to a specified JSON file.
                    import <file_path>
                        Import and apply a session from a specified JSON file.

                    dump-json
                        Dump the current session as a raw, machine-readable JSON string.
                    set-json <json_string>
                        Import and apply a session from a raw JSON string. The string can be wrapped in quotes.

                EXAMPLES
                    account get username
                    account dump
                    account set username Steve
                    account export ./my_session.json
                    account import ./my_session.json
                    account set-json "{\\"username\\":\\"Alex\\",\\"uuid\\":\\"069a79f4-44e9-4726-a5be-fca90e38aaf5\\", ...}"
                """;
    }

    public static void setSession(User session) {
        MinecraftClientAccessor mca = (MinecraftClientAccessor) mc;
        mca.setSession(session);

        MinecraftServicesDiscoveryService discoveryService =
                MinecraftServicesDiscoveryService.create(mc.getProxy());
        applyLoginEnvironment(discoveryService);

        UserApiService apiService = discoveryService.createUserApiService(session.getAccessToken());
        mca.setUserApiService(apiService);
        mca.setUserPropertiesFuture(
                CompletableFuture.supplyAsync(
                        () -> fetchUserProperties(apiService), Util.nonCriticalIoPool()));
        FriendsService friendsService =
                discoveryService.createFriendsService(session.getAccessToken());
        mca.getRemoteFriendListUpdateHandler().close();
        RemoteFriendListUpdateHandler friendListUpdateHandler =
                new RemoteFriendListUpdateHandler(friendsService, mc);
        mca.setRemoteFriendListUpdateHandler(friendListUpdateHandler);
        PlayerSocialManager socialManager =
                new PlayerSocialManager(mc, apiService, friendsService, friendListUpdateHandler);
        mca.setSocialInteractionsManager(socialManager);
        if (socialManager.isFriendListEnabled()) {
            friendListUpdateHandler.start();
        }
        mca.setProfileKeys(
                ProfileKeyPairManager.create(apiService, session, mc.gameDirectory.toPath()));
        mca.setAbuseReportContext(ReportingContext.create(ReportEnvironment.local(), apiService));
        mca.setGameProfileFuture(
                CompletableFuture.supplyAsync(
                        () ->
                                mc.services()
                                        .sessionService()
                                        .fetchProfile(mc.getUser().getProfileId(), true),
                        Util.ioPool()));
    }

    private static UserApiService.UserProperties fetchUserProperties(UserApiService apiService) {
        try {
            return apiService.fetchProperties();
        } catch (AuthenticationException e) {
            LOGGER.error("Failed to fetch user properties", e);
            return UserApiService.OFFLINE_PROPERTIES;
        }
    }

    public static void applyLoginEnvironment(MinecraftServicesDiscoveryService authService) {
        MinecraftClientAccessor mca = (MinecraftClientAccessor) mc;
        SignatureValidator.from(authService.getServicesKeySet(), ServicesKeyType.PROFILE_KEY);
        SkinManager.TextureCache skinCache =
                ((PlayerSkinProviderAccessor) mc.getSkinManager()).getSkinCache();
        Path skinCachePath = ((FileCacheAccessor) skinCache).getRoot();
        mca.setApiServices(Services.create(authService, mc.gameDirectory));
        mca.setSkinProvider(
                new SkinManager(
                        skinCachePath,
                        mc.services(),
                        new SkinTextureDownloader(mc.getProxy(), mc.getTextureManager(), mc),
                        mc));
    }
}
