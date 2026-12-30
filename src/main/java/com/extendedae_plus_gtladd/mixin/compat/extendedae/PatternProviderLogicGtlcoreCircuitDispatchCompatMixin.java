package com.extendedae_plus_gtladd.mixin.compat.extendedae;

import appeng.api.crafting.IPatternDetails;
import appeng.crafting.pattern.AEProcessingPattern;
import appeng.helpers.patternprovider.PatternProviderLogic;
import appeng.helpers.patternprovider.PatternProviderLogicHost;
import com.extendedae_plus.api.smartDoubling.IMachineBatchProvider;
import com.extendedae_plus.util.smartDoubling.ProviderBatchTargets.InputAdapter;
import com.extendedae_plus_gtladd.util.EapScaledPatternCompat;
import com.extendedae_plus_gtladd.util.GtlcoreBatchDispatchContext;
import com.extendedae_plus_gtladd.util.GtlcoreProgrammedCircuitBatchCompat;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/** 为 EAP 的容量计算、预留校验和提交提供 GTLCore 普通库存输入语义。 */
@Mixin(value = PatternProviderLogic.class, remap = false)
public abstract class PatternProviderLogicGtlcoreCircuitDispatchCompatMixin implements IMachineBatchProvider {
    @Shadow @Final private PatternProviderLogicHost host;

    @Override
    public @Nullable InputAdapter eap$inputAdapter(IPatternDetails pattern, boolean dispatching) {
        if (EapScaledPatternCompat.unwrap(pattern).getClass() != AEProcessingPattern.class
                || dispatching && !GtlcoreBatchDispatchContext.isDispatching(pattern)) {
            return null;
        }
        return GtlcoreProgrammedCircuitBatchCompat.create(host.getBlockEntity(), pattern);
    }
}
