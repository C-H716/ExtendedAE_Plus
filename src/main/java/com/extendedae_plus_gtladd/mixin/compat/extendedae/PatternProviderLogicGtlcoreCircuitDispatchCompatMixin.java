package com.extendedae_plus_gtladd.mixin.compat.extendedae;

import appeng.api.crafting.IPatternDetails;
import appeng.api.stacks.KeyCounter;
import appeng.helpers.patternprovider.PatternProviderLogic;
import appeng.helpers.patternprovider.PatternProviderLogicHost;
import appeng.util.ConfigManager;
import com.extendedae_plus.api.config.SmartDoublingMode;
import com.extendedae_plus_gtladd.util.GtlcoreBatchDispatchContext;
import com.extendedae_plus_gtladd.util.GtlcoreProgrammedCircuitBatchCompat;
import com.extendedae_plus_gtladd.util.GtlcoreProgrammedCircuitBatchCompat.Inputs;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.core.Direction;
import org.gtlcore.gtlcore.integration.ae2.AEUtils;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 保证 GTLCore 批次中的全部实际输入数量均由供应器处理。 */
@Mixin(value = PatternProviderLogic.class, remap = false)
public abstract class PatternProviderLogicGtlcoreCircuitDispatchCompatMixin {
    @Shadow @Final private PatternProviderLogicHost host;
    @Shadow @Final private ConfigManager configManager;

    @Unique
    private static final String EXTERNAL_PUSH = "Lappeng/api/crafting/IPatternDetails;pushInputsToExternalInventory"
            + "([Lappeng/api/stacks/KeyCounter;Lappeng/api/crafting/IPatternDetails$PatternInputSink;)V";

    @ModifyArg(method = "pushPattern", at = @At(value = "INVOKE",
            target = "Lappeng/helpers/patternprovider/PatternProviderLogic;adapterAcceptsAll"
                    + "(Lappeng/helpers/patternprovider/PatternProviderTarget;[Lappeng/api/stacks/KeyCounter;)Z"),
            index = 1)
    private KeyCounter[] eap$planWithConfiguredCircuit(KeyCounter[] held,
            @Local(argsOnly = true) IPatternDetails pattern, @Local(ordinal = 0) Direction side,
            @Share("gtlCircuitInputs") LocalRef<Inputs> planned) {
        var inputs = GtlcoreBatchDispatchContext.isDispatching(pattern)
                && SmartDoublingMode.get(configManager) == SmartDoublingMode.MACHINE_AWARE
                ? GtlcoreProgrammedCircuitBatchCompat.useConfiguredCircuit(host.getBlockEntity(), side, held)
                : null;
        planned.set(inputs);
        return inputs == null ? held : inputs.transported();
    }

    @ModifyArg(method = "pushPattern", at = @At(value = "INVOKE", target = EXTERNAL_PUSH), index = 0)
    private KeyCounter[] eap$usePlannedInputs(KeyCounter[] held,
            @Share("gtlCircuitInputs") LocalRef<Inputs> planned) {
        var inputs = planned.get();
        return inputs == null ? held : inputs.transported();
    }

    @WrapOperation(
            method = "pushPattern",
            at = @At(value = "INVOKE", target = EXTERNAL_PUSH)
    )
    private void eap$pushAllGtlcoreBatchInputs(
            IPatternDetails pattern,
            KeyCounter[] held,
            IPatternDetails.PatternInputSink sink,
            Operation<Void> original) {
        if (GtlcoreBatchDispatchContext.needsActualInputs(pattern, held)) {
            AEUtils.pushInputsToMEPatternBufferInventory(held, sink);
        } else {
            original.call(pattern, held, sink);
        }
    }

    @Inject(method = "pushPattern", at = @At(value = "INVOKE",
            target = "Lappeng/helpers/patternprovider/PatternProviderLogic;sendStacksOut()Z"))
    private void eap$retainConfiguredCircuit(IPatternDetails pattern, KeyCounter[] held,
            CallbackInfoReturnable<Boolean> cir, @Share("gtlCircuitInputs") LocalRef<Inputs> planned) {
        var inputs = planned.get();
        if (inputs != null) {
            GtlcoreBatchDispatchContext.retainInputs(pattern, inputs.retained());
        }
    }
}
