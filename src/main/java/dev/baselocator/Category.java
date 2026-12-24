package dev.baselocator;

import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;

enum Category {
    VILLAGER(0x33FF55), STORAGE(0xFFC21A), SHULKER(0xFF4FD8), ENDER(0x00E5D0),
    SMELTING(0xFF6A00), MAGIC(0x9B5CFF), WORKSTATION(0xFFFFFF), REDSTONE(0xFF3030),
    UTILITY(0x3D9BFF);

    int color;
    boolean enabled = true;

    Category(int rgb) { color = rgb; }

    static Category of(BlockState state) {
        Block b = state.getBlock();
        if (b instanceof ChestBlock || b instanceof BarrelBlock) return STORAGE;
        if (b instanceof ShulkerBoxBlock) return SHULKER;
        if (b instanceof EnderChestBlock) return ENDER;
        if (b instanceof AbstractFurnaceBlock) return SMELTING;
        if (b instanceof EnchantingTableBlock || b instanceof BrewingStandBlock) return MAGIC;
        if (b instanceof AnvilBlock || b instanceof CraftingTableBlock || b instanceof GrindstoneBlock
                || b instanceof StonecutterBlock || b instanceof LoomBlock
                || b instanceof CartographyTableBlock) return WORKSTATION;
        if (b instanceof HopperBlock || b instanceof DispenserBlock || b instanceof CrafterBlock) return REDSTONE;
        if (b instanceof BeaconBlock || b instanceof BedBlock || b instanceof RespawnAnchorBlock
                || b instanceof LecternBlock || b instanceof BellBlock || b instanceof JukeboxBlock
                || b instanceof SpawnerBlock || b instanceof BeehiveBlock || b instanceof ComposterBlock
                || b instanceof AbstractCauldronBlock || b instanceof ChiseledBookShelfBlock
                || b instanceof DecoratedPotBlock || b instanceof ShelfBlock
                || b == Blocks.LODESTONE) return UTILITY;
        return null;
    }
}
