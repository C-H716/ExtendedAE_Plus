package com.extendedae_plus_gtladd.util;

import appeng.api.config.Actionable;
import appeng.api.crafting.IPatternDetails;
import appeng.api.stacks.KeyCounter;
import appeng.crafting.inv.ICraftingInventory;
import appeng.crafting.pattern.AEProcessingPattern;

import java.util.function.BooleanSupplier;

/** 记录当前同步执行的 GTLCore 合成样板派发。 */
public final class GtlcoreBatchDispatchContext {

    private static final ThreadLocal<Dispatch> ACTIVE = new ThreadLocal<>();

    private GtlcoreBatchDispatchContext() {
    }

    public static boolean call(IPatternDetails pattern, KeyCounter[] held, ICraftingInventory inventory,
            BooleanSupplier dispatch) {
        var previous = ACTIVE.get();
        var current = new Dispatch(pattern, held, new KeyCounter());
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
            if (previous == null) {
                ACTIVE.remove();
            } else {
                ACTIVE.set(previous);
            }
        }
    }

    public static boolean isDispatching(IPatternDetails pattern) {
        var active = ACTIVE.get();
        return active != null && active.pattern() == pattern
                && EapScaledPatternCompat.unwrap(pattern).getClass() == AEProcessingPattern.class;
    }

    public static boolean usesAdjustedInputs(IPatternDetails pattern, KeyCounter[] inputs) {
        var active = ACTIVE.get();
        return active != null && active.pattern() == pattern && active.held() != inputs;
    }

    public static boolean needsActualInputs(IPatternDetails pattern, KeyCounter[] inputs) {
        if (!isDispatching(pattern)) return false;
        if (usesAdjustedInputs(pattern, inputs)) return true;
        var definition = pattern.getInputs();
        if (definition.length != inputs.length) return true;
        for (int i = 0; i < inputs.length; i++) {
            var template = definition[i].getPossibleInputs()[0];
            if (inputs[i].get(template.what()) != template.amount() * definition[i].getMultiplier()) {
                return true;
            }
        }
        return false;
    }

    public static void retainInputs(IPatternDetails pattern, KeyCounter retained) {
        var active = ACTIVE.get();
        if (active != null && active.pattern() == pattern) {
            active.retained().addAll(retained);
        }
    }

    private record Dispatch(IPatternDetails pattern, KeyCounter[] held, KeyCounter retained) {}
}
