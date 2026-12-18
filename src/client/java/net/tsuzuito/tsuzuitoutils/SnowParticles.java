package net.tsuzuito.tsuzuitoutils;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

import java.util.Random;

public class SnowParticles {

    private final RenderPipeline renderPipeline;
    private final Identifier textureIdentifier;
    private int x;
    private int y;
    private final int textureStartX;
    private final int textureStartY;
    private final float renderWidth;
    private final float renderHeight;
    private final float textureWidth;
    private final float textureHeight;

    private final Random random = new Random();
    private boolean movingRight = true;

    public SnowParticles(RenderPipeline renderPipeline, Identifier textureIdentifier, int x, int y, int textureStartX, int textureStartY, float renderWidth, float renderHeight, float textureWidth, float textureHeight){
        this.renderPipeline = renderPipeline;
        this.textureIdentifier = textureIdentifier;
        this.textureStartX = textureStartX;
        this.textureStartY = textureStartY;
        this.renderWidth = renderWidth;
        this.renderHeight = renderHeight;
        this.textureWidth = textureWidth;
        this.textureHeight = textureHeight;

        Minecraft minecraft = Minecraft.getInstance();
        int windowWidth = Math.max(1, minecraft.getWindow().getGuiScaledWidth());
        int windowHeight = Math.max(1, minecraft.getWindow().getGuiScaledHeight());

        this.x = random.nextInt(windowWidth);
        this.y = random.nextInt(windowHeight);
    }


    public void render(GuiGraphicsExtractor graphics) {
        graphics.blit(renderPipeline, textureIdentifier, x, y, textureStartX, textureStartY, (int) renderWidth, (int) renderHeight, 3, 3, 3, 3);
    }


    public void tick(){
        Minecraft minecraft = Minecraft.getInstance();
        int windowWidth = minecraft.getWindow().getGuiScaledWidth();
        int windowHeight = minecraft.getWindow().getGuiScaledHeight();
        int spriteWidth = (int) renderWidth;

        if (random.nextInt(20) == 0) {
            movingRight = !movingRight;
        }

        if(movingRight){
            x += 1;
        } else {
            x -= 1;
        }

        if(x < 0){
            x = 0;
            movingRight = true;

        } else if (x > windowWidth - spriteWidth) {
            x = Math.max(0, windowWidth - spriteWidth);
            movingRight = false;

        }

        y += 1;
        resetPosition(windowWidth, windowHeight);
    }

    private void resetPosition(int windowWidth, int windowHeight) {
        if (this.y >= windowHeight) {
            this.y = -(int) renderHeight;
            this.x = windowWidth > 0 ? random.nextInt(Math.max(1, windowWidth - (int) renderWidth + 1)) : 0;
        }
    }
}