package com.example.johnsondrop.mixin;

import com.example.johnsondrop.Config;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MultiPlayerGameMode.class)
public class GameModeMixin {
    @Inject(method = "handleInventoryMouseClick", at = @At("HEAD"), cancellable = true)
    private void johnsondrop$click(int container, int slot, int button, ClickType type, Player player, CallbackInfo ci) {
        if (!Config.c.inInventories) return;
        boolean outside = slot == -999 && type == ClickType.PICKUP
                && Config.locked(player.containerMenu.getCarried());
        boolean thrown = type == ClickType.THROW && slot >= 0
                && Config.locked(player.containerMenu.getSlot(slot).getItem());
        if (outside || thrown) ci.cancel();
    }
}
