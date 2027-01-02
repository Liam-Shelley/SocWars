package com.soc.renderstate;

import com.soc.SocWars;
import com.soc.entities.DecoyEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.entity.state.BipedEntityRenderState;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.util.Identifier;

public class DecoyRenderState extends BipedEntityRenderState {
    private Identifier skin;
    public boolean slim;

    public void update(DecoyEntity entity) {
        final PlayerListEntry playerListEntry = MinecraftClient.getInstance().player.networkHandler.getPlayerListEntry(entity.getPlayer());
        if (playerListEntry != null) {
            this.skin = playerListEntry.getSkinTextures().texture();
            this.slim = playerListEntry.getSkinTextures().model() == SkinTextures.Model.SLIM;
        }
    }

    public Identifier getSkin() {
        return this.skin != null ? this.skin : DefaultSkinHelper.getSteve().texture();
    }
}
