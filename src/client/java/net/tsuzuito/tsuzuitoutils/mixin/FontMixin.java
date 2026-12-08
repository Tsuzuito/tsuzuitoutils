package net.tsuzuito.tsuzuitoutils.mixin;

import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;

import net.tsuzuito.tsuzuitoutils.config.TsuzuitoUtilsConfig;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.ArrayList;

@Mixin(Font.class)
public abstract class FontMixin {

    private static String tsuzuitoUtils$replaceString(String text) {
        var config = TsuzuitoUtilsConfig.getInstance();

        if(!config.textReplacerMainToggle) { return text; }

        for(String rule : config.textReplacementRules){
            int separator = rule.indexOf('=');

            if(separator <= 0) continue;

            String original = rule.substring(0, separator);
            String replacement = rule.substring(separator + 1);

            text = text.replace(original, replacement);
        }
        return text;
    }

    private static FormattedCharSequence tsuzuitoUtils$replaceSequence(FormattedCharSequence text){
        var config = TsuzuitoUtilsConfig.getInstance();

        if(!config.textReplacerMainToggle) { return text; }

        ArrayList<Integer> characters = new ArrayList<>();
        ArrayList<Style> styles = new ArrayList<>();

        text.accept((index, style, codePoint) -> {
            characters.add(codePoint);
            styles.add(style);
            return true;
        });

        for(String rule : config.textReplacementRules) {
            int separator = rule.indexOf('=');

            if(separator <= 0) { continue; }

            String original = rule.substring(0, separator);
            String replacement = rule.substring(separator + 1);

            int[] originalCodePoints = original.codePoints().toArray();
            int[] replacementCodePoints = replacement.codePoints().toArray();

            if(originalCodePoints.length == 0) { continue; }

            for(int i = 0; i <= characters.size() - originalCodePoints.length; i++){
                boolean matched = true;

                for(int j = 0; j < originalCodePoints.length; j++) {
                    if(characters.get(i + j) != originalCodePoints[j]){
                        matched = false;
                        break;
                    }
                }

                if(!matched) { continue; }

                Style firstStyle = styles.get(i);

                for(int k = 0; k < originalCodePoints.length; k++) {
                    characters.remove(i);
                    styles.remove(i);
                }

                for(int j = 0; j < replacementCodePoints.length; j++) {
                    characters.add(i + j, replacementCodePoints[j]);
                    styles.add(i + j, firstStyle);
                }
                i += replacementCodePoints.length - 1;
            }
        }

        return sink -> {
            for (int i = 0; i < characters.size(); i++) {
                if (!sink.accept(i, styles.get(i), characters.get(i))){
                    return false;
                }
            }

            return true;
        };
    }

    @ModifyVariable(
            method = "prepareText(Ljava/lang/String;FFIZI)Lnet/minecraft/client/gui/Font$PreparedText;",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 0)
    private String tsuzuitoUtils$prepareString(String text) {
        return tsuzuitoUtils$replaceString(text);
    }

    @ModifyVariable(
            method = "prepareText(Lnet/minecraft/util/FormattedCharSequence;FFIZZI)Lnet/minecraft/client/gui/Font$PreparedText;",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 0)
    private FormattedCharSequence tsuzuitoUtils$prepareSequence(FormattedCharSequence text){
        return tsuzuitoUtils$replaceSequence(text);
    }


    @ModifyVariable(
            method = "prepare8xTextOutline(Lnet/minecraft/util/FormattedCharSequence;FFI)Lnet/minecraft/client/gui/Font$PreparedText;",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 0)
    private FormattedCharSequence tsuzuitoUtils$prepareOutline(FormattedCharSequence text){
        return tsuzuitoUtils$replaceSequence(text);
    }


    @ModifyVariable(
            method = "width(Ljava/lang/String;)I",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 0)
    private String tsuzuitoUtils$widthString(String text){
        return tsuzuitoUtils$replaceString(text);
    }

    @ModifyVariable(
            method = "width(Lnet/minecraft/network/chat/FormattedText;)I",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 0)
    private FormattedText tsuzuitoUtils$widthFormattedText(FormattedText text){
        var config = TsuzuitoUtilsConfig.getInstance();

        if(!config.textReplacerMainToggle) { return text; }

        return Component.literal(tsuzuitoUtils$replaceString(text.getString()));
    }

    @ModifyVariable(
            method = "width(Lnet/minecraft/util/FormattedCharSequence;)I",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 0)
    private FormattedCharSequence tsuzuitoUtils$widthSequence(FormattedCharSequence text){
        return tsuzuitoUtils$replaceSequence(text);
    }

}