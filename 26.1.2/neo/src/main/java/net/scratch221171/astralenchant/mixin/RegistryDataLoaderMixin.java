package net.scratch221171.astralenchant.mixin;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.server.packs.resources.ResourceManager;
import net.scratch221171.astralenchant.common.enchantment.WrenchAvailability;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RegistryDataLoader.class)
public class RegistryDataLoaderMixin {
    @Inject(
            method =
                    "load(Lnet/minecraft/server/packs/resources/ResourceManager;Ljava/util/List;Ljava/util/List;Ljava/util/concurrent/Executor;Ljava/util/List;)Ljava/util/concurrent/CompletableFuture;",
            at = @At("HEAD"))
    private static void astralenchant$findWrenches(
            ResourceManager resourceManager,
            List<HolderLookup.RegistryLookup<?>> contextRegistries,
            List<RegistryDataLoader.RegistryData<?>> registriesToLoad,
            Executor executor,
            List<Registry.PendingTags<?>> pendingTags,
            CallbackInfoReturnable<CompletableFuture<RegistryAccess.Frozen>> cir) {
        if (registriesToLoad.stream().anyMatch(data -> data.key().equals(Registries.ENCHANTMENT))) {
            WrenchAvailability.beforeEnchantmentsLoad(pendingTags);
        }
    }
}
