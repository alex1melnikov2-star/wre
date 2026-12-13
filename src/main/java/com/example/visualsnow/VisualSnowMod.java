package com.example.visualsnow;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class VisualSnowMod implements ClientModInitializer {
    public static final String MOD_ID = "visual_snow";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static SnowConfig config;
    private static KeyBinding toggleKey;

    @Override
    public void onInitializeClient() {
        config = SnowConfig.load();

        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of(MOD_ID, "main"));
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.visual_snow.toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_K,
                category
        ));

        ClientTickEvents.END_CLIENT_TICK.register(this::onClientTick);
    }

    private void onClientTick(MinecraftClient client) {
        if (client.player == null || client.world == null) {
            return;
        }

        while (toggleKey.wasPressed()) {
            config.enabled = !config.enabled;
            config.save();
            client.player.sendMessage(
                    Text.literal("Визуальный снег: " + (config.enabled ? "ВКЛ" : "ВЫКЛ")),
                    true
            );
        }

        if (!config.enabled || client.isPaused()) {
            return;
        }

        ClientWorld world = client.world;
        PlayerEntity player = client.player;

        if (config.onlyWhenRaining && !world.isRaining()) {
            return;
        }

        Random random = world.random;
        BlockPos playerPos = player.getBlockPos();

        for (int i = 0; i < config.particlesPerTick; i++) {
            int dx = random.nextBetween(-config.spawnRadius, config.spawnRadius);
            int dz = random.nextBetween(-config.spawnRadius, config.spawnRadius);
            int x = playerPos.getX() + dx;
            int z = playerPos.getZ() + dz;

            BlockPos checkPos = new BlockPos(x, playerPos.getY(), z);

            if (!config.everywhere && world.getBiome(checkPos).value().getTemperature() >= 0.15f) {
                continue;
            }

            int topY = world.getTopY(Heightmap.Type.MOTION_BLOCKING, x, z);
            int spawnY = Math.max(topY + 2, playerPos.getY() + 6 + random.nextInt(6));

            double px = x + random.nextDouble();
            double py = spawnY + random.nextDouble();
            double pz = z + random.nextDouble();

            double vx = (random.nextDouble() - 0.5) * 0.04;
            double vy = -0.05 - random.nextDouble() * 0.04;
            double vz = (random.nextDouble() - 0.5) * 0.04;

            world.addParticleClient(ParticleTypes.SNOWFLAKE, px, py, pz, vx, vy, vz);
        }
    }
}
