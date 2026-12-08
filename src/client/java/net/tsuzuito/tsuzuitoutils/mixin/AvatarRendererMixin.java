package net.tsuzuito.tsuzuitoutils.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.player.Player;

import net.tsuzuito.tsuzuitoutils.config.TsuzuitoUtilsConfig;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

@Mixin(AvatarRenderer.class)
public abstract class AvatarRendererMixin {

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void tsuzuitoUtils$glow(Avatar entity, AvatarRenderState state, float partialTicks, CallbackInfo ci){
        if(!(entity instanceof Player player)){ return; }
        TsuzuitoUtilsConfig config = TsuzuitoUtilsConfig.getInstance();
        if(!config.highlightedPlayersMainToggle){ return; }


        if(entity == Minecraft.getInstance().player){ return; }
        if(!config.highlightedPlayers.contains(player.getGameProfile().name())){ return; }

        state.outlineColor = getArgbFromUuid(player.getUUID());
    }

    private static int getArgbFromUuid(UUID uuid) {
        int baseColor = ARGB.color(255, uuid.hashCode());
        return ARGB.setBrightness(baseColor, 0.9F);
    }
}