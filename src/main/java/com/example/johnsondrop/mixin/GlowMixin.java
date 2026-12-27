package com.example.johnsondrop.mixin;

import com.example.johnsondrop.Config;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public class GlowMixin {
    @Inject(method = "shouldEntityAppearGlowing", at = @At("HEAD"), cancellable = true)
    private void johnsondrop$glow(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (entity instanceof ItemEntity item) {
            var player = Minecraft.getInstance().player;
            if (player != null && Config.c.outline && Config.highlighted(item.getItem())
                    && player.distanceTo(item) <= Config.c.distance
                    && (Config.c.throughWalls || player.hasLineOfSight(item))) cir.setReturnValue(true);
        }
    }
}
