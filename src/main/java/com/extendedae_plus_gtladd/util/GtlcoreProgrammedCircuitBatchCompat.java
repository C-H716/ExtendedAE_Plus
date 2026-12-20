package com.extendedae_plus_gtladd.util;

import appeng.api.crafting.IPatternDetails;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.KeyCounter;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** 检查 GTLCore 仅按样板定义数量提取编程电路、其余输入按批次放大的差异。 */
public final class GtlcoreProgrammedCircuitBatchCompat {

    private static final String PROGRAMMED_CIRCUIT_ID = "gtceu:programmed_circuit";

    private GtlcoreProgrammedCircuitBatchCompat() {
    }

    public static boolean hasGtlcoreBatchedCircuitInput(IPatternDetails pattern, KeyCounter[] held) {
        Map<AEKey, Long> expected = new HashMap<>();
        Set<AEKey> circuitKeys = new HashSet<>();
        for (var input : pattern.getInputs()) {
            if (input == null || input.getMultiplier() <= 0) {
                continue;
            }
            var possibleInputs = input.getPossibleInputs();
            if (possibleInputs == null) {
                continue;
            }
            for (var possible : possibleInputs) {
                if (possible == null || possible.amount() <= 0) {
                    continue;
                }

                AEKey key = possible.what();
                long amount = multiplySaturated(possible.amount(), input.getMultiplier());
                if (amount > 0) {
                    expected.merge(key, amount,
                            GtlcoreProgrammedCircuitBatchCompat::addSaturated);
                    if (isProgrammedCircuit(key)) {
                        circuitKeys.add(key);
                    }
                }
            }
        }
        if (circuitKeys.isEmpty()) {
            return false;
        }

        Map<AEKey, Long> actual = aggregateHeld(held);
        boolean circuitMatchesSinglePattern = false;
        for (AEKey circuit : circuitKeys) {
            long required = expected.getOrDefault(circuit, 0L);
            if (required > 0 && actual.getOrDefault(circuit, 0L) == required) {
                circuitMatchesSinglePattern = true;
                break;
            }
        }
        if (!circuitMatchesSinglePattern) {
            return false;
        }

        for (var entry : actual.entrySet()) {
            if (!circuitKeys.contains(entry.getKey())
                    && entry.getValue() > expected.getOrDefault(entry.getKey(), 0L)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isProgrammedCircuit(AEKey key) {
        if (!(key instanceof AEItemKey itemKey)) {
            return false;
        }
        var id = BuiltInRegistries.ITEM.getKey(itemKey.getItem());
        return id != null && PROGRAMMED_CIRCUIT_ID.equals(id.toString());
    }

    private static Map<AEKey, Long> aggregateHeld(KeyCounter[] held) {
        Map<AEKey, Long> amounts = new HashMap<>();
        if (held == null) {
            return amounts;
        }
        for (KeyCounter counter : held) {
            if (counter == null) {
                continue;
            }
            for (var entry : counter) {
                if (entry.getLongValue() > 0) {
                    amounts.merge(entry.getKey(), entry.getLongValue(),
                            GtlcoreProgrammedCircuitBatchCompat::addSaturated);
                }
            }
        }
        return amounts;
    }

    private static long multiplySaturated(long left, long right) {
        if (left <= 0 || right <= 0) {
            return 0;
        }
        return left > Long.MAX_VALUE / right ? Long.MAX_VALUE : left * right;
    }

    private static long addSaturated(long left, long right) {
        return left > Long.MAX_VALUE - right ? Long.MAX_VALUE : left + right;
    }
}
