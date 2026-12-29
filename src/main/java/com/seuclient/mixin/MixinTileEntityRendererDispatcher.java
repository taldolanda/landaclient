package com.seuclient.mixin;

import com.seuclient.module.CullingModule;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.tileentity.TileEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TileEntityRendererDispatcher.class)
public class MixinTileEntityRendererDispatcher {
    @Inject(method = "renderTileEntity", at = @At("HEAD"), cancellable = true)
    private void seuclient$cull(TileEntity tile, float partialTicks, int destroyStage, CallbackInfo ci) {
        if (destroyStage < 0 && CullingModule.skipTile(tile)) ci.cancel();
    }
}
