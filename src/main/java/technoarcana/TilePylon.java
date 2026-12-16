package technoarcana;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;

public class TilePylon extends TileEntity {
    public int charge;

    public void add(int amount) {
        charge = Math.max(0, Math.min(TechnoArcana.pylonCapacity, charge + amount));
        markDirty();
    }

    /** Charges under open sky; twice as fast at night. */
    @Override
    public void updateEntity() {
        if (worldObj.isRemote || charge >= TechnoArcana.pylonCapacity) return;
        if (!worldObj.canBlockSeeTheSky(xCoord, yCoord + 1, zCoord)) return;
        if (!worldObj.isDaytime() || worldObj.getTotalWorldTime() % 2 == 0) add(1);
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        charge = tag.getInteger("charge");
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setInteger("charge", charge);
    }
}
