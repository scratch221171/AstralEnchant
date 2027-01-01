package net.scratch221171.astralenchant.common.enchantment.handler;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.scratch221171.astralenchant.ModUtils;
import net.scratch221171.astralenchant.common.energy.ElectrificationEnergyStorage;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.registry.AEDataComponents;
import net.scratch221171.astralenchant.common.util.AEUtil;
import net.scratch221171.astralenchant.config.ServerConfig.EnchantmentSettings.Electrification;
import org.jspecify.annotations.Nullable;

public class ElectrificationHandler {
    private static final EquipmentSlot[] ARMOR_SLOTS = {
        EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };
    private static final String PROJECTILE_KEY =
            ModUtils.loc("electrification_multiplier").toString();
    private static final int REFILL_INTERVAL = 10;
    private static final List<ItemAbility> GEAR_ABILITIES = List.of(
            ItemAbilities.PICKAXE_DIG,
            ItemAbilities.AXE_DIG,
            ItemAbilities.SHOVEL_DIG,
            ItemAbilities.HOE_DIG,
            ItemAbilities.SWORD_DIG);

    /** 今受けている攻撃で電力を使った防具と、その倍率 */
    private static final Map<ItemStack, Integer> USED_ARMOR = new IdentityHashMap<>();

    /** このtickに攻撃に使われた武器と、その持ち主 */
    private static final Map<ItemStack, Player> USED_WEAPONS = new IdentityHashMap<>();

    /** このtickに耐久値を減らす処理を通ったアイテム */
    private static final Set<ItemStack> WORN = Collections.newSetFromMap(new IdentityHashMap<>());

    private static @Nullable ItemStack wearing;
    private static @Nullable ItemStack lastWorn;
    private static @Nullable ItemStack shooting;
    private static @Nullable Shot lastShot;
    private static @Nullable Use using;

    private record Shot(LivingEntity shooter, int multiplier) {}

    /** プレイヤーが今使っている道具 */
    private static class Use {
        private final ItemStack stack;
        private final Player user;
        private int multiplier;

        private Use(ItemStack stack, Player user, int multiplier) {
            this.stack = stack;
            this.user = user;
            this.multiplier = multiplier;
        }
    }

    /** 本来の窓口を、通電の分を上乗せしたもので包む */
    public static @Nullable IEnergyStorage wrap(ItemStack stack, @Nullable IEnergyStorage base) {
        return getLevel(stack) > 0 ? new ElectrificationEnergyStorage(stack, base) : base;
    }

    private static @Nullable ElectrificationEnergyStorage getStorage(ItemStack stack) {
        if (getLevel(stack) <= 0) return null;
        return stack.getCapability(Capabilities.EnergyStorage.ITEM) instanceof ElectrificationEnergyStorage storage
                ? storage
                : null;
    }

    /** もともと電力で動く道具、武器、防具。タグに入っていなくても付けられるようにする */
    public static boolean isElectricGear(ItemStack stack) {
        return stack.getCapability(Capabilities.EnergyStorage.ITEM) != null
                && (stack.getItem().isEnchantable(stack)
                        || stack.has(DataComponents.TOOL)
                        || isArmor(stack)
                        || GEAR_ABILITIES.stream().anyMatch(stack::canPerformAction)
                        || stack.getAttributeModifiers().modifiers().stream()
                                .anyMatch(entry -> entry.attribute().is(Attributes.ATTACK_DAMAGE)
                                        && entry.modifier().amount() > 0));
    }

    public static int getLevel(ItemStack stack) {
        if (stack.getCount() != 1 || !stack.isEnchanted()) return 0;
        return AEUtil.getEnchantmentLevel(AEEnchantments.ELECTRIFICATION, stack);
    }

    public static int getMultiplier(int level) {
        var multipliers = Electrification.PERFORMANCE_MULTIPLIERS.get();
        if (level <= 0 || multipliers.isEmpty()) return 1;
        if (level <= multipliers.size()) return multipliers.get(level - 1);
        long extra = (long) (level - multipliers.size()) * Electrification.MULTIPLIER_PER_EXTRA_LEVEL.getAsInt();
        return clamp(multipliers.get(multipliers.size() - 1) + extra);
    }

