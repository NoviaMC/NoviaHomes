package de.noviamc.noviahomes.file;

import java.util.Map;
import java.util.UUID;

public class File {

    public static class Home {

        public UUID uuid;

        public int boughtHomes;

        public Map<String, String> homes;

        public Home(UUID uuid, int boughtHomes, Map<String, String> homes) {
            this.uuid = uuid;
            this.boughtHomes = boughtHomes;
            this.homes = homes;
        }
    }
}
