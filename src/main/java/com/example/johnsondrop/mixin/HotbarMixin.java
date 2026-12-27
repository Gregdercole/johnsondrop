package com.example.johnsondrop.mixin;

import com.example.johnsondrop.Config;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class HotbarMixin {
    @Inject(method = "renderSlot", at = @At("HEAD"))
    private void johnsondrop$hotbar(GuiGraphics g, int x, int y, DeltaTracker delta, Player player,
                                   ItemStack stack, int seed, CallbackInfo ci) {
        if (Config.extraOn(stack)) Config.extraSlot(g, x, y);
        else if (Config.c.hotbar && Config.highlighted(stack)) Config.slot(g, x, y);
    }
}
