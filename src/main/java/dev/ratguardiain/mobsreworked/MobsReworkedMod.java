package dev.ratguardiain.mobsreworked;

import dev.ratguardiain.mobsreworked.config.ConfigStore;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Creeper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class MobsReworkedMod implements ModInitializer {
    public static final String MOD_ID = "mobs_reworked";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ConfigStore.load();
        ServerLifecycleEvents.SERVER_STARTING.register(server -> ConfigStore.load());
        ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> {
            if (entity instanceof Creeper creeper) {
                var settings = ConfigStore.get().creepers;
                AttributeInstance followRange = creeper.getAttribute(Attributes.FOLLOW_RANGE);
                if (followRange != null) {
                    double range = "custom".equals(settings.mode)
                        ? settings.detectionRange
                        : followRange.getAttribute().getDefaultValue();
                    followRange.setBaseValue(range);
                }
            }
        });
        LOGGER.info("Mobs Reworked initialized; settings use config/mob_improvements.json");
    }
}
