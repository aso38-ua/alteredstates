package com.alteredstates.registry;

import com.alteredstates.AlteredStates;
import com.alteredstates.item.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.world.food.FoodProperties;

public class ModItems {

    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(AlteredStates.MOD_ID);

    // ════════════════════════════════════════════════════════════
    //  Cultivo
    // ════════════════════════════════════════════════════════════

    //  CANNABIS
    public static final DeferredItem<Item> INDICA_SEEDS = ITEMS.register("indica_seeds",
            () -> new ItemNameBlockItem(ModBlocks.INDICA_CROP.get(), new Item.Properties()));

    public static final DeferredItem<Item> SATIVA_SEEDS = ITEMS.register("sativa_seeds",
            () -> new ItemNameBlockItem(ModBlocks.SATIVA_CROP.get(), new Item.Properties()));

    //  TOBACCO
    public static final DeferredItem<Item> TOBACCO_SEEDS = ITEMS.register("tobacco_seeds",
            () -> new ItemNameBlockItem(ModBlocks.TOBACCO_CROP.get(), new Item.Properties()));

    // ════════════════════════════════════════════════════════════
    //  PRODUCTOS
    // ════════════════════════════════════════════════════════════

    //  CANNABIS
    public static final DeferredItem<Item> INDICA_BUDS_FRESH = ITEMS.register("indica_buds_fresh",
            () -> new FreshBudItem(new Item.Properties(), true));

    public static final DeferredItem<Item> SATIVA_BUDS_FRESH = ITEMS.register("sativa_buds_fresh",
            () -> new FreshBudItem(new Item.Properties(), false));