    public static int getCapacity(int level) {
        if (level <= 0) return 0;
        long capacity = Electrification.BASE_CAPACITY.getAsInt();
        for (int i = 1; i < level && capacity < Integer.MAX_VALUE; i++) {
            capacity *= Electrification.CAPACITY_GROWTH.getAsInt();
        }
        return clamp(capacity);
    }

    /** レベルが下がって容量からはみ出た分は含めない */
    public static int getStoredEnergy(ItemStack stack, int capacity) {
        return Math.min(stack.getOrDefault(AEDataComponents.STORED_ENERGY, 0), capacity);
    }

    public static void setStoredEnergy(ItemStack stack, int energy) {
        if (energy > 0) {
            stack.set(AEDataComponents.STORED_ENERGY, energy);
        } else {
            stack.remove(AEDataComponents.STORED_ENERGY);
        }
    }

    /** 残量のほかに違いがあるかどうかを調べるため、残量だけを{@code other}に揃える */
    public static ItemStack withEnergyOf(ItemStack stack, ItemStack other) {
        Integer energy = other.get(AEDataComponents.STORED_ENERGY);
        if (Objects.equals(stack.get(AEDataComponents.STORED_ENERGY), energy) || !ItemStack.isSameItem(stack, other))
            return stack;
        ItemStack copy = stack.copy();
        setStoredEnergy(copy, energy == null ? 0 : energy);
        return copy;
    }

    public static void refill(ItemStack stack, Level level) {
        if (level.isClientSide || level.getGameTime() % REFILL_INTERVAL != 0) return;
        if (!stack.has(AEDataComponents.STORED_ENERGY)) return;
        var storage = getStorage(stack);
        if (storage != null) storage.refillBase();
    }

    private static long getCost(ElectrificationEnergyStorage storage, int multiplier, int wear) {
        long perDurability = Electrification.ENERGY_PER_DURABILITY.getAsInt();
        // 耐久値が減らない分は、電力で払う
        if (hasNoWear(storage)) perDurability += Electrification.UNBREAKABLE_ENERGY_PER_DURABILITY.getAsInt();
        long squared = clamp((long) multiplier * multiplier);
        return Math.max(1, Math.min(perDurability * squared, Integer.MAX_VALUE) * wear);
    }

    private static boolean hasNoWear(ElectrificationEnergyStorage storage) {
        return storage.base() != null || !storage.stack().isDamageableItem();
    }

    /** 電力が1回分に足りないときは1 */
    public static int getPoweredMultiplier(ItemStack stack) {
        var storage = getStorage(stack);
        if (storage == null) return 1;
        int multiplier = getMultiplier(getLevel(stack));
        return storage.consume(getCost(storage, multiplier, 1), true) ? multiplier : 1;
    }

    /** 払えなかったときは1を返す */
    private static int useEnergy(ItemStack stack, int wear, @Nullable LivingEntity user) {
        if (user != null && user.hasInfiniteMaterials()) return getPoweredMultiplier(stack);
        var storage = getStorage(stack);
        if (storage == null) return 1;
        int multiplier = getMultiplier(getLevel(stack));
        return storage.consume(getCost(storage, multiplier, wear), false) ? multiplier : 1;
    }

    /** 耐久力で軽減される前の、減る耐久値を増やす */
    public static int startWearing(ItemStack stack, int wear, @Nullable LivingEntity user) {
        wearing = stack;
        return multiplyWear(stack, wear, user);
    }

    public static void stopWearing() {
        wearing = null;
    }

    /** {@link ItemStack#hurtAndBreak}を通さずに耐久値を減らすmodの道具のため */
    public static int multiplyDirectWear(ItemStack stack, int wear) {
        return wearing == stack ? wear : multiplyWear(stack, wear, null);
    }

    private static int multiplyWear(ItemStack stack, int wear, @Nullable LivingEntity user) {
        if (wear <= 0) return wear;
        var storage = getStorage(stack);
        if (storage == null) return wear;
        // 1回の攻撃で何度も減らすmodの電動の道具に、何度も払わせない
        if (storage.base() != null && USED_WEAPONS.containsKey(stack) && WORN.contains(stack)) return wear;
        WORN.add(stack);
        lastWorn = stack;
        boolean hasNoWear = hasNoWear(storage);
        // 減る量を電力の消費量として使うmodもあるので、電動の道具では量に関わらず1回分にする
        int multiplier = useEnergy(stack, storage.base() == null ? wear : 1, user);
        USED_ARMOR.put(stack, multiplier);
        if (using != null && using.stack == stack) using.multiplier = multiplier;
        if (user != null) lastShot = new Shot(user, multiplier);
        return hasNoWear ? wear : clamp((long) multiplier * multiplier * wear);
    }

