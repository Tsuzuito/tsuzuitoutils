package net.tsuzuito.tsuzuitoutils;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.metadata.IIOMetadata;
import javax.imageio.stream.ImageInputStream;
import javax.imageio.metadata.IIOMetadataNode;

import java.awt.AlphaComposite;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class GifRenderer {

    private static final Logger LOGGER = LogUtils.getLogger();

    private static final Identifier GIF_LOCATION =
            Identifier.fromNamespaceAndPath("tsuzuitoutils", "gifs/kagamitwirl.gif");

    private static final Identifier TEXTURE_LOCATION =
            Identifier.fromNamespaceAndPath("tsuzuitoutils", "dynamic/gif_mascot");

    private static final int DRAW_WIDTH = 128;
    private static final int DRAW_HEIGHT = 128;
    private static final int MARGIN = 0;

    private static final List<GifFrame> frames = new ArrayList<>();

    private static DynamicTexture texture;

    private static int gifWidth;
    private static int gifHeight;

    private static int currentFrame = -1;

    private static long animationStart = -1;

    private static long totalDuration = 0;

    private static boolean loaded = false;
    private static boolean failed = false;

    private record GifFrame(int[] pixels, int delay) {}

    public static void render(
            GuiGraphicsExtractor graphics,
            int screenWidth,
            int screenHeight) {

        if(!loaded && !failed){ loadGif(); }

        if (failed || frames.isEmpty() || texture == null) { return; }

        long currentTime = System.currentTimeMillis();

        if(animationStart == -1) { animationStart = currentTime; }

        long elapsed = (currentTime - animationStart) % totalDuration;

        long accumulatedTime = 0;

        int nextFrame = 0;

        for (int i = 0; i < frames.size(); i++) {
            accumulatedTime += frames.get(i).delay();

            if(elapsed < accumulatedTime){
                nextFrame = i;
                break;
            }
        }

        if(nextFrame != currentFrame){
            currentFrame = nextFrame;

            updateTexture(frames.get(currentFrame).pixels());
        }

        int x = screenWidth - DRAW_WIDTH - MARGIN;
        int y = screenHeight - DRAW_HEIGHT - MARGIN;

        graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                TEXTURE_LOCATION,
                x,
                y,
                0.0F,
                0.0F,
                DRAW_WIDTH,
                DRAW_HEIGHT,
                gifWidth,
                gifHeight
        );
    }

    private static void loadGif() {

        try {
            InputStream input = Minecraft.getInstance()
                    .getResourceManager()
                    .open(GIF_LOCATION);
            try (input;
                 ImageInputStream imageInput = ImageIO.createImageInputStream(input)) {

                if(imageInput == null){
                    throw new IllegalStateException("Could not create GIF input stream");
                }

                var readers = ImageIO.getImageReadersByFormatName("gif");

                if(!readers.hasNext()) {
                    throw new IllegalStateException("GIF reader not found");
                }
                ImageReader reader = readers.next();

                try {

                    reader.setInput(imageInput, false, false);

                    int frameCount = reader.getNumImages(true);

                    if(frameCount <= 0 || frameCount > 500){
                        throw new IllegalStateException("Invalid GIF frame count: " + frameCount);
                    }

                    IIOMetadata streamMetadata = reader.getStreamMetadata();

                    int canvasWidth = 0;
                    int canvasHeight = 0;

                    if(streamMetadata != null){
                        IIOMetadataNode root = (IIOMetadataNode)
                                streamMetadata.getAsTree("javax_imageio_gif_stream_1.0");

                        IIOMetadataNode descriptor = getNode(root, "LogicalScreenDescriptor");

                        if(descriptor != null){
                            canvasWidth = getIntAttribute(descriptor, "logicalScreenWidth");
                            canvasHeight = getIntAttribute(descriptor, "logicalScreenHeight");
                        }
                    }

                    List<BufferedImage> gifFrames = new ArrayList<>();
                    List<Integer> delays = new ArrayList<>();
                    List<Rectangle> frameBounds = new ArrayList<>();
                    List<String> disposals = new ArrayList<>();

                    for(int i = 0; i < frameCount; i++){
                        BufferedImage frame = reader.read(i);

                        IIOMetadata metadata = reader.getImageMetadata(i);

                        IIOMetadataNode root = (IIOMetadataNode) metadata.getAsTree("javax_imageio_gif_image_1.0");

                        IIOMetadataNode descriptor = getNode(root, "ImageDescriptor");
                        IIOMetadataNode control = getNode(root, "GraphicControlExtension");

                        int left = getIntAttribute(descriptor, "imageLeftPosition");
                        int top = getIntAttribute(descriptor, "imageTopPosition");

                        int width = frame.getWidth();
                        int height = frame.getHeight();

                        int delay = 100;

                        String disposal = "none";

                        if (control != null) {
                            delay = getIntAttribute(control, "delayTime") * 10;

                            disposal = control.getAttribute("disposalMethod");
                        }

                        if(delay < 20){
                            delay = 20;
                        }

                        canvasWidth = Math.max(canvasWidth, left + width);
                        canvasHeight = Math.max(canvasHeight, top + height);

                        gifFrames.add(frame);
                        delays.add(delay);
                        frameBounds.add(new Rectangle(left, top, width, height));
                        disposals.add(disposal);
                    }

                    if(canvasWidth <= 0 || canvasHeight <= 0 || canvasWidth > 2048 || canvasHeight > 2048){
                        throw new IllegalStateException("Invalid GIF dimensions");
                    }

                    gifWidth = canvasWidth;
                    gifHeight = canvasHeight;

                    BufferedImage canvas = new BufferedImage(canvasWidth, canvasHeight, BufferedImage.TYPE_INT_ARGB);

                    BufferedImage previousCanvas = null;
                    Rectangle previousBounds = null;
                    String previousDisposal = "none";

                    for(int i = 0; i < frameCount; i++){
                        if(previousBounds != null){

                            if(previousDisposal.equals("restoreToBackgroundColor")){
                                Graphics2D graphics = canvas.createGraphics();

                                graphics.setComposite(AlphaComposite.Clear);

                                graphics.fill(previousBounds);

                                graphics.dispose();

                            } else if (previousDisposal.equals("restoreToPrevious")
                                    && previousCanvas != null) {
                                canvas = copyImage(previousCanvas);
                            }
                        }
                        previousCanvas = copyImage(canvas);

                        BufferedImage frame = gifFrames.get(i);

                        Rectangle bounds = frameBounds.get(i);

                        Graphics2D graphics = canvas.createGraphics();

                        graphics.setComposite(AlphaComposite.SrcOver);

                        graphics.drawImage(frame, bounds.x, bounds.y, null);

                        graphics.dispose();

                        int[] pixels = canvas.getRGB(0, 0, canvasWidth, canvasHeight, null, 0, canvasWidth);

                        frames.add(new GifFrame(pixels, delays.get(i)));

                        totalDuration += delays.get(i);

                        previousBounds = bounds;
                        previousDisposal = disposals.get(i);
                    }

                    NativeImage image = createNativeImage(frames.get(0).pixels(), canvasWidth, canvasHeight);

                    texture = new DynamicTexture(() -> "TsuzuitoUtils GIF", image);

                    Minecraft.getInstance().getTextureManager().register(TEXTURE_LOCATION, texture);

                    loaded = true;

                    LOGGER.info("Loaded GIF with {} frames ({}x{})", frameCount, canvasWidth, canvasHeight);

                } finally {
                    reader.dispose();
                }
            }

        } catch (Exception e) {
            failed = true;

            LOGGER.error("Failed to load GIF", e);
        }
    }

    private static void updateTexture(int[] pixels) {
        if(texture == null){
            return;
        }

        NativeImage image = texture.getPixels();

        int width = image.getWidth();
        int height = image.getHeight();

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                image.setPixel(x, y, pixels[y * width + x]);
            }
        }
        texture.upload();
    }

    private static NativeImage createNativeImage(int[] pixels, int width, int height) {
        NativeImage image = new NativeImage(NativeImage.Format.RGBA, width, height, false);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                image.setPixel(x, y, pixels[y * width + x]);
            }
        }
        return image;
    }

    private static int toABGR(int argb) {
        return (argb & 0xFF00FF00) | ((argb & 0x00FF0000) >> 16) | ((argb & 0x000000FF) << 16);
    }

    private static BufferedImage copyImage(BufferedImage source) {
        BufferedImage copy = new BufferedImage(source.getWidth(), source.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = copy.createGraphics();

        graphics.drawImage(source, 0, 0, null);

        graphics.dispose();

        return copy;
    }

    private static IIOMetadataNode getNode(IIOMetadataNode root, String name){
        for (int i = 0; i < root.getLength(); i++) {
            if (root.item(i).getNodeName().equals(name)) {
                return (IIOMetadataNode) root.item(i);
            }
        }
        return null;
    }

    private static int getIntAttribute(IIOMetadataNode node, String attribute){
        if (node == null) { return 0; }

        String value = node.getAttribute(attribute);

        if (value == null || value.isEmpty()) { return 0; }

        return Integer.parseInt(value);
    }
}
