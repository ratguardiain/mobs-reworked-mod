package dev.ratguardiain.mobsreworked.client;

import dev.ratguardiain.mobsreworked.config.ConfigStore;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import java.util.Locale;
import java.util.function.DoubleConsumer;

public final class MobsReworkedClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (screen instanceof TitleScreen) {
                Screens.getButtons(screen).add(Button.builder(Component.literal("Mob Settings"), button ->
                    client.gui.setScreen(new CreeperSettingsScreen(screen)))
                    .bounds(width - 112, height - 28, 104, 20).build());
            }
        });
    }

    private static final class CreeperSettingsScreen extends Screen {
        private final Screen parent;
        private CreeperSettingsScreen(Screen parent) { super(Component.literal("Creeper Settings")); this.parent = parent; }

        @Override
        protected void init() {
            var settings = ConfigStore.get().creepers;
            int x = width / 2 - 150;
            int y = height / 2 - 82;
            int w = 300;
            addRenderableWidget(Button.builder(label("Mode", settings.mode), button -> {
                settings.mode = "custom".equals(settings.mode) ? "vanilla" : "custom";
                saveAndRefresh();
            }).bounds(x, y, w, 20).build());
            y += 24;
            addRenderableWidget(slider(x, y, w, "Detection range", settings.detectionRange, 0, 128, " blocks", value -> settings.detectionRange = value));
            y += 24;
            addRenderableWidget(slider(x, y, w, "Hearing range", settings.hearingRange, 0, 128, " blocks", value -> settings.hearingRange = value));
            y += 24;
            addRenderableWidget(Button.builder(label("Griefing", settings.griefing ? "on" : "off"), button -> {
                settings.griefing = !settings.griefing;
                saveAndRefresh();
            }).bounds(x, y, w, 20).build());
            y += 24;
            addRenderableWidget(slider(x, y, w, "Explosion damage", settings.explosionDamageMultiplier, 0, 10, "x", value -> settings.explosionDamageMultiplier = value));
            y += 24;
            addRenderableWidget(slider(x, y, w, "Fuse time", settings.fuseSeconds, 0.2, 10, " sec", value -> settings.fuseSeconds = value));
            addRenderableWidget(Button.builder(Component.literal("Done"), button -> minecraft.gui.setScreen(parent))
                .bounds(width / 2 - 50, y + 28, 100, 20).build());
        }

        private AbstractSliderButton slider(int x, int y, int width, String name, double initial, double min, double max, String suffix, DoubleConsumer setter) {
            return new SettingSlider(x, y, width, name, initial, min, max, suffix, setter);
        }
        private Component label(String name, String value) { return Component.literal(name + ": " + value); }
        private void saveAndRefresh() {
            ConfigStore.save();
            minecraft.gui.setScreen(new CreeperSettingsScreen(parent));
        }
    }

    private static final class SettingSlider extends AbstractSliderButton {
        private String name;
        private double min;
        private double max;
        private String suffix;
        private DoubleConsumer setter;
        private SettingSlider(int x, int y, int width, String name, double initial, double min, double max, String suffix, DoubleConsumer setter) {
            super(x, y, width, 20, Component.literal(name), (initial - min) / (max - min));
            this.name = name; this.min = min; this.max = max; this.suffix = suffix; this.setter = setter;
            updateMessage();
        }
        @Override protected void updateMessage() {
            if (name != null) setMessage(Component.literal(name + ": " + String.format(Locale.ROOT, "%.2f", min + value * (max - min)) + suffix));
        }
        @Override protected void applyValue() {
            if (setter != null) { setter.accept(min + value * (max - min)); ConfigStore.save(); }
        }
    }
}
