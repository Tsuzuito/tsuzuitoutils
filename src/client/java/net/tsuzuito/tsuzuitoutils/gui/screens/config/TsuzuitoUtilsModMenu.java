package net.tsuzuito.tsuzuitoutils.gui.screens.config;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

import dev.isxander.yacl3.api.*;
import dev.isxander.yacl3.api.controller.IntegerSliderControllerBuilder;
import dev.isxander.yacl3.api.controller.StringControllerBuilder;
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import net.tsuzuito.tsuzuitoutils.config.TsuzuitoUtilsConfig;

public class TsuzuitoUtilsModMenu implements ModMenuApi {

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return TsuzuitoUtilsModMenu::buildMenu;
    }

    @Environment(EnvType.CLIENT)
    public static Screen buildMenu(Screen parent){
        return YetAnotherConfigLib.create(TsuzuitoUtilsConfig.HANDLER, TsuzuitoUtilsModMenu::menuBuilder).generateScreen(parent);
    }

    private static YetAnotherConfigLib.Builder menuBuilder(TsuzuitoUtilsConfig defaults, TsuzuitoUtilsConfig config, YetAnotherConfigLib.Builder builder){
        return builder
                .title(Component.literal("TsuzuitoUtils Settings"))

                .category(ConfigCategory.createBuilder()
                        .name(Component.literal("General"))

                        .option(Option.<Boolean>createBuilder().name(Component.literal("Kawaii"))
                                .description(OptionDescription.of(Component.literal("Kagami")))
                                .binding(defaults.kawaii, () -> config.kawaii, val -> config.kawaii = val)
                                .controller(TickBoxControllerBuilder::create)
                                .build())

                        .option(Option.<Integer>createBuilder()
                                .name(Component.literal("Snow Amount"))
                                .description(OptionDescription.of(Component.literal("Amount of snow particles")))
                                .binding(defaults.snowAmount, () -> config.snowAmount, val -> config.snowAmount = val)
                                .controller(opt -> IntegerSliderControllerBuilder.create(opt)
                                        .range(0, 100)
                                        .step(1))
                                .build())
                        .build())

                .category(ConfigCategory.createBuilder()
                        .name(Component.literal("Highlight Players"))

                        //Main toggle button (boolean)
                        .option(Option.<Boolean>createBuilder().name(Component.literal("Main Toggle"))
                                .description(OptionDescription.of(Component.literal("bebebe")))
                                .binding(defaults.highlightedPlayersMainToggle, () -> config.highlightedPlayersMainToggle, val -> config.highlightedPlayersMainToggle = val)
                                .controller(TickBoxControllerBuilder::create)
                                .build())

                        //Players list
                        .option(ListOption.<String>createBuilder().name(Component.literal("Players list"))
                                .description(OptionDescription.of(Component.literal("")))
                                .binding(defaults.highlightedPlayers, () -> config.highlightedPlayers, val -> config.highlightedPlayers = val)
                                .controller(StringControllerBuilder::create)
                                .initial("")
                                .build())
                        .build())

                .category(ConfigCategory.createBuilder()
                        .name(Component.literal("Text Replacer"))


                        .option(Option.<Boolean>createBuilder().name(Component.literal("Main Toggle"))
                                .description(OptionDescription.of(Component.literal("bebebe")))
                                .binding(defaults.textReplacerMainToggle, () -> config.textReplacerMainToggle, val -> config.textReplacerMainToggle = val)
                                .controller(TickBoxControllerBuilder::create)
                                .build())

                        .option(ListOption.<String>createBuilder()
                                .name(Component.literal("Replacement Rules"))
                                .description(OptionDescription.of(Component.literal("Format: OriginalText=ReplacementText")))
                                .binding(defaults.textReplacementRules, () -> config.textReplacementRules, value -> config.textReplacementRules = value)
                                .controller(StringControllerBuilder::create)
                                .initial("Original=Replacement")
                                .build())
                        .build());
    }
}
