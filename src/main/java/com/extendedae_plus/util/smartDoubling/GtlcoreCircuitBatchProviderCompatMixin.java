package com.extendedae_plus.util.smartDoubling;

import appeng.api.crafting.IPatternDetails;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.KeyCounter;
import appeng.api.util.IConfigManager;
import appeng.helpers.patternprovider.PatternProviderTarget;
import com.extendedae_plus.api.config.SmartDoublingMode;
import com.extendedae_plus.util.smartDoubling.ProviderBatchTargets.Dispatch;
import com.extendedae_plus_gtladd.util.GtlcoreBatchDispatchContext;
import com.extendedae_plus_gtladd.util.GtlcoreProgrammedCircuitBatchCompat;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.LinkedHashMap;
import java.util.Map;

/** 按 GTLCore 实际预留数量规划含编程电路的完整批次。 */
@Mixin(value = ProviderBatchTargets.class, remap = false)
public abstract class GtlcoreCircuitBatchProviderCompatMixin {

    @Inject(method = "prepare", at = @At("HEAD"), cancellable = true, require = 0)
    private static void eap$planGtlcoreActualBatch(
            BlockEntity provider,
            IConfigManager settings,
            Direction side,
            IPatternDetails pattern,
            KeyCounter[] held,
            PatternProviderTarget adapter,
            CallbackInfoReturnable<Dispatch> cir) {
        if (!GtlcoreBatchDispatchContext.isDispatching(pattern)
                || !GtlcoreProgrammedCircuitBatchCompat.hasGtlcoreBatchedCircuitInput(pattern, held)
                || SmartDoublingMode.get(settings) != SmartDoublingMode.MACHINE_AWARE
                || !(provider.getLevel() instanceof ServerLevel level)) {
            return;
        }

        Map<AEKey, Long> actual = eap$aggregateHeld(held);
        if (actual == null || actual.isEmpty()) {
            cir.setReturnValue(Dispatch.REJECTED);
            return;
        }

        var materials = ProcessingBatchData.Materials.of(actual);
        var target = ProviderBatchTargets.Target.find(
                level, provider.getBlockPos().relative(side), side.getOpposite());
        if (target == null) {
            cir.setReturnValue(Dispatch.REJECTED);
            return;
        }

        var access = target.access(materials, () -> adapter);
        if (access == null) {
            cir.setReturnValue(target.isCurrent() ? null : Dispatch.REJECTED);
            return;
        }

        var plan = access.layout(materials).plan(1, target::isCurrent);
        cir.setReturnValue(target.isCurrent() ? plan : Dispatch.REJECTED);
    }

    private static Map<AEKey, Long> eap$aggregateHeld(KeyCounter[] held) {
        Map<AEKey, Long> amounts = new LinkedHashMap<>();
        if (held == null) {
            return amounts;
        }
        try {
            for (KeyCounter counter : held) {
                if (counter == null) {
                    continue;
                }
                for (var entry : counter) {
                    AEKey key = entry.getKey();
                    long amount = entry.getLongValue();
                    if (amount <= 0) {
                        continue;
                    }
                    if (!ProcessingBatchData.supports(key)) {
                        return null;
                    }
                    amounts.merge(key, amount, Math::addExact);
                }
            }
        } catch (ArithmeticException overflow) {
            return null;
        }
        return amounts;
    }
}
