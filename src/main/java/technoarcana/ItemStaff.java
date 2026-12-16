package technoarcana;

import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.StatCollector;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class ItemStaff extends Item {
    private static final String[] MODES = {"blink", "storm", "vortex"};
    private static final int[] COSTS = {100, 400, 200};

    public ItemStaff() {
        setUnlocalizedName(TechnoArcana.ID + ".staff");
        setTextureName(TechnoArcana.ID + ":staff");
        setCreativeTab(TechnoArcana.TAB);
        setMaxStackSize(1);
        setFull3D();
    }

    private static NBTTagCompound tag(ItemStack s) {
        if (!s.hasTagCompound()) s.setTagCompound(new NBTTagCompound());
        return s.getTagCompound();
    }

    public static int getCharge(ItemStack s) { return tag(s).getInteger("charge"); }

    public static void setCharge(ItemStack s, int v) { tag(s).setInteger("charge", v); }

    private static int mode(ItemStack s) { return Math.abs(tag(s).getInteger("mode")) % MODES.length; }

    @Override
    public ItemStack onItemRightClick(ItemStack s, World w, EntityPlayer p) {
        if (w.isRemote) return s;
        int mode = mode(s);
        if (p.isSneaking()) {
            mode = (mode + 1) % MODES.length;
            tag(s).setInteger("mode", mode);
            p.addChatMessage(new ChatComponentTranslation("mode.technoarcana." + MODES[mode]));
            return s;
        }
        boolean free = p.capabilities.isCreativeMode;
        if (!free && getCharge(s) < COSTS[mode]) {
            p.addChatMessage(new ChatComponentTranslation("msg.technoarcana.empty"));
            return s;
        }
        boolean used;
        if (mode == 0) used = blink(w, p);
        else if (mode == 1) used = storm(w, p);
        else used = vortex(w, p);
        if (used && !free) setCharge(s, getCharge(s) - COSTS[mode]);
        return s;
    }

    private static MovingObjectPosition look(World w, EntityPlayer p, double range) {
        Vec3 start = Vec3.createVectorHelper(p.posX, p.posY + p.getEyeHeight(), p.posZ);
        Vec3 dir = p.getLookVec();
        Vec3 end = start.addVector(dir.xCoord * range, dir.yCoord * range, dir.zCoord * range);
        return w.rayTraceBlocks(start, end);
    }

    /** Teleports next to the block you look at, only if there is room. */
    private boolean blink(World w, EntityPlayer p) {
        MovingObjectPosition hit = look(w, p, 24);
        if (hit == null) return false;
        int[][] off = {{0, -1, 0}, {0, 1, 0}, {0, 0, -1}, {0, 0, 1}, {-1, 0, 0}, {1, 0, 0}};
        int x = hit.blockX + off[hit.sideHit][0];
        int y = hit.blockY + off[hit.sideHit][1];
        int z = hit.blockZ + off[hit.sideHit][2];
        if (w.getBlock(x, y, z).getMaterial().blocksMovement()) return false;
        if (w.getBlock(x, y + 1, z).getMaterial().blocksMovement()) {
            y--;
            if (w.getBlock(x, y, z).getMaterial().blocksMovement()) return false;
        }
        w.playSoundAtEntity(p, "mob.endermen.portal", 1F, 1F);
        p.mountEntity(null);
        p.setPositionAndUpdate(x + 0.5, y, z + 0.5);
        p.fallDistance = 0;
        w.playSoundAtEntity(p, "mob.endermen.portal", 1F, 1.4F);
        return true;
    }

    private boolean storm(World w, EntityPlayer p) {
        MovingObjectPosition hit = look(w, p, 48);
        if (hit == null || p.getDistance(hit.blockX, hit.blockY, hit.blockZ) < 5) return false;
        w.addWeatherEffect(new EntityLightningBolt(w, hit.blockX + 0.5, hit.blockY + 1, hit.blockZ + 0.5));
        return true;
    }

    /** Pulls mobs (not players) toward you. */
    private boolean vortex(World w, EntityPlayer p) {
        List<?> mobs = w.getEntitiesWithinAABB(EntityLiving.class, p.boundingBox.expand(10, 5, 10));
        for (Object o : mobs) {
            Entity m = (Entity) o;
            double dx = p.posX - m.posX, dz = p.posZ - m.posZ;
            double len = Math.max(1, Math.sqrt(dx * dx + dz * dz));
            m.motionX = dx / len * 0.9;
            m.motionY = 0.4;
            m.motionZ = dz / len * 0.9;
            m.velocityChanged = true;
        }
        if (!mobs.isEmpty()) w.playSoundAtEntity(p, "mob.wither.shoot", 0.6F, 0.6F);
        return !mobs.isEmpty();
    }

    @Override
    public boolean showDurabilityBar(ItemStack s) { return true; }

    @Override
    public double getDurabilityForDisplay(ItemStack s) {
        return 1.0 - (double) getCharge(s) / TechnoArcana.staffCapacity;
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void addInformation(ItemStack s, EntityPlayer p, List lines, boolean advanced) {
        lines.add(StatCollector.translateToLocal("mode.technoarcana." + MODES[mode(s)]));
        lines.add(StatCollector.translateToLocalFormatted("tip.technoarcana.charge", getCharge(s), TechnoArcana.staffCapacity));
    }
}
