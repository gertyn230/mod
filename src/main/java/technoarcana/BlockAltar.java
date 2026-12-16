package technoarcana;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class BlockAltar extends Block {
    public BlockAltar() {
        super(Material.rock);
        setBlockName(TechnoArcana.ID + ".altar");
        setBlockTextureName(TechnoArcana.ID + ":altar");
        setCreativeTab(TechnoArcana.TAB);
        setHardness(4.0F);
        setResistance(20.0F);
        setBlockBounds(0F, 0F, 0F, 1F, 0.75F, 1F);
    }

    @Override
    public boolean isOpaqueCube() { return false; }

    @Override
    public boolean renderAsNormalBlock() { return false; }

    @Override
    public boolean hasTileEntity(int meta) { return true; }

    @Override
    public TileEntity createTileEntity(World world, int meta) { return new TileAltar(); }

    @Override
    public boolean onBlockActivated(World w, int x, int y, int z, EntityPlayer p, int side, float a, float b, float c) {
        if (w.isRemote) return true;
        TileAltar t = (TileAltar) w.getTileEntity(x, y, z);
        if (t.isWorking()) return true;
        ItemStack held = p.getCurrentEquippedItem();
        if (t.getStack() == null) {
            if (held != null) {
                t.setStack(held.splitStack(1));
                if (held.stackSize <= 0) p.inventory.setInventorySlotContents(p.inventory.currentItem, null);
            }
        } else if (p.isSneaking() || TileAltar.result(t.getStack()) == null) {
            drop(w, x, y, z, t.getStack());
            t.setStack(null);
        } else {
            t.start(p);
        }
        p.inventoryContainer.detectAndSendChanges();
        return true;
    }

    @Override
    public void breakBlock(World w, int x, int y, int z, Block block, int meta) {
        TileAltar t = (TileAltar) w.getTileEntity(x, y, z);
        if (t != null && t.getStack() != null) drop(w, x, y, z, t.getStack());
        super.breakBlock(w, x, y, z, block, meta);
    }

    private static void drop(World w, int x, int y, int z, ItemStack stack) {
        w.spawnEntityInWorld(new EntityItem(w, x + 0.5, y + 1.0, z + 0.5, stack));
    }
}
