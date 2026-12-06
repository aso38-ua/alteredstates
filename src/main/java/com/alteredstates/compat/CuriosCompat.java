package com.alteredstates.compat;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import top.theillusivec4.curios.api.CuriosApi;
import com.alteredstates.item.SmokableItem;
import net.minecraft.server.level.ServerPlayer;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.SlotResult;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.TriState;
import top.theillusivec4.curios.api.event.CurioCanEquipEvent;

public class CuriosCompat {
    /** Devuelve el item fumable que lleve la entidad en la cabeza (vanilla o Curios). */
    public static ItemStack getHeadSmokable(LivingEntity entity) {
        ItemStack vanilla = entity.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD);
        if (vanilla.getItem() instanceof SmokableItem) return vanilla;
        if (!ModList.get().isLoaded("curios")) return ItemStack.EMPTY;
        return CuriosApi.getCuriosInventory(entity)
                .flatMap(inv -> inv.findFirstCurio(s -> s.getItem() instanceof SmokableItem))
                .map(r -> r.stack())
                .orElse(ItemStack.EMPTY);
    }

    private static SlotResult findSmokable(LivingEntity entity) {
        return CuriosApi.getCuriosInventory(entity)
                .flatMap(inv -> inv.findFirstCurio(s -> s.getItem() instanceof SmokableItem))
                .orElse(null);
    }

    /** true si este stack es el SmokableItem que lleva el jugador en un slot de Curios. */
    public static boolean isWornInCurios(LivingEntity entity, ItemStack stack) {
        SlotResult r = findSmokable(entity);
        return r != null && r.stack() == stack;
    }

    /** Tickea el SmokableItem de Curios con la misma lógica que el de la cabeza vanilla. */
    public static void tickWorn(ServerPlayer player) {
        SlotResult r = findSmokable(player);
        if (r == null) return;
        ItemStack stack = r.stack();

        // Red de seguridad: si ya lleva uno en la cabeza vanilla, el de Curios vuelve al inventario
        if (player.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof SmokableItem) {
            ItemStack returned = stack.copy();
            clearSlot(player, r.slotContext());
            if (!player.getInventory().add(returned)) {
                player.drop(returned, false);
            }
            return;
        }

        stack.getItem().inventoryTick(stack, player.level(), player, -1, false);

        // onBurnedOut hace shrink(1): si se consumió, vaciar el slot de Curios
        if (stack.isEmpty()) {
            clearSlot(player, r.slotContext());
        }
    }

    private static void clearSlot(LivingEntity entity, SlotContext ctx) {
        CuriosApi.getCuriosInventory(entity).ifPresent(inv ->
                inv.getStacksHandler(ctx.identifier()).ifPresent(h ->
                        h.getStacks().setStackInSlot(ctx.index(), ItemStack.EMPTY)));
    }

    /** true si hay algún smokable en cualquier slot de Curios. */
    public static boolean hasSmokableInCurios(LivingEntity entity) {
        return findSmokable(entity) != null;
    }

    /** true si hay un smokable en otro slot de Curios distinto de 'self'. */
    private static boolean hasOtherSmokableInCurios(LivingEntity entity, SlotContext self) {
        return CuriosApi.getCuriosInventory(entity).map(inv -> {
            for (var entry : inv.getCurios().entrySet()) {
                var stacks = entry.getValue().getStacks();
                for (int i = 0; i < stacks.getSlots(); i++) {
                    if (entry.getKey().equals(self.identifier()) && i == self.index()) continue;
                    if (stacks.getStackInSlot(i).getItem() instanceof SmokableItem) return true;
                }
            }
            return false;
        }).orElse(false);
    }

    public static void init() {
        NeoForge.EVENT_BUS.addListener(CuriosCompat::onCanEquip);
    }

    private static void onCanEquip(CurioCanEquipEvent event) {
        if (!(event.getStack().getItem() instanceof SmokableItem)) return;
        LivingEntity entity = event.getSlotContext().entity();
        boolean headTaken = entity.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof SmokableItem;
        if (headTaken || hasOtherSmokableInCurios(entity, event.getSlotContext())) {
            event.setEquipResult(TriState.FALSE);
        }
    }
}