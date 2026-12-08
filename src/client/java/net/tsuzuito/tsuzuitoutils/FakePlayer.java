package net.tsuzuito.tsuzuitoutils;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.entity.player.PlayerSkin;


public class FakePlayer extends AbstractClientPlayer {

    private final PlayerSkin skin;

    public FakePlayer(ClientLevel level, GameProfile gameProfile, PlayerSkin skin) {
        super(level, gameProfile);
        this.skin = skin;
    }

    @Override
    public PlayerSkin getSkin() {
        return skin;
    }

    @Override
    public boolean isModelPartShown(PlayerModelPart part) {
        return switch (part) {
            case HAT,
                 JACKET,
                 LEFT_SLEEVE,
                 RIGHT_SLEEVE,
                 LEFT_PANTS_LEG,
                 RIGHT_PANTS_LEG,
                 CAPE -> true;

            default -> false;
        };
    }
}