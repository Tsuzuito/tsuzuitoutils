package net.tsuzuito.tsuzuitoutils.config;

import dev.isxander.yacl3.config.v2.api.ConfigClassHandler;
import dev.isxander.yacl3.config.v2.api.SerialEntry;
import dev.isxander.yacl3.config.v2.api.serializer.GsonConfigSerializerBuilder;

import net.fabricmc.loader.api.FabricLoader;
import net.tsuzuito.tsuzuitoutils.TsuzuitoUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TsuzuitoUtilsConfig {

    public static final ConfigClassHandler<TsuzuitoUtilsConfig> HANDLER = ConfigClassHandler.createBuilder(TsuzuitoUtilsConfig.class)
            .id(TsuzuitoUtils.id("config"))
            .serializer(config -> GsonConfigSerializerBuilder.create(config)
                    .setPath(FabricLoader.getInstance().getConfigDir().resolve("tsuzuitoutils.json5"))
                    .setJson5(true)
                    .build())
            .build();

    public static TsuzuitoUtilsConfig getInstance(){
        return HANDLER.instance();
    }

    @SerialEntry public boolean highlightedPlayersMainToggle = false;
    @SerialEntry public boolean textReplacerMainToggle = false;

    @SerialEntry public List<String> highlightedPlayers = new ArrayList<>();

    @SerialEntry public List<String> textReplacementRules = new ArrayList<>();



    static{
        HANDLER.load();
    }
}
