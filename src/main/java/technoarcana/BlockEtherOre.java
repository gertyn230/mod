package technoarcana;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.world.IBlockAccess;
import net.minecraft.util.MathHelper;

public class BlockEtherOre extends Block {
    public BlockEtherOre() {
        super(Material.rock);
        setBlockName(TechnoArcana.ID + ".ether_ore");
        setBlockTextureName(TechnoArcana.ID + ":ether_ore");
        setCreativeTab(TechnoArcana.TAB);
        setHardness(3.0F);
        setResistance(5.0F);
        setHarvestLevel("pickaxe", 2);
        setLightLevel(0.3F);
    }

    @Override
    public Item getItemDropped(int meta, Random random, int fortune) {
        return TechnoArcana.shard;
    }

    @Override
    public int quantityDropped(int meta, int fortune, Random random) {
        return 1 + random.nextInt(3) + (fortune > 0 ? random.nextInt(fortune + 1) : 0);
    }

    @Override
    public int getExpDrop(IBlockAccess world, int meta, int fortune) {
        return MathHelper.getRandomIntegerInRange(new Random(), 2, 5);
    }
}
