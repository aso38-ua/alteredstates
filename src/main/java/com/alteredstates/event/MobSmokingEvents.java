package com.alteredstates.event;

import com.alteredstates.AlteredStates;
import com.alteredstates.item.CigaretteItem;
import com.alteredstates.item.RolledJointItem;
import com.alteredstates.item.SmokableItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

import java.util.List;

@EventBusSubscriber(modid = AlteredStates.MOD_ID)
public class MobSmokingEvents {
    private static final float SPAWN_CHANCE = 0.005f;          // zombis y esqueletos
    private static final float VILLAGER_CHANCE = 0.01f;       // aldeanos
    private static final String ROLLED_TAG = "alteredstates_smoke_rolled";

    private static boolean isSmoker(Object e) {
        return e instanceof Zombie || e instanceof AbstractSkeleton || e instanceof Villager;
    }

    /** Se tira el dado una única vez por mob (tag persistente), sea cual sea la forma en que apareció. */
    private static void rollSpawn(Mob mob) {
        if (!mob.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) return;
        float chance = mob instanceof Villager ? VILLAGER_CHANCE : SPAWN_CHANCE;
        if (mob.getRandom().nextFloat() >= chance) return;

        List<Item> options = BuiltInRegistries.ITEM.stream()
                .filter(i -> i instanceof CigaretteItem || i instanceof RolledJointItem)
                .toList();
        if (options.isEmpty()) return;

        Item pick = options.get(mob.getRandom().nextInt(options.size()));
        mob.setItemSlot(EquipmentSlot.HEAD, new ItemStack(pick));
    }

    @SubscribeEvent
    public static void onTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof Mob mob) || !isSmoker(mob)) return;
        if (!(mob.level() instanceof ServerLevel level) || !mob.isAlive()) return;

        if (!mob.getPersistentData().getBoolean(ROLLED_TAG)) {
            mob.getPersistentData().putBoolean(ROLLED_TAG, true);
            rollSpawn(mob);
        }

        ItemStack head = mob.getItemBySlot(EquipmentSlot.HEAD);
        if (head.isEmpty()) {
            if ((mob.tickCount + mob.getId()) % 10 == 0) tryPickUp(level, mob);
            return;
        }
        if (!(head.getItem() instanceof SmokableItem)) return;

        SmokableItem.lightForMob(head, level);
        head.getItem().inventoryTick(head, level, mob, 0, false); // consumo, brasa, efectos
        if (head.isEmpty()) return;

        if ((mob.tickCount + mob.getId()) % 10 == 0 && SmokableItem.isLit(head, level)) {
            Vec3 look = mob.getViewVector(1.0f);
            double scale = mob.isBaby() ? 0.3 : 0.45;
            level.sendParticles(ParticleTypes.SMOKE,
                    mob.getX() + look.x * scale,
                    mob.getEyeY() - 0.15 + look.y * scale,
                    mob.getZ() + look.z * scale,
                    1, 0.01, 0.02, 0.01, 0.005);
        }

        if (!(mob instanceof Villager)) burnInSun(level, mob);
    }

    private static void tryPickUp(ServerLevel level, Mob mob) {
        //if (!EventHooks.canEntityGrief(level, mob)) return;

        List<ItemEntity> found = level.getEntitiesOfClass(ItemEntity.class,
                mob.getBoundingBox().inflate(1.0, 0.25, 1.0),
                e -> e.isAlive() && !e.hasPickUpDelay() && e.getItem().getItem() instanceof SmokableItem);
        if (found.isEmpty()) return;

        ItemEntity drop = found.get(0);
        ItemStack rest = drop.getItem().copy();
        ItemStack taken = rest.split(1);

        mob.take(drop, 1);
        mob.setItemSlot(EquipmentSlot.HEAD, taken);
        mob.setGuaranteedDrop(EquipmentSlot.HEAD); // si lo matas, lo recuperas
        mob.setPersistenceRequired();              // no despawnea con tu ítem

        if (rest.isEmpty()) drop.discard();
        else drop.setItem(rest);
    }

    /** Réplica del quemado solar vanilla, que se anula al llevar algo en la cabeza. */
    private static void burnInSun(ServerLevel level, Mob mob) {
        if (mob instanceof Husk || mob.fireImmune() || !level.isDay()) return;
        if (mob.isInWaterRainOrBubble() || mob.isInPowderSnow || mob.wasInPowderSnow) return;

        float light = mob.getLightLevelDependentMagicValue();
        if (light > 0.5f
                && mob.getRandom().nextFloat() * 30.0f < (light - 0.4f) * 2.0f
                && level.canSeeSky(BlockPos.containing(mob.getX(), mob.getEyeY(), mob.getZ()))) {
            mob.igniteForSeconds(8);
        }
    }

    @SubscribeEvent
    public static void onDrops(LivingDropsEvent event) {
        event.getDrops().forEach(drop ->
                SmokableItem.stopHeadBurn(drop.getItem(), event.getEntity().level()));
    }
}