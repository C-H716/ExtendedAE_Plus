package com.extendedae_plus_gtladd.util;

import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.KeyCounter;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.gtlcore.gtlcore.api.machine.trait.NotifiableCircuitItemStackHandler;
import org.jetbrains.annotations.Nullable;

/** 使用 GTLCore 输入总线中已配置的电路满足同配置的样板输入。 */
public final class GtlcoreProgrammedCircuitBatchCompat {
    private GtlcoreProgrammedCircuitBatchCompat() {
    }

    public static @Nullable Inputs useConfiguredCircuit(BlockEntity provider, Direction side, KeyCounter[] held) {
        var level = provider.getLevel();
        var pos = provider.getBlockPos().relative(side);
        if (level == null || !level.hasChunkAt(pos)) {
            return null;
        }
        var machine = MetaMachine.getMachine(level, pos);
        if (machine == null) {
            return null;
        }
        for (var trait : machine.getTraits()) {
            if (trait instanceof NotifiableCircuitItemStackHandler circuit && circuit.getHandlerIO() == IO.IN) {
                var configured = circuit.getStackInSlot(0);
                var key = AEItemKey.of(configured);
                if (key != null) {
                    var inputs = separate(held, key, configured.getCount());
                    if (inputs != null) return inputs;
                }
            }
        }
        return null;
    }

    private static @Nullable Inputs separate(KeyCounter[] held, AEItemKey key, long configured) {
        long needed = 0;
        for (var counter : held) {
            long amount = counter.get(key);
            if (amount < 0 || amount > configured - needed) return null;
            needed += amount;
        }
        if (needed == 0) return null;

        // 专用槽按配置匹配非消耗输入，常规库存只接收本次需要实际写入的材料。
        var transported = held.clone();
        for (int i = 0; i < transported.length; i++) {
            if (held[i].get(key) > 0) {
                transported[i] = new KeyCounter();
                transported[i].addAll(held[i]);
                transported[i].remove(key);
            }
        }
        var retained = new KeyCounter();
        retained.add(key, needed);
        return new Inputs(transported, retained);
    }

    public record Inputs(KeyCounter[] transported, KeyCounter retained) {}
}
