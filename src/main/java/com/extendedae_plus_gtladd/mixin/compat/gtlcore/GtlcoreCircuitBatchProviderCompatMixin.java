package com.extendedae_plus_gtladd.mixin.compat.gtlcore;

import appeng.api.crafting.IPatternDetails;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.KeyCounter;
import appeng.api.util.IConfigManager;
import appeng.helpers.patternprovider.PatternProviderTarget;
import com.extendedae_plus.api.config.SmartDoublingMode;
import com.extendedae_plus.util.smartDoubling.ProviderBatchTargets;
import com.extendedae_plus.util.smartDoubling.ProviderBatchTargets.Dispatch;
import com.extendedae_plus_gtladd.util.GtlcoreBatchDispatchContext;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.Map;

/** 用 GTLCore 实际交给当前方向的材料规划库存写入。 */
@Mixin(value = ProviderBatchTargets.class, remap = false)
public abstract class GtlcoreCircuitBatchProviderCompatMixin {
    @Unique private static final Method EAP_ACTUAL_INPUT_PLANNER = eap$findActualInputPlanner();

    @Inject(method = "prepare", at = @At("HEAD"), cancellable = true, require = 0)
    private static void eap$planGtlcoreActualBatch(
            BlockEntity provider,
            IConfigManager settings,
            Direction side,
            IPatternDetails pattern,
            KeyCounter[] held,
            PatternProviderTarget adapter,
            CallbackInfoReturnable<Dispatch> cir) {
        if (!GtlcoreBatchDispatchContext.needsActualInputs(pattern, held)
                || SmartDoublingMode.get(settings) != SmartDoublingMode.MACHINE_AWARE
                || !(provider.getLevel() instanceof ServerLevel)) {
            return;
        }

        Map<AEKey, Long> actual = eap$aggregateHeld(held);
        if (actual == null || actual.isEmpty()) {
            cir.setReturnValue(Dispatch.REJECTED);
            return;
        }

        if (EAP_ACTUAL_INPUT_PLANNER == null) {
            // 旧版 EAP 由 AE2 使用相同的实际输入执行目标检查与剩余材料重试。
            cir.setReturnValue(null);
            return;
        }

        try {
            cir.setReturnValue((Dispatch) EAP_ACTUAL_INPUT_PLANNER.invoke(null, provider, settings, side, actual, adapter));
        } catch (IllegalAccessException exception) {
            throw new IllegalStateException("无法调用 ExtendedAE Plus 批次派发 API", exception);
        } catch (InvocationTargetException exception) {
            Throwable cause = exception.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            if (cause instanceof Error error) {
                throw error;
            }
            throw new IllegalStateException("ExtendedAE Plus 批次派发规划失败", cause);
        }
    }

    @Unique
    private static Method eap$findActualInputPlanner() {
        try {
            return ProviderBatchTargets.class.getMethod("prepareActualInputs", BlockEntity.class,
                    IConfigManager.class, Direction.class, Map.class, PatternProviderTarget.class);
        } catch (NoSuchMethodException legacyApi) {
            return null;
        }
    }

    @Unique
    private static Map<AEKey, Long> eap$aggregateHeld(KeyCounter[] held) {
        Map<AEKey, Long> amounts = new LinkedHashMap<>();
        if (held == null) {
            return amounts;
        }
        try {
            for (KeyCounter counter : held) {
                if (counter == null) {
                    continue;
                }
                for (var entry : counter) {
                    AEKey key = entry.getKey();
                    long amount = entry.getLongValue();
                    if (amount <= 0) {
                        continue;
                    }
                    amounts.merge(key, amount, Math::addExact);
                }
            }
        } catch (ArithmeticException overflow) {
            return null;
        }
        return amounts;
    }
}
