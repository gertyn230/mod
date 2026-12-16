package technoarcana;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.util.EnumHelper;

@Mod(modid = TechnoArcana.ID, name = "TechnoArcana", version = "1.0.0", acceptedMinecraftVersions = "[1.7.10]")
public class TechnoArcana {
    public static final String ID = "technoarcana";

    @SidedProxy(clientSide = "technoarcana.ClientProxy", serverSide = "technoarcana.CommonProxy")
    public static CommonProxy proxy;

    public static int oreVeins, pylonCapacity, staffCapacity, magnetRadius;

    public static final CreativeTabs TAB = new CreativeTabs(ID) {
        @Override
        public Item getTabIconItem() {
            return staff;
        }
    };

    public static Block ore, pylon, altar;
    public static Item shard, frame, staff, magnet, boots;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent e) {
        Configuration c = new Configuration(e.getSuggestedConfigurationFile());
        oreVeins = c.getInt("oreVeinsPerChunk", "world", 6, 0, 64, "Ether ore veins per chunk");
        pylonCapacity = c.getInt("pylonCapacity", "balance", 5000, 1000, 1000000, "Pylon ether capacity");
        staffCapacity = c.getInt("staffCapacity", "balance", 4000, 500, 1000000, "Staff ether capacity");
        magnetRadius = c.getInt("magnetRadius", "balance", 7, 1, 32, "Magnet radius");
        c.save();

        ore = new BlockEtherOre();
        pylon = new BlockPylon();
        altar = new BlockAltar();
        GameRegistry.registerBlock(ore, "ether_ore");
        GameRegistry.registerBlock(pylon, "pylon");
        GameRegistry.registerBlock(altar, "altar");

        shard = simple("ether_shard");
        frame = simple("staff_frame");
        staff = new ItemStaff();
        magnet = new ItemMagnet();
        ItemArmor.ArmorMaterial mat = EnumHelper.addArmorMaterial("ETHER", 40, new int[] {3, 8, 6, 3}, 20);
        boots = new ItemGravityBoots(mat);
        GameRegistry.registerItem(shard, "ether_shard");
        GameRegistry.registerItem(frame, "staff_frame");
        GameRegistry.registerItem(staff, "staff");
        GameRegistry.registerItem(magnet, "magnet");
        GameRegistry.registerItem(boots, "gravity_boots");

        GameRegistry.registerTileEntity(TilePylon.class, ID + ":pylon");
        GameRegistry.registerTileEntity(TileAltar.class, ID + ":altar");
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent e) {
        GameRegistry.registerWorldGenerator(new OreGen(), 5);
        MinecraftForge.EVENT_BUS.register(new BootsEvents());
        proxy.init();

        GameRegistry.addRecipe(new ItemStack(pylon), " S ", " I ", "ORO",
            'S', shard, 'I', Items.iron_ingot, 'O', Blocks.obsidian, 'R', Items.redstone);
        GameRegistry.addRecipe(new ItemStack(altar), "SGS", " O ", "OOO",
            'S', shard, 'G', Items.gold_ingot, 'O', Blocks.obsidian);
        GameRegistry.addRecipe(new ItemStack(frame), "  S", " B ", "G  ",
            'S', shard, 'B', Items.blaze_rod, 'G', Items.gold_ingot);
    }

    private static Item simple(String name) {
        return new Item().setUnlocalizedName(ID + "." + name).setTextureName(ID + ":" + name).setCreativeTab(TAB);
    }
}
