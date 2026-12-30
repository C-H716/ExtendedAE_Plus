package com.extendedae_plus_gtladd.util;

import appeng.api.crafting.IPatternDetails;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.KeyCounter;
import com.extendedae_plus.util.smartDoubling.ActualInputPlan;
import com.extendedae_plus.util.smartDoubling.ProviderBatchTargets.InputAdapter;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.gtlcore.gtlcore.api.machine.trait.NotifiableCircuitItemStackHandler;
import org.gtlcore.gtlcore.integration.ae2.AEUtils;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;

/** 按 GTLCore 的实际提取规则和目标机器配置槽生成运输及保留输入计划。 */
public final class GtlcoreProgrammedCircuitBatchCompat implements InputAdapter {
    private final BlockEntity provider;
    private final IPatternDetails pattern;
    private final Map<AEKey, Long> materials;
    private final Map<AEKey, Long> circuits;

    private GtlcoreProgrammedCircuitBatchCompat(BlockEntity provider, IPatternDetails pattern,
            Map<AEKey, Long> materials, Map<AEKey, Long> circuits) {
        this.provider = provider;
        this.pattern = pattern;
        this.materials = materials;
        this.circuits = circuits;
    }

    public static @Nullable InputAdapter create(BlockEntity provider, IPatternDetails pattern) {
        try {
            var inputs = inputAmounts(pattern);
            if (inputs.isEmpty()) return null;
            Map<AEKey, Long> circuits = new LinkedHashMap<>();
            for (var entry : inputs.entrySet()) {
                if (AEUtils.isIntegratedCircuit(entry.getKey())) circuits.put(entry.getKey(), entry.getValue());
            }
            circuits.keySet().forEach(inputs::remove);
            return new GtlcoreProgrammedCircuitBatchCompat(provider, pattern, inputs, circuits);
        } catch (IllegalArgumentException | ArithmeticException invalid) {
            return null;
        }
    }

    /** 与 AEUtils.extractForProcessingPattern 使用相同的输入单位。 */
    public static Map<AEKey, Long> inputAmounts(IPatternDetails pattern) {
        Map<AEKey, Long> amounts = new LinkedHashMap<>();
        for (var input : pattern.getInputs()) {
            var possible = input.getPossibleInputs();
            long quantity = input.getMultiplier();
            if (possible.length != 1 || possible[0].amount() != 1 || quantity <= 0) {
                throw new IllegalArgumentException("Unsupported processing input");
            }
            amounts.merge(possible[0].what(), quantity, Math::addExact);
        }
        return amounts;
    }

    @Override
    public @Nullable ActualInputPlan plan(Direction side, @Nullable KeyCounter[] held) {
        var level = provider.getLevel();
        var targetPos = provider.getBlockPos().relative(side);
        if (level == null || !level.hasChunkAt(targetPos)) return null;

        var retained = Map.<AEKey, Long>of();
        if (!circuits.isEmpty()) {
            var configured = circuitSlot(MetaMachine.getMachine(level, targetPos));
            if (configured != null) {
                var key = AEItemKey.of(configured.getStackInSlot(0));
                // 配置槽只允许一组匹配的配置；CPU 原有的预留电路在接管后全部归还。
                var baseInputs = inputAmounts(EapScaledPatternCompat.unwrap(pattern));
                if (key == null || circuits.size() != 1 || !circuits.containsKey(key)
                        || baseInputs.getOrDefault(key, 0L) > configured.getStackInSlot(0).getCount()) {
                    return null;
                }
                retained = circuits;
            } else if (held == null) {
                // 未确认非消耗槽能力的方向不得据此扩大生产批次。
                return null;
            }
        }

        Map<AEKey, Long> transport = new LinkedHashMap<>(materials);
        if (retained.isEmpty()) transport.putAll(circuits);
        if (held == null) return ActualInputPlan.of(transport, retained, Map.of());

        var actual = new KeyCounter();
        for (var counter : held) {
            if (counter == null) return null;
            actual.addAll(counter);
        }
        long copies = 0;
        for (var entry : transport.entrySet()) {
            long amount = actual.get(entry.getKey());
            long unit = entry.getValue();
            if (amount < unit || amount % unit != 0) return null;
            long count = amount / unit;
            if (copies != 0 && count != copies) return null;
            copies = count;
        }
        if (copies == 0) copies = 1;
        if (!circuits.isEmpty() && retained.isEmpty() && copies != 1) return null;
        final long multiplier = copies;
        transport.replaceAll((key, amount) -> Math.multiplyExact(amount, multiplier));
        var plan = ActualInputPlan.of(transport, retained, Map.of());
        return plan.matchesHeld(held) ? plan : null;
    }

    private static @Nullable NotifiableCircuitItemStackHandler circuitSlot(@Nullable MetaMachine machine) {
        if (machine == null) return null;
        for (var trait : machine.getTraits()) {
            if (trait instanceof NotifiableCircuitItemStackHandler circuit && circuit.getHandlerIO() == IO.IN) {
                return circuit;
            }
        }
        return null;
    }

    @Override
    public void accepted(ActualInputPlan plan) {
        GtlcoreBatchDispatchContext.retainInputs(pattern, plan.retained());
    }
}
