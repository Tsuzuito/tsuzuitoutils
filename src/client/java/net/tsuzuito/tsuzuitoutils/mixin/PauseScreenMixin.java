package net.tsuzuito.tsuzuitoutils.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.tsuzuito.tsuzuitoutils.config.TsuzuitoUtilsConfig;
import net.tsuzuito.tsuzuitoutils.gui.screens.config.TsuzuitoUtilsModMenu;
import net.tsuzuito.tsuzuitoutils.GifRenderer;

@Mixin(PauseScreen.class)
public abstract class PauseScreenMixin extends Screen {

    protected PauseScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "createPauseMenu", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/layouts/GridLayout;arrangeElements()V"))
    private void FastConfigButtons(CallbackInfo ci) {
        LinearLayout buttonRow = LinearLayout.horizontal().spacing(4);
        TsuzuitoUtilsConfig config = TsuzuitoUtilsConfig.getInstance();

        //Toggle Player Visibility
        SpriteIconButton playerVisibilityButton = SpriteIconButton.builder(Component.literal("play"), button -> {
            boolean playerVisibilityToggleState = config.highlightedPlayersMainToggle;
            if(playerVisibilityToggleState){
                playerVisibilityToggleState = false;
            } else {
                playerVisibilityToggleState = true;
            }
            config.highlightedPlayersMainToggle = playerVisibilityToggleState;
        }, true).sprite(Identifier.fromNamespaceAndPath("tsuzuitoutils", "tsuzuitoutils-playervisibilitybutton"), 16, 16).width(20).build();

        //Toggle TextReplacement
        SpriteIconButton textReplacementButton = SpriteIconButton.builder(Component.literal("text"), button -> {
            boolean textReplacerToggleState = config.textReplacerMainToggle;
            if(textReplacerToggleState){
                textReplacerToggleState = false;
            } else {
                textReplacerToggleState = true;
            }
            config.textReplacerMainToggle = textReplacerToggleState;
        }, true).width(20).sprite(Identifier.fromNamespaceAndPath("tsuzuitoutils", "tsuzuitoutilsc-textreplacementbutton"), 16, 16).build();

        //Open Config screen
        SpriteIconButton configButton = SpriteIconButton.builder(Component.literal(""), button -> {
            this.minecraft.gui.setScreen(TsuzuitoUtilsModMenu.buildMenu(this));
        }, true).width(20).sprite(Identifier.fromNamespaceAndPath("tsuzuitoutils", "tsuzuitoutils-configbutton"), 16, 16).build();

        buttonRow.addChild(playerVisibilityButton);
        buttonRow.addChild(textReplacementButton);
        buttonRow.addChild(configButton);

        buttonRow.arrangeElements();

        FrameLayout.alignInRectangle(
                buttonRow,               // button group
                0, 0,                    // x,y
                this.width, this.height, // width, height
                0.5F, 1.0F               // horizontalAlignment, verticalAlignment
        );
        buttonRow.visitWidgets(this::addRenderableWidget);
    }

    //Gif
    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void renderGif(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta, CallbackInfo ci){
        TsuzuitoUtilsConfig config1 = TsuzuitoUtilsConfig.getInstance();
        if(config1.kawaii){ GifRenderer.render(graphics, this.width, this.height); }
    }
}