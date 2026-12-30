package com.extendedae_plus_gtladd.util;

import appeng.api.config.Actionable;
import appeng.api.crafting.IPatternDetails;
import appeng.api.networking.crafting.ICraftingProvider;
import appeng.crafting.inv.ICraftingInventory;
import appeng.crafting.pattern.AEProcessingPattern;
import com.extendedae_plus.api.config.SmartDoublingMode;
import com.extendedae_plus.api.smartDoubling.IMachineBatchProvider;
import com.extendedae_plus.api.smartDoubling.ISmartDoublingHolder;
import com.extendedae_plus.config.ModConfig;
import com.extendedae_plus.util.smartDoubling.AdaptiveBatchPreparation;
import com.extendedae_plus.util.smartDoubling.PatternScaler;
import org.gtlcore.gtlcore.integration.ae2.AEUtils;

/** 在 GTLCore 提取输入前，根据 EAP 模式和实际库存确定本次基础配方份数。 */
public final class GtlcoreMachineBatchSelection {
    private GtlcoreMachineBatchSelection() {}

    public static boolean enabled(boolean processing, ICraftingProvider provider) {
        return processing && provider instanceof IMachineBatchProvider
                && provider instanceof ISmartDoublingHolder holder
                && holder.eap$getSmartDoublingMode() == SmartDoublingMode.MACHINE_AWARE;
    }

    public static boolean handles(IPatternDetails pattern) {
        return EapScaledPatternCompat.unwrap(pattern).getClass() == AEProcessingPattern.class;
    }

    public static long operations(ICraftingProvider provider, IPatternDetails pattern, long requested,
            ICraftingInventory inventory) {
        // 已缩放的历史任务由任务计数归一化处理，避免在其执行视图上再次扩大倍数。
        if (requested <= 1 || pattern.getClass() != AEProcessingPattern.class) return 1;
        if (!ModConfig.INSTANCE.smartScalingCycleBatchingEnable && PatternScaler.hasInputOutputOverlap(pattern)) {
            return 1;
        }

        long copies = AdaptiveBatchPreparation.representableLimit(pattern, requested);
        var holder = (ISmartDoublingHolder) provider;
        int localLimit = holder.eap$getEffectiveSmartDoublingLimit(pattern);
        if (localLimit > 0) copies = Math.min(copies, localLimit);

        try {
            var inputs = GtlcoreProgrammedCircuitBatchCompat.inputAmounts(pattern);
            for (var entry : inputs.entrySet()) {
                long unit = entry.getValue();
                boolean fixed = AEUtils.isIntegratedCircuit(entry.getKey());
                long wanted = fixed ? unit : unit * Math.min(copies, Long.MAX_VALUE / unit);
                long available = inventory.extract(entry.getKey(), wanted, Actionable.SIMULATE);
                if (available < unit) return 1;
                if (!fixed) copies = Math.min(copies, available / unit);
            }
        } catch (IllegalArgumentException | ArithmeticException invalid) {
            return 1;
        }

        long capacity = ((IMachineBatchProvider) provider).eap$currentBatchCapacity(pattern, copies);
        // GTLCore 的失败分支以一份配方重试其他供应器，零份不能作为有效执行数量。
        return Math.max(1, Math.min(copies, capacity));
    }
}
