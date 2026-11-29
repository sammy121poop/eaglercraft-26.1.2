package net.lax1dude.eaglercraft.v2_6.mods;

import net.lax1dude.eaglercraft.v2_6.internal.PlatformRuntime;
import net.lax1dude.eaglercraft.v2_6.internal.teavm.ClientMain;

/** Persistent browser-native settings for the custom mod pack. */
public final class ModConfig {

        private static final String CONFIG_KEY = "eaglercraft.custom_mods.v1";
        private static final String BACKPACK_KEY = "eaglercraft.custom_mods.backpack.v1";
        private static final String WAYSTONES_KEY = "eaglercraft.custom_mods.waystones.v1";

        public static boolean dynamicCrosshair = true;
        public static boolean backpack = true;
        public static boolean appleSkin = true;
        public static boolean zoomify = true;
        public static boolean jade = true;
        public static boolean mouseTweaks = true;
        public static boolean lambDynamicLights = true;
        public static boolean soundPhysics = true;
        public static boolean clumps = true;
        public static boolean searchables = true;
        public static boolean carryOn = true;
        public static boolean waystones = true;
        public static boolean quark = true;

        public static float zoomLevel = 4.0f;

        private static final int BACKPACK_SIZE = 12;
        private static final int[] backpackItems = new int[BACKPACK_SIZE];
        private static final int[] backpackCounts = new int[BACKPACK_SIZE];

        private static final int WAYSTONE_SIZE = 8;
        private static final String[] waystoneNames = new String[WAYSTONE_SIZE];
        private static final double[] waystoneX = new double[WAYSTONE_SIZE];
        private static final double[] waystoneY = new double[WAYSTONE_SIZE];
        private static final double[] waystoneZ = new double[WAYSTONE_SIZE];
        private static int waystoneCount;

        private ModConfig() {
        }

        public static void load() {
                String raw = PlatformRuntime.localStorageGet(CONFIG_KEY);
                if (raw != null) {
                        String[] entries = raw.split(";");
                        for (int i = 0; i < entries.length; i++) {
                                int eq = entries[i].indexOf('=');
                                if (eq <= 0) continue;
                                String key = entries[i].substring(0, eq);
                                String value = entries[i].substring(eq + 1);
                                if ("dynamicCrosshair".equals(key)) dynamicCrosshair = "1".equals(value);
                                if ("backpack".equals(key)) backpack = "1".equals(value);
                                if ("appleSkin".equals(key)) appleSkin = "1".equals(value);
                                if ("zoomify".equals(key)) zoomify = "1".equals(value);
                                if ("jade".equals(key)) jade = "1".equals(value);
                                if ("mouseTweaks".equals(key)) mouseTweaks = "1".equals(value);
                                if ("lambDynamicLights".equals(key)) lambDynamicLights = "1".equals(value);
                                if ("soundPhysics".equals(key)) soundPhysics = "1".equals(value);
                                if ("clumps".equals(key)) clumps = "1".equals(value);
                                if ("searchables".equals(key)) searchables = "1".equals(value);
                                if ("carryOn".equals(key)) carryOn = "1".equals(value);
                                if ("waystones".equals(key)) waystones = "1".equals(value);
                                if ("quark".equals(key)) quark = "1".equals(value);
                                if ("zoomLevel".equals(key)) {
                                        try { zoomLevel = Math.max(2.0f, Math.min(8.0f,
                                                        Float.parseFloat(value))); }
                                        catch (NumberFormatException ignored) {}
                                }
                        }
                }
                loadBackpack();
                loadWaystones();
        }

        public static void save() {
                StringBuilder sb = new StringBuilder();
                appendFlag(sb, "dynamicCrosshair", dynamicCrosshair);
                appendFlag(sb, "backpack", backpack);
                appendFlag(sb, "appleSkin", appleSkin);
                appendFlag(sb, "zoomify", zoomify);
                appendFlag(sb, "jade", jade);
                appendFlag(sb, "mouseTweaks", mouseTweaks);
                appendFlag(sb, "lambDynamicLights", lambDynamicLights);
                appendFlag(sb, "soundPhysics", soundPhysics);
                appendFlag(sb, "clumps", clumps);
                appendFlag(sb, "searchables", searchables);
                appendFlag(sb, "carryOn", carryOn);
                appendFlag(sb, "waystones", waystones);
                appendFlag(sb, "quark", quark);
                if (sb.length() > 0) sb.append(';');
                sb.append("zoomLevel=").append(String.valueOf(zoomLevel));
                PlatformRuntime.localStorageSet(CONFIG_KEY, sb.toString());
                saveBackpack();
                saveWaystones();
        }

