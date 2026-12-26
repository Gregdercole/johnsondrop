package com.example.johnsondrop.mixin;

import com.example.johnsondrop.Highlightable;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ItemEntityRenderState.class)
public class StateMixin implements Highlightable {
    @Unique private boolean johnsondrop$highlighted;

    @Override
    public boolean johnsondrop$isHighlighted() { return johnsondrop$highlighted; }

    @Override
    public void johnsondrop$setHighlighted(boolean value) { johnsondrop$highlighted = value; }
}
