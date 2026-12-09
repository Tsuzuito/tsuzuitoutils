package net.tsuzuito.tsuzuitoutils.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.minecraft.network.chat.Component;

import net.tsuzuito.tsuzuitoutils.config.TsuzuitoUtilsConfig;

import java.util.ArrayList;

public class ModCommands {

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher
                    .register(ClientCommands.literal("tsu")
                    .then(ClientCommands.literal("find")
                    .then(ClientCommands.argument("name", StringArgumentType.word())
                    .executes(context -> {

                        TsuzuitoUtilsConfig config = TsuzuitoUtilsConfig.getInstance();

                        String player = StringArgumentType.getString(context, "name");
                        config.highlightedPlayers = new ArrayList<>(config.highlightedPlayers);
                        config.highlightedPlayers.add(player);
                        TsuzuitoUtilsConfig.HANDLER.save();
                        context.getSource().sendFeedback(Component.literal("Player " + player + " added to player list"));

                          return Command.SINGLE_SUCCESS;
                    }))));
            //doesn't work
            dispatcher
                    .register(ClientCommands.literal("tsu")
                    .then(ClientCommands.literal("replace")
                    .then(ClientCommands.argument("text", StringArgumentType.word())
                    .executes(context -> {

                        TsuzuitoUtilsConfig config = TsuzuitoUtilsConfig.getInstance();

                        String text = StringArgumentType.getString(context, "text");
                        config.textReplacementRules = new ArrayList<>(config.textReplacementRules);
                        config.textReplacementRules.add(text);
                        TsuzuitoUtilsConfig.HANDLER.save();

                        context.getSource().sendFeedback(Component.literal("Text Replacement added"));

                        return Command.SINGLE_SUCCESS;

                    }))));
        });
    }
}