        private static void appendFlag(StringBuilder sb, String key, boolean value) {
                if (sb.length() > 0) sb.append(';');
                sb.append(key).append('=').append(value ? '1' : '0');
        }

        public static int getBackpackSize() {
                return BACKPACK_SIZE;
        }

        public static int getBackpackItem(int slot) {
                return slot >= 0 && slot < BACKPACK_SIZE ? backpackItems[slot] : 0;
        }

        public static int getBackpackCount(int slot) {
                return slot >= 0 && slot < BACKPACK_SIZE ? backpackCounts[slot] : 0;
        }

        public static void setBackpackSlot(int slot, int id, int count) {
                if (slot < 0 || slot >= BACKPACK_SIZE) return;
                backpackItems[slot] = count > 0 ? id : 0;
                backpackCounts[slot] = Math.max(0, Math.min(64, count));
                saveBackpack();
        }

        private static void loadBackpack() {
                String raw = PlatformRuntime.localStorageGet(BACKPACK_KEY);
                if (raw == null) return;
                String[] slots = raw.split(";");
                for (int i = 0; i < slots.length && i < BACKPACK_SIZE; i++) {
                        int comma = slots[i].indexOf(',');
                        if (comma <= 0) continue;
                        try {
                                backpackItems[i] = Integer.parseInt(slots[i].substring(0, comma));
                                backpackCounts[i] = Integer.parseInt(slots[i].substring(comma + 1));
                        } catch (NumberFormatException ignored) {}
                }
        }

        private static void saveBackpack() {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < BACKPACK_SIZE; i++) {
                        if (i > 0) sb.append(';');
                        sb.append(backpackItems[i]).append(',').append(backpackCounts[i]);
                }
                PlatformRuntime.localStorageSet(BACKPACK_KEY, sb.toString());
        }

        public static int getWaystoneCount() {
                return waystoneCount;
        }

        public static String getWaystoneName(int index) {
                return index >= 0 && index < waystoneCount ? waystoneNames[index] : null;
        }

        public static double getWaystoneX(int index) { return index >= 0 && index < waystoneCount ? waystoneX[index] : 0.0D; }
        public static double getWaystoneY(int index) { return index >= 0 && index < waystoneCount ? waystoneY[index] : 0.0D; }
        public static double getWaystoneZ(int index) { return index >= 0 && index < waystoneCount ? waystoneZ[index] : 0.0D; }

        public static boolean addWaystone(String name, double x, double y, double z) {
                if (name == null || name.trim().isEmpty() || waystoneCount >= WAYSTONE_SIZE) return false;
                waystoneNames[waystoneCount] = name.trim();
                waystoneX[waystoneCount] = x;
                waystoneY[waystoneCount] = y;
                waystoneZ[waystoneCount] = z;
                waystoneCount++;
                saveWaystones();
                return true;
        }

        private static void loadWaystones() {
                String raw = PlatformRuntime.localStorageGet(WAYSTONES_KEY);
                if (raw == null || raw.isEmpty()) {
                        waystoneCount = 0;
                        return;
                }
                String[] entries = raw.split(";");
                waystoneCount = 0;
                for (int i = 0; i < entries.length && waystoneCount < WAYSTONE_SIZE; i++) {
                        String[] fields = entries[i].split("\\|", 4);
                        if (fields.length != 4) continue;
                        try {
                                waystoneNames[waystoneCount] = fields[0];
                                waystoneX[waystoneCount] = Double.parseDouble(fields[1]);
                                waystoneY[waystoneCount] = Double.parseDouble(fields[2]);
                                waystoneZ[waystoneCount] = Double.parseDouble(fields[3]);
                                waystoneCount++;
                        } catch (NumberFormatException ignored) {}
                }
        }

        private static void saveWaystones() {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < waystoneCount; i++) {
                        if (i > 0) sb.append(';');
                        sb.append(waystoneNames[i]).append('|')
                                .append(waystoneX[i]).append('|')
                                .append(waystoneY[i]).append('|')
                                .append(waystoneZ[i]);
                }
                PlatformRuntime.localStorageSet(WAYSTONES_KEY, sb.toString());
        }

        public static void reset() {
                dynamicCrosshair = true;
                backpack = true;
                appleSkin = true;
                zoomify = true;
                jade = true;
                mouseTweaks = true;
                lambDynamicLights = true;
                soundPhysics = true;
                clumps = true;
                searchables = true;
                carryOn = true;
                waystones = true;
                quark = true;
                zoomLevel = 4.0f;
                save();
                ClientMain.log("[ModConfig] Restored custom mod defaults");
        }
}
