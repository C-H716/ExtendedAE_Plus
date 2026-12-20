package com.extendedae_plus_gtladd.mixin.compat.extendedae;

import appeng.api.crafting.IPatternDetails;
import appeng.api.stacks.KeyCounter;
import appeng.helpers.patternprovider.PatternProviderLogic;
import com.extendedae_plus.api.crafting.ScaledProcessingPattern;
import com.extendedae_plus_gtladd.util.EapScaledPatternCompat;
import com.extendedae_plus_gtladd.util.GtlcoreBatchDispatchContext;
import com.extendedae_plus_gtladd.util.GtlcoreProgrammedCircuitBatchCompat;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** 保证 GTLCore 批次中的全部实际输入数量均由供应器处理。 */
@Mixin(value = PatternProviderLogic.class, remap = false)
public abstract class PatternProviderLogicGtlcoreCircuitDispatchCompatMixin {

    @WrapOperation(
            method = "pushPattern",
            at = @At(value = "INVOKE", target = "Lappeng/api/crafting/IPatternDetails;pushInputsToExternalInventory"
                    + "([Lappeng/api/stacks/KeyCounter;Lappeng/api/crafting/IPatternDetails$PatternInputSink;)V"),
            require = 0
    )
    private void eap$pushAllGtlcoreBatchInputs(
            IPatternDetails pattern,
            KeyCounter[] held,
            IPatternDetails.PatternInputSink sink,
            Operation<Void> original) {
        IPatternDetails dispatchPattern = pattern;
        if (GtlcoreBatchDispatchContext.isDispatching(pattern)
                && GtlcoreProgrammedCircuitBatchCompat.hasGtlcoreBatchedCircuitInput(pattern, held)) {
            if (pattern instanceof ScaledProcessingPattern) {
                dispatchPattern = EapScaledPatternCompat.unwrap(pattern);
            }
        }
        original.call(dispatchPattern, held, sink);
    }
}
