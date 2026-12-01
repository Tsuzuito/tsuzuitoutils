package net.tsuzuito.tsuzuitoutils.mixin;


import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;

import net.minecraft.client.gui.components.PlayerTabOverlay;

import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Scoreboard;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public class HudMixin {

    @Shadow private PlayerTabOverlay tabList;

    @Shadow private Minecraft minecraft;

    @Inject(method = "extractTabList", at = @At("TAIL"))
    private void setTabVisibleOnSinglePlayer(
            GuiGraphicsExtractor graphics,
            DeltaTracker deltaTracker,
            CallbackInfo ci
    ) {
        Scoreboard scoreboard = this.minecraft.level.getScoreboard();
        Objective displayObjective = scoreboard.getDisplayObjective(DisplaySlot.LIST);

        boolean shouldForceRender = this.minecraft.isLocalServer()
                        && this.minecraft.player.connection.getListedOnlinePlayers().size() <= 1
                        && displayObjective == null;

        if(shouldForceRender && this.minecraft.options.keyPlayerList.isDown()){
            this.tabList.setVisible(true);

            graphics.nextStratum();

            this.tabList.extractRenderState(graphics, graphics.guiWidth(), scoreboard, displayObjective);
        }
    }
}
