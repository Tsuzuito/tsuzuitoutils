package net.tsuzuito.tsuzuitoutils.config;

import dev.isxander.yacl3.config.v2.api.ConfigClassHandler;
import dev.isxander.yacl3.config.v2.api.SerialEntry;
import dev.isxander.yacl3.config.v2.api.serializer.GsonConfigSerializerBuilder;

import net.fabricmc.loader.api.FabricLoader;
import net.tsuzuito.tsuzuitoutils.TsuzuitoUtilsClient;

import java.util.ArrayList;
import java.util.List;

public class TsuzuitoUtilsConfig {

    public static final ConfigClassHandler<TsuzuitoUtilsConfig> HANDLER = ConfigClassHandler.createBuilder(TsuzuitoUtilsConfig.class)
            .id(TsuzuitoUtilsClient.id("config"))
            .serializer(config -> GsonConfigSerializerBuilder.create(config)
                    .setPath(FabricLoader.getInstance().getConfigDir().resolve("tsuzuitoutils.json5"))
                    .setJson5(true)
                    .build())
            .build();

    public static TsuzuitoUtilsConfig getInstance(){
        return HANDLER.instance();
    }

    //Global
    @SerialEntry public boolean kawaii = false;
    @SerialEntry public int snowAmount = 30;

    //Player Highlighter
    @SerialEntry public boolean highlightedPlayersMainToggle = false;
    @SerialEntry public List<String> highlightedPlayers = new ArrayList<>();

    //TextReplacer
    @SerialEntry public boolean textReplacerMainToggle = false;
    @SerialEntry public List<String> textReplacementRules = new ArrayList<>();

    static{
        HANDLER.load();
    }
}
