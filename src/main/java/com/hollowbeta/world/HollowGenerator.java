package com.hollowbeta.world;

import com.hollowbeta.dread.Diaries;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.DoorBlock;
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
 * Generador de la dimension liminal: una cuadricula infinita de habitaciones de 16x16
 * (una por chunk) con paredes compartidas y puertas decididas por un hash determinista.
 * Estetica Beta: lana, arenisca, tablones, cobblestone, obsidiana, lamparas de redstone.
 */
public class HollowGenerator extends ChunkGenerator {

    public static final Codec<HollowGenerator> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            BiomeSource.CODEC.fieldOf("biome_source").forGetter(ChunkGenerator::getBiomeSource)
    ).apply(inst, HollowGenerator::new));

    private static final int BASE = 48;
    private static final int FLOOR = 60;
    private static final int WALL_TOP = 79;

    private enum Kind { EMPTY, PILLARS, POOL, HALL, CHURCH, DOOR, HOME }

    private record Palette(BlockState wall, BlockState floor, BlockState ceil, BlockState pillar) {}

    private static final Palette[] PALETTES = {
            // 0: oficina amarilla
            new Palette(Blocks.SANDSTONE.defaultBlockState(), Blocks.BROWN_WOOL.defaultBlockState(),
                    Blocks.OAK_PLANKS.defaultBlockState(), Blocks.SANDSTONE.defaultBlockState()),
            // 1: piedra gris
            new Palette(Blocks.STONE_BRICKS.defaultBlockState(), Blocks.COBBLESTONE.defaultBlockState(),
                    Blocks.STONE.defaultBlockState(), Blocks.STONE_BRICKS.defaultBlockState()),
            // 2: madera
            new Palette(Blocks.OAK_PLANKS.defaultBlockState(), Blocks.SPRUCE_PLANKS.defaultBlockState(),
                    Blocks.OAK_PLANKS.defaultBlockState(), Blocks.OAK_LOG.defaultBlockState()),
            // 3: hospital
            new Palette(Blocks.WHITE_WOOL.defaultBlockState(), Blocks.LIGHT_GRAY_WOOL.defaultBlockState(),
                    Blocks.WHITE_WOOL.defaultBlockState(), Blocks.WHITE_WOOL.defaultBlockState())
    };

    public HollowGenerator(BiomeSource source) {
        super(source);
    }

    // ------------------------------------------------------------------ hash determinista

    private static long hash(int x, int z, int salt) {
        long h = x * 341873128712L + z * 132897987541L + salt * 0x9E3779B97F4A7C15L + 0x5DEECE66DL;
        h += 0x9E3779B97F4A7C15L;
        h = (h ^ (h >>> 30)) * 0xBF58476D1CE4E5B9L;
        h = (h ^ (h >>> 27)) * 0x94D049BB133111EBL;
        return h ^ (h >>> 31);
    }

    private static double rnd(int x, int z, int salt) {
        return (hash(x, z, salt) >>> 11) * (1.0D / (1L << 53));
    }

    private static boolean isChurchSpot(int cx, int cz) {
        return (cx == 0 && cz == 2) || (cx == -2 && cz == 0) || (cx == 0 && cz == -2)
                || (cx == 3 && cz == 3) || (cx == -3 && cz == -3);
    }

    private static Kind kindOf(int cx, int cz) {
        if (cx == 0 && cz == 0) return Kind.HOME;
        if (cx == 2 && cz == 0) return Kind.DOOR;
        if (isChurchSpot(cx, cz)) return Kind.CHURCH;
        double r = rnd(cx, cz, 2);
        if (r < 0.42D) return Kind.EMPTY;
        if (r < 0.57D) return Kind.PILLARS;
        if (r < 0.67D) return Kind.POOL;
        if (r < 0.85D) return Kind.HALL;
        if (r < 0.93D) return Kind.CHURCH;
        return Kind.EMPTY;
    }

    private static int diaryOf(int cx, int cz) {
        if (cx == 0 && cz == 2) return 2;
        if (cx == -2 && cz == 0) return 3;
        if (cx == 0 && cz == -2) return 4;
        if (cx == 3 && cz == 3) return 5;
        if (cx == -3 && cz == -3) return 6;
        return 2 + (int) ((hash(cx, cz, 5) >>> 1) % 5L);
    }

    private static Palette paletteOf(int cx, int cz, Kind kind) {
        if (kind == Kind.HOME) return PALETTES[2];
        int idx = (int) ((hash(Math.floorDiv(cx, 4), Math.floorDiv(cz, 4), 3) >>> 1) % PALETTES.length);
        return PALETTES[idx];
    }

    private static int ceilOf(Kind kind) {
        return switch (kind) {
            case CHURCH -> 75;
            case DOOR -> 67;
            case POOL -> 66;
            default -> 65;
        };
    }

    private static boolean doorW(int cx, int cz) {
        if (cx == 1 && cz == 0) return true;
        Kind k = kindOf(cx, cz);
        if (k == Kind.HOME || k == Kind.DOOR || k == Kind.CHURCH) return true;
        return rnd(cx, cz, 10) < 0.75D;
    }

    private static boolean doorN(int cx, int cz) {
        if (cx == 0 && cz == 1) return true;
        Kind k = kindOf(cx, cz);
        if (k == Kind.HOME || k == Kind.DOOR || k == Kind.CHURCH) return true;
        return rnd(cx, cz, 11) < 0.75D;
    }

    private static boolean isLampSpot(int lx, int lz) {
        return (lx == 4 || lx == 12) && (lz == 4 || lz == 12);
    }

    // ------------------------------------------------------------------ construccion

    private static void set(ChunkAccess c, BlockPos.MutableBlockPos m, int x, int y, int z, BlockState s) {
        c.setBlockState(m.set(x, y, z), s, false);
    }

    private void buildChunk(ChunkAccess chunk) {
        chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG);
        chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG);

        ChunkPos cp = chunk.getPos();
        final int cx = cp.x;
        final int cz = cp.z;
        final Kind kind = kindOf(cx, cz);
        final Palette pal = paletteOf(cx, cz, kind);
        final int ceilY = ceilOf(kind);
        final boolean dW = doorW(cx, cz);
        final boolean dN = doorN(cx, cz);
        final int x0 = cp.getMinBlockX();
        final int z0 = cp.getMinBlockZ();

        final BlockState bedrock = Blocks.BEDROCK.defaultBlockState();
        final BlockState stone = Blocks.STONE.defaultBlockState();
        final BlockState air = Blocks.AIR.defaultBlockState();
        final BlockState water = Blocks.WATER.defaultBlockState();
        final BlockState slab = Blocks.OAK_SLAB.defaultBlockState();
        final BlockState obsidian = Blocks.OBSIDIAN.defaultBlockState();
        final BlockState log = Blocks.OAK_LOG.defaultBlockState();
        final BlockState logZ = Blocks.OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z);
        final BlockState redTorch = Blocks.REDSTONE_TORCH.defaultBlockState();
        final BlockState torch = Blocks.TORCH.defaultBlockState();
        final BlockState chair = Blocks.OAK_STAIRS.defaultBlockState()
                .setValue(StairBlock.FACING, Direction.from2DDataValue((int) (hash(cx, cz, 21) >>> 3) & 3));
        final boolean hasChair = kind == Kind.EMPTY && rnd(cx, cz, 20) < 0.4D;

        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();

        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int x = x0 + lx;
                int z = z0 + lz;

                // cimientos y suelo
                set(chunk, m, x, BASE, z, bedrock);
                for (int y = BASE + 1; y < FLOOR; y++) set(chunk, m, x, y, z, stone);
                set(chunk, m, x, FLOOR, z, pal.floor());

                // techo (con lamparas)
                BlockState ceil = pal.ceil();
                if (kind != Kind.CHURCH && isLampSpot(lx, lz)) {
                    boolean lit = kind == Kind.HOME || rnd(x, z, 30) >= 0.25D;
                    ceil = Blocks.REDSTONE_LAMP.defaultBlockState().setValue(BlockStateProperties.LIT, lit);
                }
                set(chunk, m, x, ceilY, z, ceil);

                // paredes compartidas (este chunk posee el muro oeste y el norte)
                if (lx == 0 || lz == 0) {
                    boolean gap = false;
                    if (lx == 0 && lz >= 6 && lz <= 9 && dW) gap = true;
                    if (lz == 0 && lx >= 6 && lx <= 9 && dN) gap = true;
                    for (int y = FLOOR + 1; y <= WALL_TOP; y++) {
                        if (gap && y <= FLOOR + 3) continue;
                        set(chunk, m, x, y, z, pal.wall());
                    }
                }

                if (lx == 0 || lz == 0) continue;

                // interior segun el tipo de habitacion
                switch (kind) {
                    case PILLARS -> {
                        if (lx % 4 == 3 && lz % 4 == 3) {
                            for (int y = FLOOR + 1; y < ceilY; y++) set(chunk, m, x, y, z, pal.pillar());
                        }
                    }
                    case POOL -> {
                        if (lx >= 3 && lx <= 12 && lz >= 3 && lz <= 12) {
                            set(chunk, m, x, FLOOR, z, air);
                            for (int y = FLOOR - 3; y < FLOOR; y++) set(chunk, m, x, y, z, water);
                        }
                    }
                    case HALL -> {
                        boolean partition = lz == 5 || lz == 11;
                        boolean gapHere = lx >= 6 && lx <= 9;
                        if (partition && !gapHere) {
                            for (int y = FLOOR + 1; y < ceilY; y++) set(chunk, m, x, y, z, pal.wall());
                        }
                    }
                    case CHURCH -> {
                        // bancos (dejando libre el pasillo central z 7..9)
                        if ((lx == 3 || lx == 5 || lx == 7 || lx == 9)
                                && ((lz >= 2 && lz <= 6) || (lz >= 10 && lz <= 14))) {
                            set(chunk, m, x, FLOOR + 1, z, slab);
                        }
                        // altar de obsidiana con dos antorchas rojas
                        if (lx == 13 && lz >= 6 && lz <= 10) {
                            set(chunk, m, x, FLOOR + 1, z, obsidian);
                            if (lz == 6 || lz == 10) set(chunk, m, x, FLOOR + 2, z, redTorch);
                        }
                        // cruz invertida contra la pared del fondo: tallo largo, brazos abajo
                        if (lx == 15 && lz == 8) {
                            for (int y = FLOOR + 1; y <= FLOOR + 12; y++) set(chunk, m, x, y, z, log);
                        }
                        if (lx == 15 && lz >= 6 && lz <= 10 && lz != 8) {
                            set(chunk, m, x, FLOOR + 4, z, logZ);
                        }
                    }
                    case DOOR -> {
                        // marco aislado con una puerta de hierro que no abre sola
                        if (lz == 8 && lx >= 10 && lx <= 14) {
                            for (int y = FLOOR + 1; y <= FLOOR + 4; y++) set(chunk, m, x, y, z, pal.wall());
                            if (lx == 12) {
                                BlockState lower = Blocks.IRON_DOOR.defaultBlockState()
                                        .setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER);
                                BlockState upper = Blocks.IRON_DOOR.defaultBlockState()
                                        .setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER);
                                set(chunk, m, x, FLOOR + 1, z, lower);
                                set(chunk, m, x, FLOOR + 2, z, upper);
                            }
                        }
                    }
                    case HOME -> {
                        if (lx == 3 && lz == 3) set(chunk, m, x, FLOOR + 1, z, Blocks.CRAFTING_TABLE.defaultBlockState());
                        if ((lx == 3 || lx == 4) && lz == 12) {
                            set(chunk, m, x, FLOOR + 1, z, Blocks.BOOKSHELF.defaultBlockState());
                            set(chunk, m, x, FLOOR + 2, z, Blocks.BOOKSHELF.defaultBlockState());
                        }
                        if (lx == 12 && lz == 13) set(chunk, m, x, FLOOR + 1, z, torch);
                    }
                    default -> {
                        if (hasChair && lx == 12 && lz == 5) set(chunk, m, x, FLOOR + 1, z, chair);
                    }
                }
            }
        }
    }

    // El cofre lleva BlockEntity, asi que se coloca en la fase de decoracion (WorldGenLevel).
    @Override
    public void applyBiomeDecoration(WorldGenLevel level, ChunkAccess chunk, StructureManager structureManager) {
        ChunkPos cp = chunk.getPos();
        Kind kind = kindOf(cp.x, cp.z);
        if (kind == Kind.HOME) {
            placeChest(level, cp, 13, FLOOR + 1, 13, 1);
        } else if (kind == Kind.CHURCH) {
            placeChest(level, cp, 13, FLOOR + 2, 8, diaryOf(cp.x, cp.z));
        }
    }

    private static void placeChest(WorldGenLevel level, ChunkPos cp, int lx, int y, int lz, int diary) {
        BlockPos pos = new BlockPos(cp.getMinBlockX() + lx, y, cp.getMinBlockZ() + lz);
        level.setBlock(pos, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.WEST), 2);
        if (level.getBlockEntity(pos) instanceof ChestBlockEntity chest) {
            chest.setItem(13, Diaries.make(diary));
        }
    }

    // ------------------------------------------------------------------ ChunkGenerator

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
        return FLOOR + 1;
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level, RandomState random) {
        return new NoiseColumn(level.getMinBuildHeight(), new BlockState[0]);
    }

    @Override
    public void addDebugScreenInfo(List<String> info, RandomState random, BlockPos pos) {
    }
}
