package technoarcana;

import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;

/** Item floating and spinning above the altar. */
public class RenderAltar extends TileEntitySpecialRenderer {
    @Override
    public void renderTileEntityAt(TileEntity te, double x, double y, double z, float partial) {
        ItemStack stack = ((TileAltar) te).getStack();
        if (stack == null) return;
        ItemStack one = stack.copy();
        one.stackSize = 1;
        EntityItem item = new EntityItem(te.getWorldObj(), 0, 0, 0, one);
        item.hoverStart = 0;
        float time = te.getWorldObj().getTotalWorldTime() + partial;

        GL11.glPushMatrix();
        GL11.glTranslated(x + 0.5, y + 1.05 + Math.sin(time / 10.0) * 0.07, z + 0.5);
        GL11.glRotatef(time * 3 % 360, 0, 1, 0);
        RenderItem.renderInFrame = true;
        RenderManager.instance.renderEntityWithPosYaw(item, 0, 0, 0, 0, 0);
        RenderItem.renderInFrame = false;
        GL11.glPopMatrix();
    }
}
