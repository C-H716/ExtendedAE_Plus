package com.extendedae_plus_gtladd.util;

import appeng.api.crafting.IPatternDetails;

import java.util.function.BooleanSupplier;

/** 记录当前同步执行的 GTLCore 合成样板派发。 */
public final class GtlcoreBatchDispatchContext {

    private static final ThreadLocal<IPatternDetails> ACTIVE_PATTERN = new ThreadLocal<>();

    private GtlcoreBatchDispatchContext() {
    }

    public static boolean call(IPatternDetails pattern, BooleanSupplier dispatch) {
        IPatternDetails previous = ACTIVE_PATTERN.get();
        ACTIVE_PATTERN.set(pattern);
        try {
            return dispatch.getAsBoolean();
        } finally {
            if (previous == null) {
                ACTIVE_PATTERN.remove();
            } else {
                ACTIVE_PATTERN.set(previous);
            }
        }
    }

    public static boolean isDispatching(IPatternDetails pattern) {
        return pattern != null && ACTIVE_PATTERN.get() == pattern;
    }
}
