package com.marrybye.hydrogenium.common.hopper;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.BlockChest;
import net.minecraft.block.BlockHopper;
import net.minecraft.command.IEntitySelector;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntityHopper;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Facing;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/** Hopper transfer helpers that keep the vanilla 8-tick cooldown and slot order. */
public final class HopperHelper {

    private HopperHelper() {}

    public static boolean push(TileEntityHopper hopper) {
        World world = hopper.getWorldObj();
        int direction = BlockHopper.getDirectionFromMetadata(hopper.getBlockMetadata());
        int side = Facing.oppositeSide[direction];
        IInventory inventory = findInventory(
            world,
            hopper.getXPos() + Facing.offsetsXForSide[direction],
            hopper.getYPos() + Facing.offsetsYForSide[direction],
            hopper.getZPos() + Facing.offsetsZForSide[direction]);
        if (inventory == null) {
            return false;
        }
        if (isInventoryFull(inventory, side)) {
            return false;
        }
        int size = hopper.getSizeInventory();
        for (int slot = 0; slot < size; ++slot) {
            ItemStack stack = hopper.getStackInSlot(slot);
            if (stack != null) {
                ItemStack copy = stack.copy();
                ItemStack remainder = TileEntityHopper.func_145889_a(inventory, hopper.decrStackSize(slot, 1), side);
                if (remainder == null || remainder.stackSize == 0) {
                    inventory.markDirty();
                    return true;
                }
                hopper.setInventorySlotContents(slot, copy);
            }
        }
        return false;
    }

    public static boolean pull(TileEntityHopper hopper) {
        World world = hopper.getWorldObj();
        double x = hopper.getXPos();
        double y = hopper.getYPos() + 1.0D;
        double z = hopper.getZPos();
        IInventory inventory = findInventory(world, x, y, z);
        if (inventory != null) {
            int side = 0;
            if (isInventoryEmpty(inventory, side)) {
                return false;
            }
            if (inventory instanceof ISidedInventory) {
                int[] slots = ((ISidedInventory) inventory).getAccessibleSlotsFromSide(side);
                for (int i = 0; i < slots.length; ++i) {
                    if (extractSlot(hopper, inventory, slots[i], side)) {
                        return true;
                    }
                }
            } else {
                int size = inventory.getSizeInventory();
                for (int slot = 0; slot < size; ++slot) {
                    if (extractSlot(hopper, inventory, slot, side)) {
                        return true;
                    }
                }
            }
            return false;
        }
        if (isSolidBlockWithoutInventory(world, x, y, z)) {
            return false;
        }
        EntityItem item = TileEntityHopper.func_145897_a(world, x, y, z);
        return item != null && TileEntityHopper.func_145898_a(hopper, item);
    }

    private static boolean extractSlot(TileEntityHopper hopper, IInventory inventory, int slot, int side) {
        ItemStack stack = inventory.getStackInSlot(slot);
        if (stack == null) {
            return false;
        }
        if (inventory instanceof ISidedInventory && !((ISidedInventory) inventory).canExtractItem(slot, stack, side)) {
            return false;
        }
        ItemStack original = stack.copy();
        ItemStack remainder = TileEntityHopper.func_145889_a(hopper, inventory.decrStackSize(slot, 1), -1);
        if (remainder == null || remainder.stackSize == 0) {
            inventory.markDirty();
            return true;
        }
        inventory.setInventorySlotContents(slot, original);
        return false;
    }

    public static boolean hasItems(TileEntityHopper hopper) {
        int size = hopper.getSizeInventory();
        for (int slot = 0; slot < size; ++slot) {
            if (hopper.getStackInSlot(slot) != null) {
                return true;
            }
        }
        return false;
    }

    public static boolean isFull(TileEntityHopper hopper) {
        int size = hopper.getSizeInventory();
        for (int slot = 0; slot < size; ++slot) {
            ItemStack stack = hopper.getStackInSlot(slot);
            if (stack == null || stack.stackSize != stack.getMaxStackSize()) {
                return false;
            }
        }
        return true;
    }

    public static IInventory findInventory(World world, double x, double y, double z) {
        IInventory inventory = null;
        int blockX = MathHelper.floor_double(x);
        int blockY = MathHelper.floor_double(y);
        int blockZ = MathHelper.floor_double(z);
        TileEntity tileEntity = world.getTileEntity(blockX, blockY, blockZ);
        if (tileEntity instanceof IInventory) {
            inventory = (IInventory) tileEntity;
            if (inventory instanceof TileEntityChest) {
                Block block = world.getBlock(blockX, blockY, blockZ);
                if (block instanceof BlockChest) {
                    inventory = ((BlockChest) block).func_149951_m(world, blockX, blockY, blockZ);
                }
            }
        }
        if (inventory == null) {
            if (isSolidBlockWithoutInventory(world, x, y, z)) {
                return null;
            }
            List<?> list = world.getEntitiesWithinAABBExcludingEntity(
                null,
                AxisAlignedBB.getBoundingBox(x, y, z, x + 1.0D, y + 1.0D, z + 1.0D),
                IEntitySelector.selectInventories);
            if (list != null && !list.isEmpty()) {
                inventory = (IInventory) list.get(world.rand.nextInt(list.size()));
            }
        }
        return inventory;
    }

    /** True when the block at the position is a full opaque cube that cannot contain an item or minecart inventory. */
    public static boolean isSolidBlockWithoutInventory(World world, double x, double y, double z) {
        int blockX = MathHelper.floor_double(x);
        int blockY = MathHelper.floor_double(y);
        int blockZ = MathHelper.floor_double(z);
        Block block = world.getBlock(blockX, blockY, blockZ);
        if (!block.isOpaqueCube() || !block.renderAsNormalBlock()) {
            return false;
        }
        if (block.hasTileEntity(world.getBlockMetadata(blockX, blockY, blockZ))) {
            TileEntity tileEntity = world.getTileEntity(blockX, blockY, blockZ);
            if (tileEntity instanceof IInventory) {
                return false;
            }
        }
        return true;
    }

    private static boolean isInventoryEmpty(IInventory inventory, int side) {
        if (inventory instanceof ISidedInventory && side > -1) {
            ISidedInventory sided = (ISidedInventory) inventory;
            int[] slots = sided.getAccessibleSlotsFromSide(side);
            for (int i = 0; i < slots.length; ++i) {
                if (sided.getStackInSlot(slots[i]) != null) {
                    return false;
                }
            }
        } else {
            int size = inventory.getSizeInventory();
            for (int slot = 0; slot < size; ++slot) {
                if (inventory.getStackInSlot(slot) != null) {
                    return false;
                }
            }
        }
        return true;
    }

    private static boolean isInventoryFull(IInventory inventory, int side) {
        if (inventory instanceof ISidedInventory && side > -1) {
            ISidedInventory sided = (ISidedInventory) inventory;
            int[] slots = sided.getAccessibleSlotsFromSide(side);
            for (int i = 0; i < slots.length; ++i) {
                ItemStack stack = sided.getStackInSlot(slots[i]);
                if (stack == null || stack.stackSize != stack.getMaxStackSize()) {
                    return false;
                }
            }
        } else {
            int size = inventory.getSizeInventory();
            for (int slot = 0; slot < size; ++slot) {
                ItemStack stack = inventory.getStackInSlot(slot);
                if (stack == null || stack.stackSize != stack.getMaxStackSize()) {
                    return false;
                }
            }
        }
        return true;
    }
}
