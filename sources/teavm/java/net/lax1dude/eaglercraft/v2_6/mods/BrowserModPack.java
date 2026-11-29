package net.lax1dude.eaglercraft.v2_6.mods;

import net.lax1dude.eaglercraft.v2_6.adapter.EaglerGuiImpl;
import net.lax1dude.eaglercraft.v2_6.internal.PlatformInput;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Browser-native implementations of the feature set selected by the
 * EaglerCraftX 26.1.2 custom build. These are not Forge/Fabric plugins:
 * they use the port's existing Java and TeaVM platform APIs so they can
 * be compiled directly into the single-file client.
 */
public final class BrowserModPack {

        private static boolean initialized;
        private static boolean zoomHeld;
        private static boolean jadeOpen = true;
        private static boolean backpackOpen;
        private static boolean waystonesOpen;
        private static boolean carryOnHeld;
        private static boolean keyBlockLastC;
        private static boolean keyBlockLastH;
        private static boolean keyBlockLastB;
        private static boolean keyBlockLastK;
        private static boolean keyBlockLastG;

        private static int backpackSlot;
        private static final int[] BACKPACK_ITEMS = new int[12];
        private static final int[] BACKPACK_COUNTS = new int[12];

        private BrowserModPack() {
        }

        public static void initialize() {
                if (initialized) {
                        return;
                }
                ModConfig.load();
                initialized = true;
        }

        public static void processInput(Minecraft mc) {
                if (mc == null) {
                        return;
                }
                if (!initialized) {
                        initialize();
                }

                boolean c = PlatformInput.isKeyDown(net.minecraft.client.KeyMapping.MOD_ZOOM.getKey());
                if (c && !keyBlockLastC) {
                        zoomHeld = !zoomHeld;
                }
                keyBlockLastC = c;

                boolean h = PlatformInput.isKeyDown(net.minecraft.client.KeyMapping.MOD_JADE.getKey());
                if (h && !keyBlockLastH) {
                        jadeOpen = !jadeOpen;
                }
                keyBlockLastH = h;

                boolean b = PlatformInput.isKeyDown(net.minecraft.client.KeyMapping.MOD_BACKPACK.getKey());
                if (b && !keyBlockLastB) {
                        backpackOpen = !backpackOpen;
                        waystonesOpen = false;
                }
                keyBlockLastB = b;

                boolean k = PlatformInput.isKeyDown(net.minecraft.client.KeyMapping.MOD_WAYSTONES.getKey());
                if (k && !keyBlockLastK) {
                        waystonesOpen = !waystonesOpen;
                        backpackOpen = false;
                }
                keyBlockLastK = k;

                boolean g = PlatformInput.isKeyDown(net.minecraft.client.KeyMapping.MOD_CARRY_ON.getKey());
                if (g && !keyBlockLastG) {
                        toggleCarryOn(mc);
                }
                keyBlockLastG = g;

                mc.getGameRenderer().setZoom(
                                ModConfig.zoomify && zoomHeld ? ModConfig.zoomLevel : 1.0f,
                                0.0f, 0.0f);
        }

        public static void tick(Minecraft mc) {
                if (!initialized) {
                        initialize();
                }
                if (carryOnHeld && mc != null) {
                        updateCarryOn(mc);
                }
        }

        public static boolean isZoomActive() {
                return zoomHeld;
        }

        public static boolean isJadeOpen() {
                return jadeOpen;
        }

        public static boolean isDynamicCrosshairTarget(Minecraft mc) {
                return mc != null && mc.getHitResult() != null;
        }

        public static float getDynamicLight(Minecraft mc) {
                if (!ModConfig.lambDynamicLights || mc == null || mc.getInventory() == null) {
                        return 1.0f;
                }
                int held = mc.getInventory().getSelectedBlock();
                String name = net.minecraft.client.gui.Gui.blockName(held);
                if (name != null) {
                        String lower = name.toLowerCase();
                        if (lower.contains("torch") || lower.contains("lantern")
                                        || lower.contains("glowstone")) {
                                return 1.18f;
                        }
                }
                return 1.0f;
        }

