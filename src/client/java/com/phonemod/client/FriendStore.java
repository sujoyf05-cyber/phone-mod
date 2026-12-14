package com.phonemod.client;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Saves the friend list (real Minecraft usernames) in config/phonemod_friends.json */
public class FriendStore {
    private static final Gson GSON = new Gson();
    private static final List<String> FRIENDS = new ArrayList<>();

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("phonemod_friends.json");
    }

    public static void load() {
        try {
            Path f = file();
            if (Files.exists(f)) {
                List<String> list = GSON.fromJson(Files.readString(f), new TypeToken<List<String>>() {}.getType());
                FRIENDS.clear();
                if (list != null) FRIENDS.addAll(list);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void save() {
        try {
            Files.writeString(file(), GSON.toJson(FRIENDS));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static List<String> all() {
        return FRIENDS;
    }

    public static boolean add(String name) {
        name = name.trim();
        if (name.isEmpty() || name.length() > 16) return false;
        for (String s : FRIENDS) if (s.equalsIgnoreCase(name)) return false;
        FRIENDS.add(name);
        save();
        return true;
    }

    public static void remove(String name) {
        FRIENDS.removeIf(s -> s.equalsIgnoreCase(name));
        save();
    }
}