    public static void multiplyBreakSpeed(PlayerEvent.BreakSpeed event) {
        ItemStack stack = event.getEntity().getMainHandItem();
        int multiplier = getPoweredMultiplier(stack);
        if (multiplier > 1 && isEffective(stack, event.getState())) {
            event.setNewSpeed(event.getNewSpeed() * multiplier);
        }
    }

    /** 効率強化と同じく、適した道具で掘るときだけ速くする */
    private static boolean isEffective(ItemStack stack, BlockState state) {
        return stack.getDestroySpeed(state) > 1;
    }

    /** 耐久値を減らす処理を通らない道具にも、壊したブロックごとに電力を払わせる */
    public static void mineBlock(
            ItemStack stack, Level level, BlockState state, BlockPos pos, Player player, Runnable original) {
        if (level.isClientSide || getLevel(stack) <= 0) {
            original.run();
            return;
        }
        boolean effective = state.getDestroySpeed(level, pos) != 0 && isEffective(stack, state);
        ItemStack outer = lastWorn;
        lastWorn = null;
        original.run();
        if (effective && lastWorn != stack) useEnergy(stack, 1, player);
        lastWorn = outer;
    }

    /** 採掘の処理を通らずに、自分でブロックを壊すmodの道具のため */
    public static void payForBlock(ItemStack stack, Player player) {
        useEnergy(stack, 1, player);
    }

    public static float multiplyDamage(LivingEntity target, DamageSource source, float damage) {
        if (damage <= 0 || target.level().isClientSide) return damage;
        if (source.getDirectEntity() instanceof Projectile projectile) {
            return damage * Math.max(1, projectile.getPersistentData().getInt(PROJECTILE_KEY));
        }
        if (isFromUse(target, source)) return damage * using.multiplier;
        ItemStack weapon = getMeleeWeapon(source);
        return weapon == null ? damage : damage * getPoweredMultiplier(weapon);
    }

    /** 近接攻撃でも発射物でもない攻撃をする武器のため、使っている間に本人が与えたダメージを、その武器の攻撃とみなす */
    public static <T> T use(ItemStack stack, Level level, LivingEntity user, Supplier<T> original) {
        if (level.isClientSide || !(user instanceof Player player)) return original.get();
        int multiplier = isArmor(stack) ? 1 : getPoweredMultiplier(stack);
        Use outer = using;
        using = multiplier > 1 ? new Use(stack, player, multiplier) : null;
        try {
            return original.get();
        } finally {
            using = outer;
        }
    }

    private static boolean isFromUse(LivingEntity target, DamageSource source) {
        return using != null
                && target != using.user
                && isUserOrNull(source.getDirectEntity())
                && isUserOrNull(source.getEntity())
                && (source.getDirectEntity() != null || source.getEntity() != null)
                && !source.is(DamageTypes.THORNS)
                && !ReprisalHandler.isStriking();
    }

    private static boolean isUserOrNull(@Nullable Entity entity) {
        return entity == null || entity == using.user;
    }

    /** 近接攻撃に使われた武器。遠距離武器や防具で殴ったときは含めない */
    private static @Nullable ItemStack getMeleeWeapon(DamageSource source) {
        // 擬写で返す攻撃は、受けたダメージを基準に決まる
        if (ReprisalHandler.isStriking()) return null;
        if (!(source.getDirectEntity() instanceof LivingEntity attacker) || attacker != source.getEntity()) return null;
        ItemStack weapon = attacker.getWeaponItem();
        if (weapon.getItem() instanceof ProjectileWeaponItem || isArmor(weapon)) return null;
        return isMelee(source) || isElectricAttack(source, weapon) ? weapon : null;
    }

    /** 電動の武器には、使った人が直接起こした雷としてダメージを与えるものがある */
    private static boolean isElectricAttack(DamageSource source, ItemStack weapon) {
        if (!source.is(DamageTypes.LIGHTNING_BOLT)) return false;
        var storage = getStorage(weapon);
        return storage != null && storage.base() != null;
    }