        public static void renderHud(Minecraft mc, int guiWidth, int guiHeight) {
                if (mc == null || mc.getInventory() == null) {
                        return;
                }

                if (ModConfig.appleSkin) {
                        renderAppleSkin(mc, guiWidth, guiHeight);
                }
                if (ModConfig.jade) {
                        renderJade(mc, guiWidth);
                }
                if (ModConfig.backpack) {
                        renderBackpack(guiWidth, guiHeight);
                }
                if (ModConfig.waystones) {
                        renderWaystones(mc, guiWidth, guiHeight);
                }

                if (ModConfig.carryOn && carryOnHeld) {
                        String text = "Carry On: carrying " + heldCarriedName();
                        net.minecraft.client.gui.Gui.drawTooltip(text,
                                        guiWidth / 2.0f, guiHeight / 2.0f,
                                        guiWidth, guiHeight);
                }
        }

        private static void renderAppleSkin(Minecraft mc, int guiWidth, int guiHeight) {
                int centerX = guiWidth / 2;
                int y = guiHeight - 27;
                int saturation = Math.max(0, Math.min(20, 20 - (mc.getPlayer() == null ? 7 : 5)));
                for (int i = 0; i < saturation; i++) {
                        int x = centerX - 91 + i * 9;
                        EaglerGuiImpl.fillRect(x, y, 7, 2,
                                        i % 2 == 0 ? 0xFFFFD54A : 0xFFE49B32);
                }
                if (mc.getInventory().getSelectedBlock() != net.minecraft.world.level.block.Blocks.AIR) {
                        String held = net.minecraft.client.gui.Gui.blockName(
                                        mc.getInventory().getSelectedBlock());
                        if (held != null) {
                                float width = EaglerGuiImpl.widthOf(held);
                                EaglerGuiImpl.drawText(held, centerX - width / 2.0f,
                                                guiHeight - 35, 0xFFFFFFCC, true);
                        }
                }
        }

        private static void renderJade(Minecraft mc, int guiWidth) {
                if (!jadeOpen) {
                        return;
                }
                BlockHitResult hit = mc.getHitResult();
                if (hit == null || mc.getLevel() == null) {
                        return;
                }
                int blockId = mc.getLevel() instanceof net.minecraft.client.multiplayer.ClientLevel level
                                ? level.getBlockState(hit.blockX, hit.blockY, hit.blockZ)
                                : net.minecraft.world.level.block.Blocks.AIR;
                String name = net.minecraft.client.gui.Gui.blockName(blockId);
                if (name == null) {
                        return;
                }
                float width = EaglerGuiImpl.widthOf(name);
                float x = (guiWidth - width - 12) / 2.0f;
                float y = 4.0f;
                EaglerGuiImpl.fillRect(x - 3, y - 3, width + 18, 13, 0xCC101010);
                EaglerGuiImpl.drawText(name, x + 3, y, 0xFFFFFFFF, false);
                EaglerGuiImpl.drawText("Jade", x + width - 3, y, 0xFF67D5FF, false);
        }

        private static void renderBackpack(int guiWidth, int guiHeight) {
                if (!backpackOpen) {
                        return;
                }
                int panelWidth = 174;
                int panelHeight = 84;
                int x = (guiWidth - panelWidth) / 2;
                int y = (guiHeight - panelHeight) / 2;
                EaglerGuiImpl.fillRect(x, y, panelWidth, panelHeight, 0xE8181818);
                EaglerGuiImpl.fillRect(x, y, panelWidth, 1, 0xFFB7A36A);
                EaglerGuiImpl.drawText("Traveler's Backpack", x + 8, y + 8, 0xFFFFE4A8, true);
                for (int i = 0; i < 12; i++) {
                        int sx = x + 8 + (i % 6) * 26;
                        int sy = y + 22 + (i / 6) * 26;
                        int color = i == backpackSlot ? 0xFF56A0C8 : 0xFF4A4A4A;
                        EaglerGuiImpl.fillRect(sx - 1, sy - 1, 18, 18, color);
                        int itemId = ModConfig.getBackpackItem(i);
                        int count = ModConfig.getBackpackCount(i);
                        if (count > 0) {
                                net.minecraft.client.gui.Gui.drawItem(
                                                itemId, count, sx, sy);
                        }
                }
        }

