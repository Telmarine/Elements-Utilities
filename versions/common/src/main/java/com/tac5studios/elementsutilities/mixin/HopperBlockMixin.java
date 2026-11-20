package com.tac5studios.elementsutilities.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.tac5studios.elementsutilities.features.SmartHoppers;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HopperBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Smart hoppers: a block change next to a sleeping hopper wakes it. */
@Mixin(HopperBlock.class)
@SuppressWarnings("unused") // Mixin calls these methods
public abstract class HopperBlockMixin {

    @Inject(method = "neighborChanged", at = @At("HEAD"))
    // 1.21.1 passes the neighbour BlockPos, 1.21.2+ an Orientation: only the shared arguments are taken
    private void utilities$wake(CallbackInfo ci, @Local(argsOnly = true) Level level, @Local(argsOnly = true, ordinal = 0) BlockPos pos) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof SmartHoppers.Sleepy hopper) hopper.utilities$wake();
    }
}
