package net.tsuzuito.tsuzuitoutils;

import com.mojang.authlib.GameProfile;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

import java.util.UUID;

public class SpawnFakePlayer {

    public SpawnFakePlayer(Minecraft client){
        var player = client.player;

        GameProfile test = new GameProfile(UUID.randomUUID(), client.player.getGameProfile().name());
        FakePlayer fakePlayer = new FakePlayer(client.level, test, client.player.getSkin());

        fakePlayer.setId(161364958);


        double distance = -2.0;

        var look = player.getLookAngle();

        double x = player.getX() - Math.sin(Math.toRadians(player.getYRot())) * distance;
        double z = player.getZ() + Math.cos(Math.toRadians(player.getYRot())) * distance;

        fakePlayer.setPos(x, player.getY(), z);

        fakePlayer.noPhysics = true;

        System.out.println("View Y:" + client.player.yRotO + " X: " + client.player.xRotO);
        System.out.println("Body Y:" + client.player.yBodyRot + " Y0: " + client.player.yBodyRotO);
        System.out.println(client.player.walkAnimation);

        fakePlayer.setXRot(client.player.xRotO);
        fakePlayer.setYRot(client.player.yRotO);

        fakePlayer.setYBodyRot(client.player.yBodyRot);


        client.level.addEntity(fakePlayer);
    }
}
