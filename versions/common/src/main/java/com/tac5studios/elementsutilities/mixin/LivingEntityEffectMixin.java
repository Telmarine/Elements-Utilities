package com.tac5studios.elementsutilities.mixin;

import com.tac5studios.elementsutilities.features.SpawnerMobs;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Spawner mobs can't give players effects (Warden Darkness, Elder Guardian Mining Fatigue, ...). */
@Mixin(LivingEntity.class)
// unused: Mixin calls this method. DataFlowIssue: casting this to the target class is how a mixin reaches it.
@SuppressWarnings({"unused", "DataFlowIssue"})
public abstract class LivingEntityEffectMixin {

    @Inject(method = "addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z",
            at = @At("HEAD"), cancellable = true)
    private void utilities$spawnerMobEffect(MobEffectInstance effect, Entity source, CallbackInfoReturnable<Boolean> cir) {
        if (SpawnerMobs.blockEffect((Entity) (Object) this, source)) cir.setReturnValue(false);
    }
}
