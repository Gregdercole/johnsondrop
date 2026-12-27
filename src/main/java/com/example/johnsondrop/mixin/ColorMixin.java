package com.example.johnsondrop.mixin;

import com.example.johnsondrop.Config;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class ColorMixin {
    @Inject(method = "getTeamColor", at = @At("HEAD"), cancellable = true)
    private void johnsondrop$color(CallbackInfoReturnable<Integer> cir) {
        if ((Object) this instanceof ItemEntity item) {
            if (Config.c.outline && Config.highlighted(item.getItem())) cir.setReturnValue(Config.color());
        }
    }
}
