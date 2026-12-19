package org.polyfrost.polytime.mixin;

//? if < 26.1 {
/*import net.minecraft.client.multiplayer.ClientLevel;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.polyfrost.polytime.client.PolyTimeClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
//? if = 1.8.9 {
/^import net.minecraft.client.Minecraft;
import net.minecraft.world.level.storage.LevelData;
^///?}

//~ if = 1.8.9 'ClientLevel.ClientLevelData' -> 'LevelData'
@Mixin(ClientLevel.ClientLevelData.class)
public class Mixin_ClientLevelData {
    @ModifyReturnValue(method = "getDayTime", at = @At("RETURN"))
    //? if = 1.8.9 {
    /^// identity check, so only the client world's data gets the overridden time
    @SuppressWarnings("ReferenceEquality")
    ^///?}
    private long polytime$overrideDayTime(long ticks) {
        //? if = 1.8.9
        //if (Minecraft.getInstance().level == null || Minecraft.getInstance().level.getData() != (Object) this) return ticks;
        return PolyTimeClient.getShouldOverride() ? PolyTimeClient.adjustTicks(ticks) : ticks;
    }
}
*///?}
