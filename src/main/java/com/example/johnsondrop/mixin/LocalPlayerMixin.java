package com.example.johnsondrop.mixin;

import com.example.johnsondrop.Config;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LocalPlayer.class)
public class LocalPlayerMixin {
    @Unique private long johnsondrop$last;
    @Unique private String johnsondrop$item = "";

    @Inject(method = "drop", at = @At("HEAD"), cancellable = true)
    private void johnsondrop$drop(boolean all, CallbackInfoReturnable<Boolean> cir) {
        LocalPlayer player = (LocalPlayer) (Object) this;
        ItemStack stack = player.getMainHandItem();
        boolean slot = Config.c.enabled && Config.c.protect && !stack.isEmpty()
                && Config.c.lockedSlots.contains(player.getInventory().getSelectedSlot());
        if (!slot && !Config.locked(stack)) return;
        long now = System.currentTimeMillis();
        String id = Config.id(stack);
        if (Config.c.pressTwice && id.equals(johnsondrop$item) && now - johnsondrop$last < Config.c.window * 1000) {
            johnsondrop$item = "";
            return;
        }
        johnsondrop$item = id;
        johnsondrop$last = now;
        if (Config.c.sound) net.minecraft.client.Minecraft.getInstance().getSoundManager().play(
                net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(
                        net.minecraft.sounds.SoundEvents.NOTE_BLOCK_BASS.value(), 0.7f));
        if (Config.c.message) player.displayClientMessage(Component.literal("§c" + stack.getHoverName().getString()
                + " ist geschützt" + (Config.c.pressTwice ? " - nochmal Q zum Droppen" : "")), true);
        cir.setReturnValue(false);
    }
}