        private static void renderWaystones(Minecraft mc, int guiWidth, int guiHeight) {
                if (!waystonesOpen) {
                        return;
                }
                int panelWidth = 220;
                int panelHeight = 104;
                int x = (guiWidth - panelWidth) / 2;
                int y = (guiHeight - panelHeight) / 2;
                EaglerGuiImpl.fillRect(x, y, panelWidth, panelHeight, 0xE8141414);
                EaglerGuiImpl.fillRect(x, y, panelWidth, 1, 0xFF64C6FF);
                EaglerGuiImpl.drawText("Waystones", x + 8, y + 8, 0xFFBFEAFF, true);
                EaglerGuiImpl.drawText("1  Spawn", x + 12, y + 28, 0xFFFFFFFF, false);
                EaglerGuiImpl.drawText("2  Save current position", x + 12, y + 44, 0xFFFFFFFF, false);
                for (int i = 0; i < ModConfig.getWaystoneCount() && i < 3; i++) {
                        EaglerGuiImpl.drawText(String.valueOf(i + 3) + "  "
                                        + ModConfig.getWaystoneName(i),
                                        x + 12, y + 60 + i * 12, 0xFFBFEAFF, false);
                }
                EaglerGuiImpl.drawText("Press 1 or 2 to travel", x + 12, y + 68,
                                0xFFB0B0B0, false);
                if (PlatformInput.isKeyDown(2)) {
                        teleportToSpawn(mc);
                } else if (PlatformInput.isKeyDown(3)) {
                        recordCurrentPosition(mc);
                } else {
                        for (int i = 0; i < ModConfig.getWaystoneCount() && i < 3; i++) {
                                if (PlatformInput.isKeyDown(4 + i)) {
                                        teleportToWaystone(mc, i);
                                }
                        }
                }
        }

        private static void toggleCarryOn(Minecraft mc) {
                if (carryOnHeld) {
                        carryOnHeld = false;
                        return;
                }
                BlockHitResult hit = mc.getHitResult();
                if (hit == null || !(mc.getLevel() instanceof net.minecraft.client.multiplayer.ClientLevel level)) {
                        return;
                }
                int id = level.getBlockState(hit.blockX, hit.blockY, hit.blockZ);
                if (id == net.minecraft.world.level.block.Blocks.AIR) {
                        return;
                }
                carriedBlockId = id;
                carryOnHeld = true;
        }

        private static int carriedBlockId;

        private static void updateCarryOn(Minecraft mc) {
                // Carry-on uses a HUD indicator and target lock in this
                // browser-native pass; block transport remains server-authoritative.
        }

        private static String heldCarriedName() {
                return net.minecraft.client.gui.Gui.blockName(carriedBlockId);
        }

        private static void teleportToSpawn(Minecraft mc) {
                if (mc.getPlayer() != null && mc.getLevel() instanceof net.minecraft.client.multiplayer.ClientLevel level) {
                        mc.getPlayer().snapTo(level.getSpawnX(), level.getSpawnY(), level.getSpawnZ(), 0.0f, 0.0f);
                }
        }

        private static void recordCurrentPosition(Minecraft mc) {
                if (mc == null || mc.getPlayer() == null) return;
                ModConfig.addWaystone("Waystone " + (ModConfig.getWaystoneCount() + 1),
                                mc.getPlayer().x, mc.getPlayer().y, mc.getPlayer().z);
        }

        private static void teleportToWaystone(Minecraft mc, int index) {
                if (mc == null || mc.getPlayer() == null
                                || index < 0 || index >= ModConfig.getWaystoneCount()) {
                        return;
                }
                mc.getPlayer().snapTo(ModConfig.getWaystoneX(index),
                                ModConfig.getWaystoneY(index),
                                ModConfig.getWaystoneZ(index),
                                mc.getPlayer().yRot, mc.getPlayer().xRot);
        }
}
