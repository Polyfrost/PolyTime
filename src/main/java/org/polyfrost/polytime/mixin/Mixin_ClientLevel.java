package org.polyfrost.polytime.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.multiplayer.ClientLevel;
import org.polyfrost.polytime.client.PolyTimeClient;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ClientLevel.class)
public class Mixin_ClientLevel {
    @WrapMethod(method = "animateTick")
    private void polytime$inline$scopeAnimateTick(int x, int y, int z, Operation<Void> original) {
        boolean previous = PolyTimeClient.beginOverride();
        try {
            original.call(x, y, z);
        } finally {
            PolyTimeClient.endOverride(previous);
        }
    }
}
