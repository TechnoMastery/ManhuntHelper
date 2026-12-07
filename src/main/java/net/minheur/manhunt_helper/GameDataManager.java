package net.minheur.manhunt_helper;

import com.google.gson.Gson;
import com.google.gson.annotations.SerializedName;
import com.mojang.serialization.Codec;
import net.minecraft.util.StringIdentifiable;
import org.jspecify.annotations.NonNull;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class GameDataManager {
    private static final Gson gson = ManhuntHelper.GSON;
    private static Path file;

    public static Data data;

    public static void resetData() {
        data = DefaultDataManager.getDefaultData();
    }

    public static void setup() {
        file = ManhuntHelper.worldPath.resolve("manhunt_config.json");

        if (!Files.exists(file)) {
            String json = gson.toJson(DefaultDataManager.getDefaultData());
            try {
                Files.writeString(file, json);
            } catch (IOException e) {
                throw new RuntimeException("Failed to create current config file", e);
            }
        }

        String content;
        try {
            content = Files.readString(file);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read current config file", e);
        }

        data = gson.fromJson(content, Data.class);
        if (data == null) data = DefaultDataManager.getDefaultData();
    }

    public static void save() {
        String s = getSavedAsJson();
        try {
            Files.writeString(file, s);
        } catch (IOException e) {
            throw new RuntimeException("Failed to write current config file", e);
        }
    }

    public static @NonNull String getSavedAsJson() {
        return gson.toJson(data);
    }

    public static class Data {
        // admin only
        public boolean allowHostClose = true;
        public int reducedBorderSize = 10;

        // actual game data
        public String hostUsername = "unknown";
        public long ticksPassed = 0L;

        public boolean startCountdown = true;
        public int timerTicks = 2400;
        public Phase phase = Phase.WAITING;
        public int runnerLeft = 0;

        public boolean useLocatorBar = false;
        public boolean allowChooseTeam = true;
        public DirectMessageMode directMessageMode = DirectMessageMode.TEAM;
        public DirectMessageMode spectatorMessageMode = DirectMessageMode.TEAM;

        public TeamChatMode teamChatMode = TeamChatMode.ALLOWED;
        public List<UUID> teamChatEnabledPlayers = new ArrayList<>();
    }

    public enum Phase {
        @SerializedName("waiting") WAITING,
        @SerializedName("config") CONFIG,
        @SerializedName("prep") PREPARE,
        @SerializedName("countdown") INITIAL_COUNTDOWN,
        @SerializedName("head_start") HEAD_START,
        @SerializedName("playing") PLAYING,
        @SerializedName("finished") FINISHED
    }
    public enum TeamChatMode implements StringIdentifiable {
        @SerializedName("forbidden") FORBIDDEN("forbidden"),
        @SerializedName("allowed") ALLOWED("allowed"),
        @SerializedName("forced") FORCED("forced");

        private final String key;

        public static final Codec<TeamChatMode> CODEC =
                StringIdentifiable.createCodec(TeamChatMode::values);

        TeamChatMode(String key) {
            this.key = key;
        }

        @Override
        public String asString() {
            return key;
        }
    }
    public enum DirectMessageMode implements StringIdentifiable {
        @SerializedName("forbidden") FORBIDDEN("forbidden"),
        @SerializedName("team") TEAM("team"),
        @SerializedName("everyone") EVERYONE("everyone");

        private final String key;

        public static final Codec<DirectMessageMode> CODEC =
                StringIdentifiable.createCodec(DirectMessageMode::values);

        DirectMessageMode(String key) {
            this.key = key;
        }

        @Override
        public String asString() {
            return key;
        }
    }

}
