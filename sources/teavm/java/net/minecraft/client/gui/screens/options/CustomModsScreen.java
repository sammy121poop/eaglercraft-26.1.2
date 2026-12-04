package net.minecraft.client.gui.screens.options;

import com.mojang.blaze3d.vertex.PoseStack;

import net.lax1dude.eaglercraft.v2_6.adapter.EaglerGuiImpl;
import net.lax1dude.eaglercraft.v2_6.mods.ModConfig;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;

/** Browser-native settings for the custom mod compatibility pack. */
public class CustomModsScreen extends Screen {

        private static final int TITLE_Y = 8;
        private static final int WIDGET_WIDTH = 150;
        private static final int FOOTER_HEIGHT = 33;

        private static final String[] MOD_NAMES = {
                "Dynamic Crosshair", "Traveler's Backpack", "AppleSkin", "Zoomify",
                "Jade", "Mouse Tweaks", "Dynamic Lights", "Sound Physics",
                "Clumps", "Searchables", "Carry On", "Waystones", "Quark"
        };

        private final Screen lastScreen;
        private final Options options;

        public CustomModsScreen(Screen lastScreen, Options options) {
                this.lastScreen = lastScreen;
                this.options = options;
        }

        @Override
        protected void init() {
                int centerX = this.width / 2;
                int gridX = centerX - WIDGET_WIDTH - 4;
                int rightX = centerX + 4;
                int rowY = 34;
                for (int i = 0; i < MOD_NAMES.length; i++) {
                        int row = i / 2;
                        int y = rowY + row * (Button.HEIGHT + 4);
                        int x = (i % 2 == 0) ? gridX : rightX;
                        final int index = i;
                        this.addRenderableWidget(new CycleButton(x, y, WIDGET_WIDTH,
                                        Button.HEIGHT, MOD_NAMES[index],
                                        new String[] { "OFF", "ON" }, enabled(index) ? 1 : 0,
                                        (b, value) -> {
                                                setEnabled(index, value == 1);
                                                ModConfig.save();
                                        }));
                }

                this.addRenderableWidget(new CycleButton(gridX,
                                this.height - FOOTER_HEIGHT - 28, WIDGET_WIDTH,
                                Button.HEIGHT, "Zoom level",
                                new String[] { "2x", "3x", "4x", "6x", "8x" },
                                zoomIndex(), (b, value) -> {
                                        float[] levels = { 2.0f, 3.0f, 4.0f, 6.0f, 8.0f };
                                        ModConfig.zoomLevel = levels[value];
                                        ModConfig.save();
                                }));

                this.addRenderableWidget(new Button(rightX,
                                this.height - FOOTER_HEIGHT - 28, WIDGET_WIDTH,
                                Button.HEIGHT, "Reset mod defaults", b -> {
                                        ModConfig.reset();
                                        this.resize(this.minecraft, this.width, this.height);
                                }));

                this.addRenderableWidget(new Button(centerX - 100,
                                this.height - FOOTER_HEIGHT + 6, 200, Button.HEIGHT,
                                "Done", b -> this.onClose()));
        }

        private static boolean enabled(int index) {
                switch (index) {
                        case 0: return ModConfig.dynamicCrosshair;
                        case 1: return ModConfig.backpack;
                        case 2: return ModConfig.appleSkin;
                        case 3: return ModConfig.zoomify;
                        case 4: return ModConfig.jade;
                        case 5: return ModConfig.mouseTweaks;
                        case 6: return ModConfig.lambDynamicLights;
                        case 7: return ModConfig.soundPhysics;
                        case 8: return ModConfig.clumps;
                        case 9: return ModConfig.searchables;
                        case 10: return ModConfig.carryOn;
                        case 11: return ModConfig.waystones;
                        default: return ModConfig.quark;
                }
        }

        private static void setEnabled(int index, boolean enabled) {
                switch (index) {
                        case 0: ModConfig.dynamicCrosshair = enabled; break;
                        case 1: ModConfig.backpack = enabled; break;
                        case 2: ModConfig.appleSkin = enabled; break;
                        case 3: ModConfig.zoomify = enabled; break;
                        case 4: ModConfig.jade = enabled; break;
                        case 5: ModConfig.mouseTweaks = enabled; break;
                        case 6: ModConfig.lambDynamicLights = enabled; break;
                        case 7: ModConfig.soundPhysics = enabled; break;
                        case 8: ModConfig.clumps = enabled; break;
                        case 9: ModConfig.searchables = enabled; break;
                        case 10: ModConfig.carryOn = enabled; break;
                        case 11: ModConfig.waystones = enabled; break;
                        default: ModConfig.quark = enabled;
                }
        }

        private static int zoomIndex() {
                if (ModConfig.zoomLevel >= 7.0f) return 4;
                if (ModConfig.zoomLevel >= 5.0f) return 3;
                if (ModConfig.zoomLevel >= 3.5f) return 2;
                if (ModConfig.zoomLevel >= 2.5f) return 1;
                return 0;
        }

        @Override
        public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
                EaglerGuiImpl.drawSpriteTiled("gui/menu_background",
                                0, 0, this.width, this.height, 0, 0, 32);
                int titleWidth = EaglerGuiImpl.widthOf("Custom Mods");
                EaglerGuiImpl.drawText("Custom Mods",
                                this.width / 2 - titleWidth / 2.0f,
                                TITLE_Y, 0xFFFFFFFF, true);
                super.render(poseStack, mouseX, mouseY, partialTick);
        }

        @Override
        public boolean shouldCloseOnEsc() {
                return true;
        }

        @Override
        public void onClose() {
                if (this.minecraft != null) {
                        this.minecraft.setScreen(this.lastScreen);
                }
        }
}
