package dev.lumenmc.leash.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.level.gamerules.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The despawn timer discards the trader without touching the leash, which would delete the lead. */
@Mixin(WanderingTrader.class)
public abstract class WanderingTraderMixin {
    @Inject(method = "maybeDespawn", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/npc/wanderingtrader/WanderingTrader;discard()V"))
    private void lumenleash$returnLead(CallbackInfo ci) {
        WanderingTrader self = (WanderingTrader) (Object) this;
        if (!self.isLeashed() || !(self.level() instanceof ServerLevel level)) return;
        if (level.getGameRules().get(GameRules.ENTITY_DROPS)) self.dropLeash();
        else self.removeLeash();
    }
}
