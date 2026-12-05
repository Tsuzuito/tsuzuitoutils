
package net.tsuzuito.tsuzuitoutils.mixin;

import dev.tr7zw.entityculling.access.Cullable;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import net.tsuzuito.tsuzuitoutils.config.TsuzuitoUtilsConfig;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = LevelExtractor.class, priority = 1100)
public abstract class LevelExtractorMixin {

    @Inject(method = "isEntityVisible", at = @At("HEAD"))
    private void tsuzuitoUtils$preventCulling(
            Entity entity,
            Frustum frustum,
            double camX,
            double camY,
            double camZ,
            float partialTicks,
            long chunkFadeDuration,
            CallbackInfoReturnable<Boolean> cir) {
        if(!FabricLoader.getInstance().isModLoaded("entityculling")) { return; }

        if(!(entity instanceof Player player)){ return; }
        TsuzuitoUtilsConfig config = TsuzuitoUtilsConfig.getInstance();

        if(!config.highlightedPlayersMainToggle) { return; }
        if(!config.highlightedPlayers.contains(player.getGameProfile().name())){ return; }

        ((Cullable) entity).setTimeout();
    }
}
