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
    private void johnsondrop$before(GuiGraphics g, Slot slot, int mouseX, int mouseY, CallbackInfo ci) {
        g.pose().pushMatrix();
        if (Config.extraOn(slot.getItem())) {
            Config.extraSlot(g, slot.x, slot.y);
            return;
        }
        if (!Config.c.inventory || !Config.highlighted(slot.getItem())) return;
        Config.slot(g, slot.x, slot.y);
        float s = Config.c.inventorySize;
        g.pose().translate(slot.x + 8, slot.y + 8);
        g.pose().scale(s, s);
        g.pose().translate(-slot.x - 8, -slot.y - 8);
    }

    @Inject(method = "renderSlot", at = @At("RETURN"))
    private void johnsondrop$after(GuiGraphics g, Slot slot, int mouseX, int mouseY, CallbackInfo ci) {
        g.pose().popMatrix();
    }
}
