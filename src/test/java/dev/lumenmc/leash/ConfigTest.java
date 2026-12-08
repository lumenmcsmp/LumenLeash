package dev.lumenmc.leash;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ConfigTest {
    @Test
    void defaultsAllowBothMobs() {
        Config c = new Config();
        assertTrue(c.allows(true, false));
        assertTrue(c.allows(false, true));
    }

    @Test
    void switchesAreIndependent() {
        Config c = Config.fromJson("{\"villagers\":false}");
        assertFalse(c.allows(true, false));
        assertTrue(c.allows(false, true));
        c = Config.fromJson("{\"wanderingTrader\":false}");
        assertTrue(c.allows(true, false));
        assertFalse(c.allows(false, true));
    }

    @Test
    void otherMobsAreNeverAllowedByTheMod() {
        assertFalse(new Config().allows(false, false));
    }

    @Test
    void missingFileIsCreatedAndBrokenFileGivesDefaults(@TempDir Path dir) throws Exception {
        Path f = dir.resolve("config").resolve("lumenleash.json");
        Config c = Config.load(f);
        assertTrue(c.villagers && c.wanderingTrader);
        assertTrue(Files.readString(f).contains("wanderingTrader"));
        Files.writeString(f, "{not json");
        assertTrue(Config.load(f).villagers);
        Files.writeString(f, "{\"villagers\":false,\"wanderingTrader\":true}");
        assertFalse(Config.load(f).villagers);
    }

    @Test
    void brokenFileIsLeftUntouched(@TempDir Path dir) throws Exception {
        Path f = dir.resolve("lumenleash.json");
        String typo = "{\"villagers\": false \"wanderingTrader\": false}";
        Files.writeString(f, typo);
        assertTrue(Config.load(f).villagers);
        assertEquals(typo, Files.readString(f));
    }
}
