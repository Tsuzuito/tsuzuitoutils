package net.tsuzuito.tsuzuitoutils;

import com.mojang.authlib.GameProfile;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.tsuzuito.tsuzuitoutils.commands.ModCommands;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.UUID;

public class TsuzuitoUtilsClient implements ClientModInitializer {

    public static final String MOD_ID = "tsuzuitoutils";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static KeyMapping spawnFakePlayerKey;
    private static boolean hotkeyWasHeld = false;

    private static int ticks = 0;

    @Override
    public void onInitializeClient() {
        spawnFakePlayerKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping(
                        "key.tsuzuitoutils.spawn",
                        InputConstants.KEY_H,
                        KeyMapping.Category.register(Identifier.fromNamespaceAndPath("tsuzuitoutils", "main")))
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if(client.player == null || client.level == null){
                return;
            }
            while(spawnFakePlayerKey.consumeClick()){
                new SpawnFakePlayer(client);
            }
        });

        ModCommands.register();

    }
    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
