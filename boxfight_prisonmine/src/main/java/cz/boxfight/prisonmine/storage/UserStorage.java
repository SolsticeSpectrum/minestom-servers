package cz.boxfight.prisonmine.storage;

import com.google.gson.JsonParser;
import cz.boxfight.prisonmine.playerdata.PlayerData;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.UUID;

public class UserStorage {
    private static final File STORAGE_FILE = new File("playerdata");

    public UserStorage() {
    }

    private static Path getUserPath(UUID user) {
        return (new File(STORAGE_FILE, "" + user + ".json")).toPath();
    }

    public static PlayerData loadData(UUID uuid) throws IOException {
        Path path = getUserPath(uuid);
        return !path.toFile().exists() ? new PlayerData() : new PlayerData(JsonParser.parseString(Files.readString(path)).getAsJsonObject());
    }

    public static void saveData(UUID uuid, PlayerData playerData) throws IOException {
        Files.writeString(getUserPath(uuid), playerData.toJson().toString(), StandardOpenOption.CREATE);
    }

    static {
        if (!STORAGE_FILE.exists()) {
            STORAGE_FILE.mkdirs();
        }

    }
}