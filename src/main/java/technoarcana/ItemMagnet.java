package technoarcana;

import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/** Right-click toggles it; metadata 1 means on. */
public class ItemMagnet extends Item {
    public ItemMagnet() {
        setUnlocalizedName(TechnoArcana.ID + ".magnet");
        setTextureName(TechnoArcana.ID + ":magnet");
        setCreativeTab(TechnoArcana.TAB);
        setMaxStackSize(1);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack s, World w, EntityPlayer p) {
        if (!w.isRemote) {
            s.setItemDamage(s.getItemDamage() == 0 ? 1 : 0);
            w.playSoundAtEntity(p, "random.orb", 0.5F, s.getItemDamage() == 1 ? 1.5F : 0.6F);
        }
        return s;
    }

    @Override
    public boolean hasEffect(ItemStack s, int pass) { return s.getItemDamage() == 1; }

    @Override
    public void onUpdate(ItemStack s, World w, Entity owner, int slot, boolean held) {
        if (w.isRemote || s.getItemDamage() == 0 || !(owner instanceof EntityPlayer)) return;
        if (((EntityPlayer) owner).isSneaking()) return;
        double r = TechnoArcana.magnetRadius;
        for (Object o : w.getEntitiesWithinAABB(EntityItem.class, owner.boundingBox.expand(r, r, r))) {
            EntityItem item = (EntityItem) o;
            if (item.delayBeforeCanPickup > 0) continue;
            double dx = owner.posX - item.posX, dy = owner.posY + 0.5 - item.posY, dz = owner.posZ - item.posZ;
            double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (len < 0.5) continue;
            item.motionX = dx / len * 0.45;
            item.motionY = dy / len * 0.45;
            item.motionZ = dz / len * 0.45;
            item.velocityChanged = true;
        }
    }
}
