package technoarcana;

import net.minecraft.entity.Entity;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;

public class ItemGravityBoots extends ItemArmor {
    public ItemGravityBoots(ArmorMaterial material) {
        super(material, 0, 3);
        setUnlocalizedName(TechnoArcana.ID + ".gravity_boots");
        setTextureName(TechnoArcana.ID + ":gravity_boots");
        setCreativeTab(TechnoArcana.TAB);
    }

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, int slot, String type) {
        return TechnoArcana.ID + ":textures/models/armor/ether_layer_1.png";
    }
}
