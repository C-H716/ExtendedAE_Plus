package com.extendedae_plus_gtladd.mixin.compat.gtceu;

import appeng.api.crafting.IPatternDetails;
import com.extendedae_plus_gtladd.util.EapScaledPatternCompat;
import com.gregtechceu.gtceu.integration.ae2.machine.MEPatternBufferPartMachine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** 使用原始样板查询 GTCEU ME 样板缓冲区，并保留 CPU 实际预留的输入数量。 */
@Mixin(value = MEPatternBufferPartMachine.class, remap = false)
public abstract class MEPatternBufferScaledPatternCompatMixin {

    @ModifyArg(
            method = "pushPattern",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/google/common/collect/BiMap;containsKey(Ljava/lang/Object;)Z",
                    remap = false
            ),
            index = 0
    )
    private Object eap$useOriginalPatternForPresenceCheck(Object pattern) {
        return eap$unwrapPattern(pattern);
    }

    @ModifyArg(
            method = "pushPattern",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/google/common/collect/BiMap;get(Ljava/lang/Object;)Ljava/lang/Object;",
                    remap = false
            ),
            index = 0
    )
    private Object eap$useOriginalPatternForSlotLookup(Object pattern) {
        return eap$unwrapPattern(pattern);
    }

    @ModifyArg(
            method = "pushPattern",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/gregtechceu/gtceu/integration/ae2/machine/MEPatternBufferPartMachine$InternalSlot;pushPattern"
                            + "(Lappeng/api/crafting/IPatternDetails;[Lappeng/api/stacks/KeyCounter;)V",
                    remap = false
            ),
            index = 0
    )
    private IPatternDetails eap$useOriginalPatternForInputForwarding(IPatternDetails pattern) {
        return EapScaledPatternCompat.unwrap(pattern);
    }

    private static Object eap$unwrapPattern(Object pattern) {
        return pattern instanceof IPatternDetails details
                ? EapScaledPatternCompat.unwrap(details)
                : pattern;
    }
}
