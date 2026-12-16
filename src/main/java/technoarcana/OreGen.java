package technoarcana;

import cpw.mods.fml.common.IWorldGenerator;
import java.util.Random;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.feature.WorldGenMinable;

public class OreGen implements IWorldGenerator {
    @Override
    public void generate(Random r, int chunkX, int chunkZ, World world, IChunkProvider gen, IChunkProvider provider) {
        if (world.provider.dimensionId != 0) return;
        for (int i = 0; i < TechnoArcana.oreVeins; i++) {
            new WorldGenMinable(TechnoArcana.ore, 5)
                .generate(world, r, chunkX * 16 + r.nextInt(16), 5 + r.nextInt(40), chunkZ * 16 + r.nextInt(16));
        }
    }
}
