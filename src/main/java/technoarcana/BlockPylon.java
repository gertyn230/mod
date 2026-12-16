package technoarcana;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.World;

public class BlockPylon extends Block {
    public BlockPylon() {
        super(Material.iron);
        setBlockName(TechnoArcana.ID + ".pylon");
        setBlockTextureName(TechnoArcana.ID + ":pylon");
        setCreativeTab(TechnoArcana.TAB);
        setHardness(3.0F);
        setLightLevel(0.5F);
        setBlockBounds(0.25F, 0F, 0.25F, 0.75F, 1F, 0.75F);
    }

    @Override
    public boolean isOpaqueCube() { return false; }

    @Override
    public boolean renderAsNormalBlock() { return false; }

    @Override
    public boolean hasTileEntity(int meta) { return true; }

    @Override
    public TileEntity createTileEntity(World world, int meta) { return new TilePylon(); }

    @Override
    public boolean onBlockActivated(World w, int x, int y, int z, EntityPlayer p, int side, float a, float b, float c) {
        if (w.isRemote) return true;
        TilePylon t = (TilePylon) w.getTileEntity(x, y, z);
        ItemStack held = p.getCurrentEquippedItem();
        if (held != null && held.getItem() == Items.redstone && t.charge < TechnoArcana.pylonCapacity) {
            t.add(200);
            if (!p.capabilities.isCreativeMode && --held.stackSize <= 0) {
                p.inventory.setInventorySlotContents(p.inventory.currentItem, null);
            }
            p.inventoryContainer.detectAndSendChanges();
        } else if (held != null && held.getItem() == TechnoArcana.staff) {
            int moved = Math.min(t.charge, TechnoArcana.staffCapacity - ItemStaff.getCharge(held));
            ItemStaff.setCharge(held, ItemStaff.getCharge(held) + moved);
            t.add(-moved);
        }
        p.addChatMessage(new ChatComponentTranslation("msg.technoarcana.pylon", t.charge, TechnoArcana.pylonCapacity));
        return true;
    }
}
