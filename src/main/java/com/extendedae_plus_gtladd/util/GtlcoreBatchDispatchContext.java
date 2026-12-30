package com.extendedae_plus_gtladd.util;

import appeng.api.config.Actionable;
import appeng.api.crafting.IPatternDetails;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.KeyCounter;
import appeng.crafting.inv.ICraftingInventory;
import appeng.crafting.pattern.AEProcessingPattern;

import java.util.Map;
import java.util.function.BooleanSupplier;

/** 同步记录一次 GTLCore 派发并在供应器确认接单后归还保留输入。 */
public final class GtlcoreBatchDispatchContext {

    private static final ThreadLocal<Dispatch> ACTIVE = new ThreadLocal<>();

    private GtlcoreBatchDispatchContext() {
    }

    public static boolean call(IPatternDetails pattern, ICraftingInventory inventory, BooleanSupplier dispatch) {
        var previous = ACTIVE.get();
        var current = new Dispatch(pattern, new KeyCounter());
        ACTIVE.set(current);
        try {
            boolean accepted = dispatch.getAsBoolean();
            if (accepted) {
                for (var entry : current.retained()) {
                    inventory.insert(entry.getKey(), entry.getLongValue(), Actionable.MODULATE);
                }
            }
            return accepted;
        } finally {
            if (previous == null) ACTIVE.remove();
            else ACTIVE.set(previous);
        }
    }

    public static boolean isDispatching(IPatternDetails pattern) {
        var active = ACTIVE.get();
        return active != null && active.pattern() == pattern
                && EapScaledPatternCompat.unwrap(pattern).getClass() == AEProcessingPattern.class;
    }

    public static void retainInputs(IPatternDetails pattern, Map<AEKey, Long> retained) {
        var active = ACTIVE.get();
        if (active != null && active.pattern() == pattern) {
            retained.forEach(active.retained()::add);
        }
    }

    private record Dispatch(IPatternDetails pattern, KeyCounter retained) {}
}