    /** 当たらなかった攻撃や、無敵時間に防がれた攻撃では払わせない */
    private static void useWeapon(LivingEntity target, DamageSource source) {
        if (isFromUse(target, source)) {
            USED_WEAPONS.put(using.stack, using.user);
            return;
        }
        ItemStack weapon = getMeleeWeapon(source);
        if (weapon == null || getPoweredMultiplier(weapon) <= 1) return;
        if (source.getEntity() instanceof Player player) {
            USED_WEAPONS.put(weapon, player);
        } else {
            // モブの武器は耐久値が減らないので、ここで払わせる
            useEnergy(weapon, 1, null);
        }
    }

    private static boolean isMelee(DamageSource source) {
        return source.is(DamageTypeTags.IS_PLAYER_ATTACK)
                || source.is(DamageTypes.MOB_ATTACK)
                || source.is(DamageTypes.MOB_ATTACK_NO_AGGRO);
    }

    private static boolean isArmor(ItemStack stack) {
        var equipable = Equipable.get(stack);
        return equipable != null && equipable.getEquipmentSlot().isArmor();
    }

    public static void startShooting(ItemStack weapon) {
        shooting = weapon;
    }

    public static void stopShooting() {
        shooting = null;
    }

    public static void markProjectile(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || event.loadedFromDisk()) return;
        if (!(event.getEntity() instanceof Projectile projectile)) return;
        int multiplier = getShotMultiplier(projectile);
        if (multiplier > 1) projectile.getPersistentData().putInt(PROJECTILE_KEY, multiplier);
    }

    private static int getShotMultiplier(Projectile projectile) {
        if (projectile.getOwner() instanceof LivingEntity shooter) {
            // トライデントは、電力を払ってから投げられる
            if (projectile instanceof ThrownTrident && lastShot != null && lastShot.shooter == shooter) {
                return lastShot.multiplier;
            }
            ItemStack weapon = shooting != null ? shooting : findShotWeapon(projectile, shooter);
            int multiplier = getPoweredMultiplier(weapon);
            if (multiplier > 1 && shooter instanceof Player player) USED_WEAPONS.put(weapon, player);
            return multiplier;
        }
        return 1;
    }

    /** モブの弓は電力を払えないので含めない */
    private static ItemStack findShotWeapon(Projectile projectile, LivingEntity shooter) {
        ItemStack weapon = projectile.getWeaponItem(); // 複製なので、電力は手元の武器に払わせる
        if (weapon == null || !(shooter instanceof Player)) return ItemStack.EMPTY;
        if (ItemStack.isSameItem(weapon, shooter.getMainHandItem())) return shooter.getMainHandItem();
        if (ItemStack.isSameItem(weapon, shooter.getOffhandItem())) return shooter.getOffhandItem();
        return ItemStack.EMPTY;
    }

    /** 防具の耐久値が減る前に呼ばれる */
    public static void startHurtingArmor() {
        USED_ARMOR.clear();
    }

    public static void reduceDamage(LivingDamageEvent.Pre event) {
        if (event.getNewDamage() > 0) useWeapon(event.getEntity(), event.getSource());
        if (event.getNewDamage() > 0 && !event.getSource().is(DamageTypeTags.BYPASSES_ARMOR)) {
            event.setNewDamage((float) (event.getNewDamage() / getArmorDivisor(event.getEntity())));
        }
        USED_ARMOR.clear();
    }

    private static double getArmorDivisor(LivingEntity entity) {
        long bonus = 0;
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            ItemStack stack = entity.getItemBySlot(slot);
            if (getLevel(stack) <= 0) continue;
            Integer multiplier = USED_ARMOR.get(stack);
            // 火に強い防具や電動の防具のように、耐久値を減らす処理を通らなかったものにも払わせる
            if (multiplier == null) multiplier = useEnergy(stack, 1, entity);
            bonus += multiplier - 1;
        }
        return 1 + bonus / Electrification.ARMOR_DIVISOR.getAsDouble();
    }

    /** 耐久値を減らす処理を通らなかった武器には、ここで払わせる */
    public static void endTick() {
        USED_WEAPONS.forEach((weapon, player) -> {
            if (!WORN.contains(weapon)) useEnergy(weapon, 1, player);
        });
        USED_WEAPONS.clear();
        WORN.clear();
        USED_ARMOR.clear();
        lastWorn = null;
        lastShot = null;
    }

    private static int clamp(long value) {
        return (int) Math.min(value, Integer.MAX_VALUE);
    }
}
