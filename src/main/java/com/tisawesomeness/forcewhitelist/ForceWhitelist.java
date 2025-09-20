package com.tisawesomeness.forcewhitelist;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.stream.JsonReader;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

public final class ForceWhitelist extends JavaPlugin {

    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .create();
    private static final Type WHITELIST_TYPE = new TypeToken<List<GameProfile>>(){}.getType();

    @Override
    public void onEnable() {
        getCommand("forcewhitelist").setExecutor(new ForceWhitelistCommand(this));
    }

    public void err(Throwable e) {
        StringWriter sw = new StringWriter();
        e.printStackTrace(new PrintWriter(sw));
        for (String line : sw.toString().split("\n")) {
            getLogger().severe(line);
        }
    }

    public boolean addToWhitelist(String username, UUID uuid) throws IOException {
        Path whitelistFile = getDataFolder().toPath().toAbsolutePath().getParent().getParent().resolve("whitelist.json");

        List<GameProfile> whitelist;
        try (JsonReader reader = new JsonReader(new FileReader(whitelistFile.toString()))) {
            whitelist = GSON.fromJson(reader, WHITELIST_TYPE);
        }

        boolean alreadyWhitelisted = whitelist.stream()
                .anyMatch(g -> username.equals(g.name) || uuid.equals(UUID.fromString(g.uuid)));
        if (alreadyWhitelisted) {
            return false;
        }
        whitelist.add(new GameProfile(uuid.toString(), username));

        String output = GSON.toJson(whitelist, WHITELIST_TYPE);
        Files.write(whitelistFile, output.getBytes(StandardCharsets.UTF_8));

        getServer().reloadWhitelist();
        return true;
    }

    private static class GameProfile {
        private final String uuid;
        private final String name;

        public GameProfile(String uuid, String name) {
            this.uuid = uuid;
            this.name = name;
        }
    }

}
