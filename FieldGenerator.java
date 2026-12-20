package com.hollowbeta.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/**
 * "El Campo": una llanura infinita y plana bajo un cielo que nunca amanece. Arboles muertos,
 * puertas sueltas, farolas encendidas sin nadie y cruces al reves. Es el "afuera" de la casa.
 */
public class FieldGenerator extends ChunkGenerator {

    public static final Codec<FieldGenerator> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            BiomeSource.CODEC.fieldOf("biome_source").forGetter(ChunkGenerator::getBiomeSource)
    ).apply(inst, FieldGenerator::new));

    private static final int BASE = 48;
    public static final int GROUND = 60;

    public FieldGenerator(BiomeSource source) {
        super(source);
    }

    private static long hash(int x, int z, int salt) {
        long h = x * 341873128712L + z * 132897987541L + salt * 0x9E3779B97F4A7C15L + 0x2545F4914F6CDD1DL;
        h += 0x9E3779B97F4A7C15L;
        h = (h ^ (h >>> 30)) * 0xBF58476D1CE4E5B9L;
        h = (h ^ (h >>> 27)) * 0x94D049BB133111EBL;
        return h ^ (h >>> 31);
    }

    private static double rnd(int x, int z, int salt) {
        return (hash(x, z, salt) >>> 11) * (1.0D / (1L << 53));
    }

    private static void set(ChunkAccess c, BlockPos.MutableBlockPos m, int x, int y, int z, BlockState s) {
        c.setBlockState(m.set(x, y, z), s, false);
    }

    private void buildChunk(ChunkAccess chunk) {
        chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG);
        chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG);

        ChunkPos cp = chunk.getPos();
        final int cx = cp.x;
        final int cz = cp.z;
        final int x0 = cp.getMinBlockX();
        final int z0 = cp.getMinBlockZ();
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();

        final BlockState stone = Blocks.STONE.defaultBlockState();
        final BlockState dirt = Blocks.DIRT.defaultBlockState();
        final BlockState grass = Blocks.GRASS_BLOCK.defaultBlockState();
        final BlockState log = Blocks.DARK_OAK_LOG.defaultBlockState();
        final BlockState logX = log.setValue(RotatedPillarBlock.AXIS, Direction.Axis.X);
        final BlockState logZ = log.setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z);
        final BlockState fence = Blocks.DARK_OAK_FENCE.defaultBlockState();
        final BlockState lamp = Blocks.REDSTONE_LAMP.defaultBlockState().setValue(BlockStateProperties.LIT, true);

        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int x = x0 + lx;
                int z = z0 + lz;
                set(chunk, m, x, BASE, z, Blocks.BEDROCK.defaultBlockState());
                for (int y = BASE + 1; y < GROUND - 3; y++) set(chunk, m, x, y, z, stone);
                for (int y = GROUND - 3; y < GROUND; y++) set(chunk, m, x, y, z, dirt);
                set(chunk, m, x, GROUND, z, grass);
                double p = rnd(x, z, 60);
                if (p < 0.07D) set(chunk, m, x, GROUND + 1, z, Blocks.GRASS.defaultBlockState());
                else if (p < 0.085D) set(chunk, m, x, GROUND + 1, z, Blocks.DEAD_BUSH.defaultBlockState());
            }
        }

        // Chunk de aparicion: un muro de piedra aislado con la puerta de hierro (la salida)
        if (cx == 0 && cz == 0) {
            BlockState brick = Blocks.STONE_BRICKS.defaultBlockState();
            for (int lx = 5; lx <= 11; lx++) {
                for (int y = GROUND + 1; y <= GROUND + 4; y++) {
                    set(chunk, m, x0 + lx, y, z0 + 4, brick);
                }
            }
            BlockState lower = Blocks.IRON_DOOR.defaultBlockState().setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER)
                    .setValue(DoorBlock.FACING, Direction.SOUTH);
            BlockState upper = Blocks.IRON_DOOR.defaultBlockState().setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER)
                    .setValue(DoorBlock.FACING, Direction.SOUTH);
            set(chunk, m, x0 + 8, GROUND + 1, z0 + 4, lower);
            set(chunk, m, x0 + 8, GROUND + 2, z0 + 4, upper);
            // las dos farolas que iluminan la salida
            for (int lx : new int[]{4, 12}) {
                for (int y = GROUND + 1; y <= GROUND + 4; y++) set(chunk, m, x0 + lx, y, z0 + 7, fence);
                set(chunk, m, x0 + lx, GROUND + 5, z0 + 7, lamp);
            }
            return;
        }

        double r = rnd(cx, cz, 50);
        int fx = 3 + (int) (rnd(cx, cz, 51) * 10.0D);
        int fz = 3 + (int) (rnd(cx, cz, 52) * 10.0D);
        int X = x0 + fx;
        int Z = z0 + fz;

        if (r < 0.16D) {
            // arbol muerto
            int h = 5 + (int) (rnd(cx, cz, 53) * 4.0D);
            for (int y = 1; y <= h; y++) set(chunk, m, X, GROUND + y, Z, log);
            set(chunk, m, X + 1, GROUND + h - 1, Z, logX);
            set(chunk, m, X + 2, GROUND + h, Z, logX);
            set(chunk, m, X - 1, GROUND + h - 2, Z, logX);
            set(chunk, m, X, GROUND + h - 3, Z + 1, logZ);
            set(chunk, m, X, GROUND + h - 2, Z + 2, logZ);
        } else if (r < 0.25D) {
            // puerta sola, abierta a ningun lado
            Direction f = Direction.from2DDataValue((int) (hash(cx, cz, 54) >>> 3) & 3);
            set(chunk, m, X, GROUND + 1, Z, Blocks.OAK_DOOR.defaultBlockState()
                    .setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER).setValue(DoorBlock.FACING, f));
            set(chunk, m, X, GROUND + 2, Z, Blocks.OAK_DOOR.defaultBlockState()
                    .setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER).setValue(DoorBlock.FACING, f));
        } else if (r < 0.33D) {
            // farola encendida
            for (int y = 1; y <= 4; y++) set(chunk, m, X, GROUND + y, Z, fence);
            set(chunk, m, X, GROUND + 5, Z, lamp);
        } else if (r < 0.37D) {
            // cruz invertida
            for (int y = 1; y <= 7; y++) set(chunk, m, X, GROUND + y, Z, log);
            set(chunk, m, X - 1, GROUND + 3, Z, logX);
            set(chunk, m, X + 1, GROUND + 3, Z, logX);
            set(chunk, m, X, GROUND + 8, Z, Blocks.REDSTONE_TORCH.defaultBlockState());
        } else if (r < 0.45D) {
            // muro en ruinas
            int len = 5 + (int) (rnd(cx, cz, 55) * 6.0D);
            boolean alongX = (hash(cx, cz, 56) & 1L) == 0L;
            for (int i = 0; i < len; i++) {
                int h = 1 + (int) (rnd(X + i * 7, Z + i * 13, 57) * 4.0D);
                for (int y = 1; y <= h; y++) {
                    int px = alongX ? Math.min(x0 + 15, X + i) : X;
                    int pz = alongX ? Z : Math.min(z0 + 15, Z + i);
                    set(chunk, m, px, GROUND + y, pz,
                            (y + i) % 3 == 0 ? Blocks.MOSSY_COBBLESTONE.defaultBlockState() : Blocks.COBBLESTONE.defaultBlockState());
                }
            }
        } else if (r < 0.50D) {
            // cerca rota
            for (int i = 0; i < 8; i++) {
                int px = Math.min(x0 + 15, X + i);
                if (rnd(px, Z, 58) < 0.7D) set(chunk, m, px, GROUND + 1, Z, fence);
            }
        } else if (r < 0.53D) {
            // monolito negro
            for (int y = 1; y <= 7; y++) {
                set(chunk, m, X, GROUND + y, Z, Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
                set(chunk, m, X + 1, GROUND + y, Z, Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
            }
        } else if (r < 0.56D) {
            // un solo banco, mirando a la nada
            set(chunk, m, X, GROUND + 1, Z, Blocks.OAK_STAIRS.defaultBlockState()
                    .setValue(net.minecraft.world.level.block.StairBlock.FACING, Direction.SOUTH));
            set(chunk, m, X + 1, GROUND + 1, Z, Blocks.OAK_STAIRS.defaultBlockState()
                    .setValue(net.minecraft.world.level.block.StairBlock.FACING, Direction.SOUTH));
        }
    }

    @Override
    protected Codec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    @Override
    public void applyCarvers(WorldGenRegion region, long seed, RandomState random, BiomeManager biomeManager,
                             StructureManager structureManager, ChunkAccess chunk, GenerationStep.Carving step) {
    }

    @Override
    public void buildSurface(WorldGenRegion region, StructureManager structureManager, RandomState random, ChunkAccess chunk) {
    }

    @Override
    public void spawnOriginalMobs(WorldGenRegion region) {
    }

    @Override
    public int getGenDepth() {
        return 128;
    }

    @Override
    public CompletableFuture<ChunkAccess> fillFromNoise(Executor executor, Blender blender, RandomState random,
                                                        StructureManager structureManager, ChunkAccess chunk) {
        buildChunk(chunk);
        return CompletableFuture.completedFuture(chunk);
    }

    @Override
    public int getSeaLevel() {
        return 0;
    }

    @Override
    public int getMinY() {
        return 0;
    }

    @Override
    public int getBaseHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor level, RandomState random) {
        return GROUND + 1;
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level, RandomState random) {
        return new NoiseColumn(level.getMinBuildHeight(), new BlockState[0]);
    }

    @Override
    public void addDebugScreenInfo(List<String> info, RandomState random, BlockPos pos) {
    }
}
