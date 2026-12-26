package com.example.johnsondrop.mixin;

import com.example.johnsondrop.Config;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public class SlotMixin {
    @Inject(method = "renderSlot", at = @At("HEAD"))
    private void johnsondrop$before(GuiGraphics g, Slot slot, CallbackInfo ci) {
        g.pose().pushPose();
        if (!Config.c.inventory || !Config.highlighted(slot.getItem())) return;
        g.fill(slot.x, slot.y, slot.x + 16, slot.y + 16, 0xA0000000 | Config.c.color);
        float s = Config.c.inventorySize;
        g.pose().translate(slot.x + 8, slot.y + 8, 0);
        g.pose().scale(s, s, 1);
        g.pose().translate(-slot.x - 8, -slot.y - 8, 0);
    }

    @Inject(method = "renderSlot", at = @At("RETURN"))
    private void johnsondrop$after(GuiGraphics g, Slot slot, CallbackInfo ci) {
        g.pose().popPose();
    }
}
