package com.extendedae_plus_gtladd.mixin.compat.gtlcore;

import appeng.api.crafting.IPatternDetails;
import appeng.api.networking.crafting.ICraftingProvider;
import appeng.api.stacks.KeyCounter;
import appeng.crafting.execution.CraftingCpuLogic;
import appeng.crafting.inv.ListCraftingInventory;
import appeng.me.service.CraftingService;
import com.bawnorton.mixinsquared.TargetHandler;
import com.extendedae_plus_gtladd.util.EapScaledPatternCompat;
import com.extendedae_plus_gtladd.util.GtlcoreBatchDispatchContext;
import com.extendedae_plus_gtladd.util.GtlcoreMachineBatchSelection;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** 接入 GTLCore 普通 CPU 的基础配方派发、取料前倍率选择和保留输入结算。 */
@Mixin(value = CraftingCpuLogic.class, priority = 4000, remap = false)
public abstract class CraftingCpuSmartDoublingCompatMixin {
    @Shadow @Final private ListCraftingInventory inventory;

    @TargetHandler(mixin = "org.gtlcore.gtlcore.mixin.ae2.logic.CraftingCpuLogicMixin", name = "executeCrafting")
    @WrapOperation(method = "@MixinSquared:Handler", at = @At(value = "INVOKE",
            target = "Lappeng/me/service/CraftingService;getProviders(Lappeng/api/crafting/IPatternDetails;)Ljava/lang/Iterable;"))
    private Iterable<ICraftingProvider> eap$useOriginalPatternForProviderLookup(
            CraftingService service, IPatternDetails pattern, Operation<Iterable<ICraftingProvider>> original) {
        return original.call(service, EapScaledPatternCompat.unwrap(pattern));
    }

    @TargetHandler(mixin = "org.gtlcore.gtlcore.mixin.ae2.logic.CraftingCpuLogicMixin", name = "executeCrafting")
    @WrapOperation(method = "@MixinSquared:Handler", at = @At(value = "INVOKE",
            target = "Lorg/gtlcore/gtlcore/integration/ae2/crafting/CraftingPatternAutoExpand;canAutoExpand(ZLappeng/api/networking/crafting/ICraftingProvider;)Z"))
    private boolean eap$enableMachineBatch(boolean processing, ICraftingProvider provider, Operation<Boolean> original) {
        return GtlcoreMachineBatchSelection.enabled(processing, provider) || original.call(processing, provider);
    }

    @TargetHandler(mixin = "org.gtlcore.gtlcore.mixin.ae2.logic.CraftingCpuLogicMixin", name = "executeCrafting")
    @WrapOperation(method = "@MixinSquared:Handler", at = @At(value = "INVOKE",
            target = "Lorg/gtlcore/gtlcore/integration/ae2/crafting/CraftingPatternAutoExpand;getOperations(ZLappeng/api/networking/crafting/ICraftingProvider;Lappeng/api/crafting/IPatternDetails;J)J"))
    private long eap$selectMachineBatch(boolean processing, ICraftingProvider provider, IPatternDetails pattern,
            long requested, Operation<Long> original) {
        if (GtlcoreMachineBatchSelection.enabled(processing, provider) && GtlcoreMachineBatchSelection.handles(pattern)) {
            return GtlcoreMachineBatchSelection.operations(provider, pattern, requested, inventory);
        }
        return original.call(processing, provider, pattern, requested);
    }

    @TargetHandler(mixin = "org.gtlcore.gtlcore.mixin.ae2.logic.CraftingCpuLogicMixin", name = "executeCrafting")
    @WrapOperation(method = "@MixinSquared:Handler", at = @At(value = "INVOKE",
            target = "Lappeng/api/networking/crafting/ICraftingProvider;pushPattern(Lappeng/api/crafting/IPatternDetails;[Lappeng/api/stacks/KeyCounter;)Z"))
    private boolean eap$dispatchWithGtlcorePatternContext(
            ICraftingProvider provider, IPatternDetails pattern, KeyCounter[] inputs, Operation<Boolean> original) {
        return GtlcoreBatchDispatchContext.call(pattern, inventory, () -> original.call(provider, pattern, inputs));
    }
}
