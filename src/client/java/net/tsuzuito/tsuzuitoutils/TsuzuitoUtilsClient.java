package net.tsuzuito.tsuzuitoutils;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

import net.minecraft.resources.Identifier;

import net.tsuzuito.tsuzuitoutils.commands.ModCommands;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class TsuzuitoUtilsClient implements ClientModInitializer {

    public static final String MOD_ID = "tsuzuitoutils";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {

        });
        ModCommands.register();
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
