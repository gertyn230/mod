package technoarcana;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;

/** Gravity boots: no fall damage, higher jump, step up full blocks. */
public class BootsEvents {
    private static boolean wears(EntityLivingBase e) {
        if (!(e instanceof EntityPlayer)) return false;
        ItemStack s = ((EntityPlayer) e).inventory.armorInventory[0];
        return s != null && s.getItem() == TechnoArcana.boots;
    }

    @SubscribeEvent
    public void onFall(LivingFallEvent e) {
        if (wears(e.entityLiving)) e.distance = 0;
    }

    @SubscribeEvent
    public void onJump(LivingEvent.LivingJumpEvent e) {
        if (wears(e.entityLiving) && !e.entityLiving.isSneaking()) e.entityLiving.motionY += 0.22;
    }

    @SubscribeEvent
    public void onUpdate(LivingEvent.LivingUpdateEvent e) {
        if (!(e.entityLiving instanceof EntityPlayer)) return;
        if (wears(e.entityLiving)) {
            e.entityLiving.stepHeight = e.entityLiving.isSneaking() ? 0.5F : 1.0F;
            e.entityLiving.getEntityData().setBoolean("taStep", true);
        } else if (e.entityLiving.getEntityData().getBoolean("taStep")) {
            e.entityLiving.stepHeight = 0.5F;
            e.entityLiving.getEntityData().setBoolean("taStep", false);
        }
    }
}
