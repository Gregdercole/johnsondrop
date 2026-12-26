package com.example.johnsondrop.mixin;

import com.example.johnsondrop.Config;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntityRenderer.class)
public class SizeMixin {
    private static final String RENDER = "render(Lnet/minecraft/world/entity/item/ItemEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V";

    @Inject(method = RENDER, at = @At("HEAD"))
    private void johnsondrop$before(ItemEntity item, float yaw, float delta, PoseStack pose,
                                   MultiBufferSource buffers, int light, CallbackInfo ci) {
        pose.pushPose();
        if (Config.highlighted(item.getItem())) pose.scale(Config.c.size, Config.c.size, Config.c.size);
    }

    @Inject(method = RENDER, at = @At("RETURN"))
    private void johnsondrop$after(ItemEntity item, float yaw, float delta, PoseStack pose,
                                  MultiBufferSource buffers, int light, CallbackInfo ci) {
        pose.popPose();
    }
}
