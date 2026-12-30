package com.extendedae_plus_gtladd.mixin.compat.gtlcore;

import appeng.api.crafting.IPatternDetails;
import appeng.api.networking.crafting.ICraftingPlan;
import com.extendedae_plus.api.crafting.ScaledProcessingPattern;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.LinkedHashMap;
import java.util.Map;

/** 超限 CPU 的任务存档使用基础样板标识，提交时将执行视图还原为基础配方次数。 */
@Mixin(targets = "org.gtlcore.gtlcore.integration.ae2.crafting.transfinite.TransfiniteCraftingJob", remap = false)
public abstract class TransfiniteCraftingJobBatchCompatMixin {
    @WrapOperation(method = "<init>(Lappeng/api/networking/crafting/ICraftingPlan;Lappeng/api/stacks/KeyCounter;"
            + "Lappeng/crafting/CraftingLink;Ljava/lang/Integer;Lappeng/crafting/inv/ListCraftingInventory$ChangeListener;)V",
            at = @At(value = "INVOKE", target = "Lappeng/api/networking/crafting/ICraftingPlan;patternTimes()Ljava/util/Map;"))
    private Map<IPatternDetails, Long> eap$normalizeProcessingTasks(ICraftingPlan plan,
            Operation<Map<IPatternDetails, Long>> original) {
        var tasks = original.call(plan);
        if (tasks.keySet().stream().noneMatch(ScaledProcessingPattern.class::isInstance)) return tasks;
        Map<IPatternDetails, Long> normalized = new LinkedHashMap<>();
        tasks.forEach((pattern, count) -> {
            if (pattern instanceof ScaledProcessingPattern scaled) {
                normalized.merge(scaled.getOriginal(), Math.multiplyExact(count, scaled.getMultiplier()), Math::addExact);
            } else {
                normalized.merge(pattern, count, Math::addExact);
            }
        });
        return normalized;
    }
}