    public static final DeferredItem<Item> CANNABIS_TRIMMING = ITEMS.register("cannabis_trimming",
            () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> INDICA_BUDS_DRY = ITEMS.register("indica_buds_dry",
            () -> new DryBudItem(new Item.Properties(), true));

    public static final DeferredItem<Item> SATIVA_BUDS_DRY = ITEMS.register("sativa_buds_dry",
            () -> new DryBudItem(new Item.Properties(), false));

    // La hierba picada usa la nueva clase (puede liarse y fumarse en bong)
    public static final DeferredItem<Item> INDICA_GROUND = ITEMS.register("indica_ground",
            () -> new GroundWeedItem(new Item.Properties(), true));

    public static final DeferredItem<Item> SATIVA_GROUND = ITEMS.register("sativa_ground",
            () -> new GroundWeedItem(new Item.Properties(), false));

    //  TOBACCO
    public static final DeferredItem<Item> CAPOTE_FRESH = ITEMS.register("capote_fresh",
            () -> new TobaccoFreshLeafItem(new Item.Properties(), TobaccoLeafType.CAPOTE));

    public static final DeferredItem<Item> CAPA_FRESH = ITEMS.register("capa_fresh",
            () -> new TobaccoFreshLeafItem(new Item.Properties(), TobaccoLeafType.CAPA));

    public static final DeferredItem<Item> TRIPA_FRESH = ITEMS.register("tripa_fresh",
            () -> new TobaccoFreshLeafItem(new Item.Properties(), TobaccoLeafType.TRIPA));

    public static final DeferredItem<Item> CAPOTE_DRY = ITEMS.register("capote_dry",
            () -> new TobaccoDryLeafItem(new Item.Properties(), TobaccoLeafType.CAPOTE));

    public static final DeferredItem<Item> CAPA_DRY = ITEMS.register("capa_dry",
            () -> new TobaccoDryLeafItem(new Item.Properties(), TobaccoLeafType.CAPA));

    public static final DeferredItem<Item> TRIPA_DRY = ITEMS.register("tripa_dry",
            () -> new TobaccoDryLeafItem(new Item.Properties(), TobaccoLeafType.TRIPA));

    public static final DeferredItem<Item> ROLLING_TOBACCO = ITEMS.register("rolling_tobacco",
            () -> new RollingTobaccoItem(new Item.Properties()));
    // ════════════════════════════════════════════════════════════
    //  CANNABIS — Productos finales
    // ════════════════════════════════════════════════════════════
    //   ROLLING_PAPER, BLUNT_WRAP
    //   JOINT, BLUNT, SPLIFF, BLUNT_MOONROCK
    //   WOODEN_PIPE, GRINDER, CURING_JAR
    //   CANNABUTTER, BROWNIE, CANNABIS_COOKIE, CANNABIS_TEA
    // Durabilidad de 128 usos y stacks de 1 sola unidad (máximo para herramientas)
    public static final DeferredItem<GrinderItem> GRINDER = ITEMS.register("grinder",
            () -> new GrinderItem(new Item.Properties().durability(128).stacksTo(1)));

    public static final DeferredItem<Item> DRYING_RACK = ITEMS.register("drying_rack",
            () -> new BlockItem(ModBlocks.DRYING_RACK.get(), new Item.Properties()));

    public static final DeferredItem<Item> CURING_JAR = ITEMS.register("curing_jar",
            () -> new BlockItem(ModBlocks.CURING_JAR.get(), new Item.Properties()));

    // El bloque-item de la bandeja (Que lanza las instrucciones de Shift)
    public static final DeferredItem<Item> ROLLING_TRAY = ITEMS.register("rolling_tray",
            () -> new RollingTrayItem(ModBlocks.ROLLING_TRAY.get(), new Item.Properties()));

    /*public static final DeferredItem<Item> INDICA_JOINT = ITEMS.register("indica_joint",
            () -> new JointItem(new Item.Properties(), true)); // true = es Indica

    public static final DeferredItem<Item> SATIVA_JOINT = ITEMS.register("sativa_joint",
            () -> new JointItem(new Item.Properties(), false)); // false = es Sativa*/

    public static final net.neoforged.neoforge.registries.DeferredItem<net.minecraft.world.item.Item> BONG = ITEMS.register("bong",
            () -> new net.minecraft.world.item.BlockItem(com.alteredstates.registry.ModBlocks.BONG.get(), new net.minecraft.world.item.Item.Properties()));

    // 🧈 Mantequilla de Cannabis (Ingrediente base para cocinar)
    public static final DeferredItem<CannabutterItem> CANNABUTTER = ITEMS.register("cannabutter",
            () -> new CannabutterItem(new Item.Properties().food(
                    new FoodProperties.Builder().nutrition(1).saturationModifier(0.2f).build()
            )));

    // 🍫 Brownie (La recompensa deliciosa)
    public static final DeferredItem<Item> BROWNIE =
            ITEMS.register("brownie", () -> new EdibleWeedItem(new Item.Properties().food(
                    new FoodProperties.Builder().nutrition(4).saturationModifier(0.3f).build()
            )));

    //============ TABACO ====================
    public static final DeferredItem<Item> CIGARETTE = ITEMS.register("cigarette",
            () -> new CigaretteItem(new Item.Properties(), SmokeVisuals.of("cigarette")));

    public static final DeferredItem<Item> TORITO_CIGAR = ITEMS.register("torito_cigar",
            () -> new CigarItem(new Item.Properties(), CigarType.TORITO, SmokeVisuals.of("torito_cigar").withMaxFuel(90000)));

    public static final DeferredItem<Item> LANCERO_CIGAR = ITEMS.register("lancero_cigar",
            () -> new CigarItem(new Item.Properties(), CigarType.LANCERO, SmokeVisuals.of("lancero_cigar").withMaxFuel(90000)));

    public static final DeferredItem<Item> ESPLENDIDO_CIGAR = ITEMS.register("esplendido_cigar",
            () -> new CigarItem(new Item.Properties(), CigarType.ESPLENDIDO, SmokeVisuals.of("esplendido_cigar").withMaxFuel(90000)));

    public static final DeferredItem<Item> DON_JAVIER_CIGAR = ITEMS.register("don_javier_cigar",
            () -> new CigarItem(new Item.Properties(), CigarType.DON_JAVIER, SmokeVisuals.of("don_javier_cigar").withMaxFuel(90000)));

    public static final DeferredItem<Item> WOOD_PIPE = ITEMS.register("wood_pipe",
            () -> new PipeItem(new Item.Properties().durability(32), PipeType.WOOD_PIPE, SmokeVisuals.of("wood_pipe").withFpAnimation("pipe").withThirdPerson(SmokeAnimation.PIPE).withMaxFuel(30000)));

    public static final DeferredItem<Item> GOLD_PIPE = ITEMS.register("gold_pipe",
            () -> new PipeItem(new Item.Properties().durability(64), PipeType.GOLD_PIPE, SmokeVisuals.of("gold_pipe").withFpAnimation("pipe").withThirdPerson(SmokeAnimation.PIPE).withMaxFuel(30000)));

    public static final DeferredItem<Item> WISDOM_PIPE = ITEMS.register("wisdom_pipe",
            () -> new PipeItem(new Item.Properties().stacksTo(1), PipeType.WISDOM_PIPE, SmokeVisuals.of("wisdom_pipe").withFpAnimation("pipe").withThirdPerson(SmokeAnimation.PIPE).withMaxFuel(30000)));


    // ════════════════════════════════════════════════════════════
    //  SETAS — Cultivo
    // ════════════════════════════════════════════════════════════
    //   MYSTICA_FRESH, MYSTICA_DRY
    //   ONIRICA_FRESH, ONIRICA_DRY
    //   CHAOS_FRESH,   CHAOS_DRY
    //   SPORE_PRINT_MYSTICA, SPORE_PRINT_ONIRICA, SPORE_PRINT_CHAOS
    //   EMPTY_CAPSULE

    // ════════════════════════════════════════════════════════════
    //  SETAS — Procesados y productos
    // ════════════════════════════════════════════════════════════
    //   MUSHROOM_POWDER, MUSHROOM_TEA, MUSHROOM_CAPSULE
    //   MUSHROOM_MICRODOSE, MUSHROOM_CHOCOLATE
    //   COMPOSTED_SUBSTRATE_ITEM, ENRICHED_SUBSTRATE_ITEM

    // --- SUSTRATOS DE HONGOS ---
    public static final DeferredItem<Item> COMPOSTED_SUBSTRATE_ITEM = ITEMS.register("composted_substrate",
            () -> new BlockItem(ModBlocks.COMPOSTED_SUBSTRATE.get(), new Item.Properties()));

    public static final DeferredItem<Item> ENRICHED_SUBSTRATE_ITEM = ITEMS.register("enriched_substrate",
            () -> new BlockItem(ModBlocks.ENRICHED_SUBSTRATE.get(), new Item.Properties()));

    // Esporas (La semilla que planta el bloque)
    public static final DeferredItem<Item> MYSTIC_MUSHROOM_SPORES = ITEMS.register("mystic_mushroom_spores",
            () -> new net.minecraft.world.item.ItemNameBlockItem(ModBlocks.MYSTIC_MUSHROOM_CROP.get(), new Item.Properties()));

    // Seta Fresca (El drop al cosechar. Más adelante implementará IDryable)
    public static final DeferredItem<Item> MYSTIC_MUSHROOM_FRESH = ITEMS.register("mystic_mushroom_fresh",
            () -> new MysticMushroomItem(new Item.Properties()));

    // Seta Seca (Curable y Molible)
    public static final DeferredItem<Item> MYSTIC_MUSHROOM_DRIED = ITEMS.register("mystic_mushroom_dried",
            () -> new MysticMushroomDriedItem(new Item.Properties()));

    // Seta Triturada (El resultado del Grinder, más adelante implementará IProduct para tés/comida)
    public static final DeferredItem<Item> MYSTIC_MUSHROOM_GROUND = ITEMS.register("ground_mystic_mushroom",
            () -> new GroundMysticMushroomItem(new Item.Properties()));

    public static final DeferredItem<Item> ONIRIC_MUSHROOM_SPORES = ITEMS.register("oniric_mushroom_spores",
            () -> new net.minecraft.world.item.ItemNameBlockItem(ModBlocks.ONIRIC_MUSHROOM_CROP.get(), new Item.Properties()));

    public static final DeferredItem<Item> ONIRIC_MUSHROOM_FRESH = ITEMS.register("oniric_mushroom_fresh",
            () -> new OniricMushroomItem(new Item.Properties()));

    // ===================== EXTRAS ====================
  
    public static final DeferredItem<Item> ONIRIC_MUSHROOM_DRIED = ITEMS.register("oniric_mushroom_dried",
            () -> new OniricMushroomDriedItem(new Item.Properties()));

    public static final DeferredItem<Item> ONIRIC_MUSHROOM_GROUND = ITEMS.register("ground_oniric_mushroom",
            () -> new GroundOniricMushroomItem(new Item.Properties()));

    public static final DeferredItem<Item> ROLLED_JOINT = ITEMS.register("rolled_joint",
            () -> new RolledJointItem(new Item.Properties()));

    public static final DeferredItem<Item> HORSE_SEMEN = ITEMS.register("horse_semen",
            () -> new HorseSemenItem(new Item.Properties()));

    //  COCA
    public static final DeferredItem<Item> COCA_SEEDS = ITEMS.register("coca_seeds",
            () -> new ItemNameBlockItem(ModBlocks.COCA_CROP.get(), new Item.Properties()));

    public static final DeferredItem<Item> COCA_LEAF = ITEMS.register("coca_leaf",
            () -> new CocaLeafItem(new Item.Properties()));
    public static final DeferredItem<Item> COCA_LEAF_DRY = ITEMS.register("coca_leaf_dry",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> COCA_PASTE = ITEMS.register("coca_paste",
            () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> INDUSTRIAL_CAULDRON = ITEMS.register("industrial_cauldron",
            () -> new BlockItem(ModBlocks.INDUSTRIAL_CAULDRON.get(), new Item.Properties()));

    public static final DeferredItem<Item> LAB_FURNACE = ITEMS.register("lab_furnace",
            () -> new BlockItem(ModBlocks.LAB_FURNACE.get(), new Item.Properties()));

    public static final DeferredItem<Item> COCAINE_ROCK = ITEMS.register("cocaine_rock",
            () -> new CocaineRockItem(new Item.Properties()));

    public static final DeferredItem<Item> COCAINE_POWDER = ITEMS.register("cocaine_powder",
            () -> new CocainePowderItem(new Item.Properties(), ConsumeVisuals.of("cocaine")));

    public static final DeferredItem<Item> CUTTING_MIRROR = ITEMS.register("cutting_mirror",
            () -> new BlockItem(ModBlocks.CUTTING_MIRROR.get(), new Item.Properties()));

    public static final DeferredItem<Item> GASOLINE_BUCKET = ModGasoline.GASOLINE_BUCKET;
}