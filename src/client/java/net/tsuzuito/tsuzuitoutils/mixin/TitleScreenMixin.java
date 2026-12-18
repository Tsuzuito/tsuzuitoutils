package net.tsuzuito.tsuzuitoutils.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.tsuzuito.tsuzuitoutils.SnowParticles;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Mixin(TitleScreen.class)
public class TitleScreenMixin {

    @Unique
    private static final Identifier TEST_TEXTURE = Identifier.fromNamespaceAndPath("tsuzuitoutils", "textures/gui/test/sneg.png");

    @Unique
    private static final Identifier[] SNOW_TEXTURES = {
            Identifier.fromNamespaceAndPath("tsuzuitoutils", "textures/gui/test/1.png"),
            Identifier.fromNamespaceAndPath("tsuzuitoutils", "textures/gui/test/2.png"),
            Identifier.fromNamespaceAndPath("tsuzuitoutils", "textures/gui/test/3.png"),
            Identifier.fromNamespaceAndPath("tsuzuitoutils", "textures/gui/test/4.png")
    };

    @Unique
    private static final Random RANDOM = new Random();

    @Unique
    private int snowAmount = 30;

    @Unique
    private List<SnowParticles> test = new ArrayList<>();

    @Inject(method = "init", at = @At("TAIL"))
    private void initSnow(CallbackInfo ci) {
        test.clear();
        for (int i = 0; i < snowAmount; i++) {
            Identifier texture = SNOW_TEXTURES[RANDOM.nextInt(SNOW_TEXTURES.length)];
            //graphics.blit(renderPipeline, textureIdentifier, x, y, textureStartX, textureStartY, renderWidth, renderHeight, textureWidth, textureHeight)
            test.add(new SnowParticles(RenderPipelines.GUI_TEXTURED, texture, 0, -50, 0, 0, 9, 9, 3, 3));
        }
    }

    @Inject(method = "extractRenderState", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/TitleScreen;extractPanorama(Lnet/minecraft/client/gui/GuiGraphicsExtractor;F)V",
            shift = At.Shift.AFTER))
    private void renderMyTexture(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a, CallbackInfo ci){
        for (SnowParticles particle : test) {
            particle.render(graphics);
        }
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void addTickCount(CallbackInfo ci){
        for (SnowParticles particle : test) {
            particle.tick();
        }
    }
}
