package technoarcana;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.WorldServer;

public class TileAltar extends TileEntity {
    private static final int DURATION = 100;
    private static final int[][] PYLONS = {{3, 0}, {-3, 0}, {0, 3}, {0, -3}};

    private ItemStack stack;
    private int progress;

    public static ItemStack result(ItemStack in) {
        if (in.getItem() == TechnoArcana.frame) return new ItemStack(TechnoArcana.staff);
        if (in.getItem() == Items.compass) return new ItemStack(TechnoArcana.magnet);
        if (in.getItem() == Items.diamond_boots) return new ItemStack(TechnoArcana.boots);
        return null;
    }

    private static int cost(ItemStack in) {
        if (in.getItem() == TechnoArcana.frame) return 8000;
        if (in.getItem() == Items.compass) return 4000;
        return 6000;
    }

    public ItemStack getStack() { return stack; }

    public boolean isWorking() { return progress > 0; }

    public void setStack(ItemStack s) {
        stack = s;
        markDirty();
        worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
    }

    private TilePylon pylon(int i) {
        TileEntity t = worldObj.getTileEntity(xCoord + PYLONS[i][0], yCoord, zCoord + PYLONS[i][1]);
        return t instanceof TilePylon ? (TilePylon) t : null;
    }

    /** Total charge of the four pylons, or -1 if one is missing. */
    private int available() {
        int sum = 0;
        for (int i = 0; i < 4; i++) {
            if (pylon(i) == null) return -1;
            sum += pylon(i).charge;
        }
        return sum;
    }

    public void start(EntityPlayer p) {
        int have = available();
        if (have < 0) {
            p.addChatMessage(new ChatComponentTranslation("msg.technoarcana.structure"));
        } else if (have < cost(stack)) {
            p.addChatMessage(new ChatComponentTranslation("msg.technoarcana.power", have, cost(stack)));
        } else {
            progress = 1;
            sound("portal.trigger", 0.5F);
        }
    }

    @Override
    public void updateEntity() {
        if (worldObj.isRemote || progress == 0) return;
        if (stack == null || result(stack) == null || available() < cost(stack)) {
            progress = 0;
            sound("random.fizz", 1F);
            return;
        }
        WorldServer ws = (WorldServer) worldObj;
        if (progress % 4 == 0) {
            double t = (progress % 20) / 20.0;
            for (int[] o : PYLONS) {
                ws.func_147487_a("witchMagic", xCoord + 0.5 + o[0] * (1 - t), yCoord + 1.2 + Math.sin(t * Math.PI),
                    zCoord + 0.5 + o[1] * (1 - t), 4, 0.05, 0.05, 0.05, 0);
            }
            ws.func_147487_a("portal", xCoord + 0.5, yCoord + 1.5, zCoord + 0.5, 12, 0.2, 0.2, 0.2, 0.5);
        }
        if (++progress > DURATION) finish(ws);
    }

    private void finish(WorldServer ws) {
        int left = cost(stack);
        for (int i = 0; i < 4 && left > 0; i++) {
            int taken = Math.min(left, pylon(i).charge);
            pylon(i).add(-taken);
            left -= taken;
        }
        progress = 0;
        setStack(result(stack));
        sound("ambient.weather.thunder", 1.4F);
        ws.func_147487_a("largeexplode", xCoord + 0.5, yCoord + 1.3, zCoord + 0.5, 3, 0.2, 0.2, 0.2, 0);
    }

    private void sound(String name, float pitch) {
        worldObj.playSoundEffect(xCoord + 0.5, yCoord + 0.5, zCoord + 0.5, name, 1F, pitch);
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        stack = tag.hasKey("item") ? ItemStack.loadItemStackFromNBT(tag.getCompoundTag("item")) : null;
        progress = tag.getInteger("progress");
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        if (stack != null) tag.setTag("item", stack.writeToNBT(new NBTTagCompound()));
        tag.setInteger("progress", progress);
    }

    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound tag = new NBTTagCompound();
        writeToNBT(tag);
        return new S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 1, tag);
    }

    @Override
    public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity packet) {
        readFromNBT(packet.func_148857_g());
    }
}
