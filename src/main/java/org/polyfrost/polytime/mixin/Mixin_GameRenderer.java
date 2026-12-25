package org.polyfrost.polytime.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
//? if > 1.8.9
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;
import org.polyfrost.polytime.client.PolyTimeClient;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(GameRenderer.class)
public class Mixin_GameRenderer {
    //? if >= 26.3 {
    @WrapMethod(method = "render")
    private void polytime$inline$scopeRender(Operation<Void> original) {
        boolean previous = PolyTimeClient.beginOverride();
        try {
            original.call();
        } finally {
            PolyTimeClient.endOverride(previous);
        }
    }
    //?} elif > 1.8.9 {
    /*@WrapMethod(method = "render")
    private void polytime$inline$scopeRender(DeltaTracker deltaTracker, boolean advanceGameTime, Operation<Void> original) {
        boolean previous = PolyTimeClient.beginOverride();
        try {
            original.call(deltaTracker, advanceGameTime);
        } finally {
            PolyTimeClient.endOverride(previous);
        }
    }
    *///?} else {
    /*@WrapMethod(method = "render(FJ)V")
    private void polytime$inline$scopeRender(float tickDelta, long nanoTime, Operation<Void> original) {
        boolean previous = PolyTimeClient.beginOverride();
        try {
            original.call(tickDelta, nanoTime);
        } finally {
            PolyTimeClient.endOverride(previous);
        }
    }
    *///?}

    //? if >= 26.1 {
    @WrapMethod(method = "extract")
    private void polytime$inline$scopeExtract(DeltaTracker deltaTracker, boolean advanceGameTime, Operation<Void> original) {
        boolean previous = PolyTimeClient.beginOverride();
        try {
            original.call(deltaTracker, advanceGameTime);
        } finally {
            PolyTimeClient.endOverride(previous);
        }
    }
    //?}
}
