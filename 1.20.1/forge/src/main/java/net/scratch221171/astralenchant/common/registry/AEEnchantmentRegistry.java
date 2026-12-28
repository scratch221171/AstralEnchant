package net.scratch221171.astralenchant.common.registry;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.scratch221171.astralenchant.Constants;
import net.scratch221171.astralenchant.common.enchantment.AEEnchantment;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import org.jetbrains.annotations.Nullable;

/** {@link AEEnchantments}の定義をもとに、エンチャントの実体を登録する。 */
public class AEEnchantmentRegistry {
    public static final DeferredRegister<Enchantment> REGISTER =
            DeferredRegister.create(ForgeRegistries.ENCHANTMENTS, Constants.MODID);
    private static final Map<ResourceKey<Enchantment>, RegistryObject<Enchantment>> ENTRIES = new LinkedHashMap<>();

    static {
        for (var key : AEEnchantments.getAll()) {
            ENTRIES.put(
                    key,
                    REGISTER.register(
                            key.location().getPath(), () -> new AEEnchantment(key, AEEnchantments.getDefinition(key))));
        }
    }

    /** エンチャントの実体。登録が終わる前はnull */
    public static @Nullable Enchantment get(ResourceKey<Enchantment> key) {
        var entry = ENTRIES.get(key);
        return entry != null && entry.isPresent() ? entry.get() : null;
    }

    public static void register(IEventBus eventBus) {
        REGISTER.register(eventBus);
    }
}
