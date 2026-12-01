package net.tsuzuito.tsuzuitoutils.mixin;

import dev.tr7zw.entityculling.access.Cullable;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import net.tsuzuito.tsuzuitoutils.config.TsuzuitoUtilsConfig;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

//Entity Culling compatibility
@Mixin(value = LevelExtractor.class, priority = 1100)
public abstract class LevelExtractorMixin {

    @Inject(method = "extractEntity", at = @At("HEAD"))
    private void tsuzuitoUtils$preventCulling(
            Entity entity, float partialTick, CallbackInfoReturnable<EntityRenderState> cir){
        if(!(entity instanceof Player player)) { return; }

        Minecraft minecraft = Minecraft.getInstance();
        if(player == minecraft.player) { return; }

        TsuzuitoUtilsConfig config = TsuzuitoUtilsConfig.getInstance();

        if(!config.highlightedPlayersMainToggle) { return; }
        if(!config.highlightedPlayers.contains(player.getGameProfile().name())) { return; }

        ((Cullable) entity).setTimeout();
    }
}