package dev.lumenmc.leash.mixin;

import dev.lumenmc.leash.Config;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Vanilla hard-codes AbstractVillager.canBeLeashed() to false. Everything else (lead in hand, fence knots,
 * snapping, dropping the lead as an item) is the stock Leashable code, which runs in Entity.interact before
 * the trading screen can open.
 */
@Mixin(AbstractVillager.class)
public abstract class AbstractVillagerMixin {
    @Inject(method = "canBeLeashed", at = @At("HEAD"), cancellable = true)
    private void lumenleash$canBeLeashed(CallbackInfoReturnable<Boolean> cir) {
        Object self = this;
        if (Config.get().allows(self instanceof Villager, self instanceof WanderingTrader)) cir.setReturnValue(true);
    }
}
