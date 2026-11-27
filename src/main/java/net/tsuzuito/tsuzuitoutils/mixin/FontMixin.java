package net.tsuzuito.tsuzuitoutils.mixin;

import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.network.chat.Style;

import net.tsuzuito.tsuzuitoutils.config.TsuzuitoUtilsConfig;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.ArrayList;


@Mixin(Font.class)
public abstract class FontMixin {
    @ModifyVariable(
            method = "prepareText(Lnet/minecraft/util/FormattedCharSequence;FFIZZI)Lnet/minecraft/client/gui/Font$PreparedText;",
            at = @At("HEAD"),
            argsOnly = true)

    private FormattedCharSequence tsuzuitoUtils$replaceFormattedText(FormattedCharSequence text){
        var config = TsuzuitoUtilsConfig.getInstance();
        if(!config.textReplacerMainToggle){ return text; }

        ArrayList<Integer> characters = new ArrayList<>();
        ArrayList<Style> styles = new ArrayList<>();

        text.accept((index, style, codePoint) -> {
            characters.add(codePoint);
            styles.add(style);

            return true;
        });

        for(String rule : config.textReplacementRules){
            int separator = rule.indexOf('=');
            if(separator <= 0){ continue; }

            String original = rule.substring(0, separator);
            String replacement = rule.substring(separator + 1);

            int[] originalCodePoints = original.codePoints().toArray();
            int[] replacementCodePoints = replacement.codePoints().toArray();

            for (int i = 0; i <= characters.size() - originalCodePoints.length; i++) {
                boolean matched = true;

                for (int j = 0; j < originalCodePoints.length; j++) {
                    if (characters.get(i + j) != originalCodePoints[j]) {
                        matched = false;
                        break;
                    }
                }

                if(matched){
                    Style firstStyle = styles.get(i);

                    int lengthToRemove = originalCodePoints.length;
                    for (int k = 0; k < lengthToRemove; k++) {
                        characters.remove(i);
                        styles.remove(i);
                    }

                    for (int j = 0; j < replacementCodePoints.length; j++) {
                        characters.add(i + j, replacementCodePoints[j]);
                        styles.add(i + j, firstStyle);
                    }
                    i += replacementCodePoints.length - 1;
                }
            }
        }

        return sink -> {
            for (int i = 0; i < characters.size(); i++) {
                int codePoint = characters.get(i);
                Style style = styles.get(i);

                if (!sink.accept(i, style, codePoint)) {
                    return false;
                }
            }
            return true;
        };
    }

    @ModifyVariable(
            method = "width(Ljava/lang/String;)I",
            at = @At("HEAD"),
            argsOnly = true)

    private String tsuzuitoUtils$WidthMixin(String str){
        var config = TsuzuitoUtilsConfig.getInstance();
        if(!config.textReplacerMainToggle){ return str; }

        for(String rule : config.textReplacementRules){
            int separator = rule.indexOf('=');
            if(separator <= 0){ continue; }

            String original = rule.substring(0, separator);
            String replacement = rule.substring(separator + 1);

            str = str.replace(original, replacement);
        }

        return str;
    }

    @ModifyVariable(
            method = "width(Lnet/minecraft/network/chat/FormattedText;)I",
            at = @At("HEAD"),
            argsOnly = true)

    private FormattedText tsuzuitoUtils$WidthMixin(FormattedText text){
        var config = TsuzuitoUtilsConfig.getInstance();
        String temp = text.getString();


        if(!config.textReplacerMainToggle){ return text; }

        for(String rule : config.textReplacementRules){
            int separator = rule.indexOf('=');
            if(separator <= 0){ continue; }


            String original = rule.substring(0, separator);
            String replacement = rule.substring(separator + 1);

            temp = temp.replace(original, replacement);
        }


        return net.minecraft.network.chat.Component.literal(temp);
    }
}