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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.LadderBlock;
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

    private enum Kind { EMPTY, PILLARS, POOL, HALL, CHURCH, DOOR, HOME, LIBRARY, CLASSROOM, WAITING, VOID_HALL, FLOODED, WELL }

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
                    Blocks.WHITE_WOOL.defaultBlockState(), Blocks.WHITE_WOOL.defaultBlockState()),
            // 4: azulejos de piscina
            new Palette(Blocks.LIGHT_BLUE_TERRACOTTA.defaultBlockState(), Blocks.WHITE_TERRACOTTA.defaultBlockState(),
                    Blocks.QUARTZ_BLOCK.defaultBlockState(), Blocks.QUARTZ_BLOCK.defaultBlockState()),
            // 5: ladrillo rojo oscuro
            new Palette(Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.RED_NETHER_BRICKS.defaultBlockState(),
                    Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.RED_NETHER_BRICKS.defaultBlockState()),
            // 6: sotano humedo
            new Palette(Blocks.MOSSY_COBBLESTONE.defaultBlockState(), Blocks.GRAVEL.defaultBlockState(),
                    Blocks.MOSSY_COBBLESTONE.defaultBlockState(), Blocks.MOSSY_COBBLESTONE.defaultBlockState()),
            // 7: negro pulido
            new Palette(Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), Blocks.BLACKSTONE.defaultBlockState(),
                    Blocks.BLACKSTONE.defaultBlockState(), Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState())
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
        if (r < 0.28D) return Kind.EMPTY;
        if (r < 0.38D) return Kind.PILLARS;
        if (r < 0.44D) return Kind.POOL;
        if (r < 0.56D) return Kind.HALL;
        if (r < 0.62D) return Kind.CHURCH;
        if (r < 0.69D) return Kind.LIBRARY;
        if (r < 0.75D) return Kind.CLASSROOM;
        if (r < 0.81D) return Kind.WAITING;
        if (r < 0.87D) return Kind.VOID_HALL;
        if (r < 0.93D) return Kind.FLOODED;
        if (r < 0.97D) return Kind.WELL;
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
        if (rnd(cx, cz, 7) < 0.08D) {
            idx = (int) ((hash(cx, cz, 8) >>> 1) % PALETTES.length); // una sala "equivocada" en su barrio
        }
        return PALETTES[idx];
    }

    private static int ceilOf(Kind kind) {
        return switch (kind) {
            case CHURCH -> 75;
            case DOOR -> 67;
            case POOL -> 66;
            case LIBRARY -> 68;
            case VOID_HALL -> 78;
            case WELL -> 70;
            case FLOODED -> 66;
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
                boolean lampHere = kind == Kind.VOID_HALL ? (lx == 8 && lz == 8) : isLampSpot(lx, lz);
                if (kind != Kind.CHURCH && lampHere) {
                    boolean lit = kind == Kind.HOME || kind == Kind.VOID_HALL
                            || (kind != Kind.FLOODED && rnd(x, z, 30) >= 0.25D);
                    ceil = Blocks.REDSTONE_LAMP.defaultBlockState().setValue(BlockStateProperties.LIT, lit);
                }
                if (kind == Kind.WELL && lx >= 7 && lx <= 9 && lz >= 7 && lz <= 9) {
                    ceil = air; // un agujero en el techo: arriba solo hay oscuridad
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
                    case LIBRARY -> {
                        boolean row = lx == 3 || lx == 4 || lx == 7 || lx == 8 || lx == 11 || lx == 12;
                        if (row && lz >= 2 && lz <= 13 && lz != 7 && lz != 8) {
                            for (int y = FLOOR + 1; y <= FLOOR + 3; y++) set(chunk, m, x, y, z, Blocks.BOOKSHELF.defaultBlockState());
                        }
                        if (lx == 14 && lz == 14) set(chunk, m, x, FLOOR + 1, z, Blocks.LECTERN.defaultBlockState());
                    }
                    case CLASSROOM -> {
                        if ((lx == 4 || lx == 7 || lx == 10) && (lz == 3 || lz == 5 || lz == 10 || lz == 12)) {
                            set(chunk, m, x, FLOOR + 1, z, slab);
                            set(chunk, m, x, FLOOR + 1, z + 1, chair.setValue(StairBlock.FACING, Direction.NORTH));
                        }
                        if (lx == 15 && ((lz >= 2 && lz <= 5) || (lz >= 10 && lz <= 13))) {
                            set(chunk, m, x, FLOOR + 2, z, Blocks.BLACK_WOOL.defaultBlockState());
                            set(chunk, m, x, FLOOR + 3, z, Blocks.BLACK_WOOL.defaultBlockState());
                        }
                    }
                    case WAITING -> {
                        boolean ringX = (lz == 2 || lz == 13) && lx >= 2 && lx <= 13 && !(lx >= 6 && lx <= 9);
                        boolean ringZ = (lx == 2 || lx == 13) && lz >= 2 && lz <= 13 && !(lz >= 6 && lz <= 9);
                        if (ringX || ringZ) {
                            Direction face = lz == 2 ? Direction.SOUTH : lz == 13 ? Direction.NORTH
                                    : lx == 2 ? Direction.EAST : Direction.WEST;
                            set(chunk, m, x, FLOOR + 1, z, chair.setValue(StairBlock.FACING, face));
                        }
                        if (lx == 8 && lz == 8) set(chunk, m, x, FLOOR + 1, z, Blocks.JUKEBOX.defaultBlockState());
                    }
                    case VOID_HALL -> {
                        if (lx == 8 && lz == 8) set(chunk, m, x, FLOOR + 1, z, chair);
                    }
                    case FLOODED -> {
                        set(chunk, m, x, FLOOR, z, water);
                        set(chunk, m, x, FLOOR - 1, z, stone);
                        if (rnd(x, z, 40) < 0.03D) set(chunk, m, x, FLOOR, z, slab);
                    }
                    case WELL -> {
                        int dx = Math.abs(lx - 8);
                        int dz = Math.abs(lz - 8);
                        int ring = Math.max(dx, dz);
                        if (ring <= 1) {
                            set(chunk, m, x, FLOOR, z, air);
                            for (int y = FLOOR - 3; y < FLOOR; y++) set(chunk, m, x, y, z, water);
                        } else if (ring == 2) {
                            set(chunk, m, x, FLOOR + 1, z, Blocks.COBBLESTONE_WALL.defaultBlockState());
                        }
                    }
                    default -> {
                        if (hasChair && lx == 12 && lz == 5) set(chunk, m, x, FLOOR + 1, z, chair);
                    }
                }
            }
        }

        decorate(new RealmKit(chunk, 0), kind, pal, ceilY, dW, dN, doorW(cx + 1, cz), doorN(cx, cz + 1));
    }

    // ------------------------------------------------------------------ decoracion densa

    private static final Block[] ALT_FLOORS = {Blocks.BLACK_WOOL, Blocks.GRAY_WOOL, Blocks.RED_WOOL,
            Blocks.WHITE_TERRACOTTA, Blocks.DARK_OAK_PLANKS, Blocks.POLISHED_ANDESITE, Blocks.CYAN_TERRACOTTA,
            Blocks.YELLOW_WOOL};
    private static final Block[] RUNNERS = {Blocks.RED_CARPET, Blocks.YELLOW_CARPET, Blocks.BLACK_CARPET,
            Blocks.GREEN_CARPET, Blocks.PURPLE_CARPET, Blocks.ORANGE_CARPET, Blocks.GRAY_CARPET, Blocks.BLUE_CARPET};
    private static final Block[] BANDS = {Blocks.DARK_OAK_PLANKS, Blocks.POLISHED_ANDESITE, Blocks.CUT_SANDSTONE,
            Blocks.STRIPPED_OAK_LOG, Blocks.SMOOTH_STONE, Blocks.POLISHED_BLACKSTONE};
    private static final Block[] PAINT_BG = {Blocks.RED_WOOL, Blocks.YELLOW_WOOL, Blocks.MAGENTA_WOOL,
            Blocks.ORANGE_WOOL, Blocks.LIME_WOOL, Blocks.CYAN_WOOL};
    private static final Block[] BASEBOARDS = {Blocks.DARK_OAK_SLAB, Blocks.SMOOTH_STONE_SLAB,
            Blocks.STONE_BRICK_SLAB, Blocks.NETHER_BRICK_SLAB};
    private static final Block[] GLASS = {Blocks.RED_STAINED_GLASS, Blocks.BLUE_STAINED_GLASS,
            Blocks.PURPLE_STAINED_GLASS, Blocks.YELLOW_STAINED_GLASS, Blocks.ORANGE_STAINED_GLASS,
            Blocks.GREEN_STAINED_GLASS};
    private static final Block[] PANES = {Blocks.RED_STAINED_GLASS_PANE, Blocks.YELLOW_STAINED_GLASS_PANE,
            Blocks.PURPLE_STAINED_GLASS_PANE, Blocks.CYAN_STAINED_GLASS_PANE, Blocks.GREEN_STAINED_GLASS_PANE};

    private static Block pick(Block[] arr, long h) {
        return arr[(int) ((h >>> 1) % arr.length)];
    }

    private static void putAir(RealmKit k, int lx, int y, int lz, BlockState s) {
        if (k.get(lx, y, lz).isAir()) k.set(lx, y, lz, s);
    }

    /** Un bloque en la posicion i de un muro propio: oeste => (0,y,i); norte => (i,y,0). */
    private static void wset(RealmKit k, boolean west, int i, int y, BlockState s) {
        if (west) k.set(0, y, i, s);
        else k.set(i, y, 0, s);
    }

    private static boolean wsolid(RealmKit k, boolean west, int i, int y) {
        return !(west ? k.get(0, y, i) : k.get(i, y, 0)).isAir();
    }

    private static BlockState ladder(Direction d) {
        return Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, d);
    }

    /** Un adorno de pared de 3 de ancho (ventana, cuadro con cara sin ojos, un "3", rejilla, sangre). */
    private static void slot(RealmKit k, boolean west, int i0, int type, long h) {
        final int F = FLOOR;
        switch (type) {
            case 2, 7 -> {
                Block pane = type == 7 ? pick(PANES, h) : Blocks.GLASS_PANE;
                BlockState ps = west ? RealmKit.conn(pane, true, false, true, false)
                        : RealmKit.conn(pane, false, true, false, true);
                for (int i = i0; i < i0 + 3; i++) {
                    for (int y = F + 2; y <= F + 3; y++) {
                        if (wsolid(k, west, i, y)) wset(k, west, i, y, ps);
                    }
                }
            }
            case 3 -> {
                BlockState bg = pick(PAINT_BG, h).defaultBlockState();
                BlockState black = Blocks.BLACK_WOOL.defaultBlockState();
                BlockState frame = Blocks.DARK_OAK_PLANKS.defaultBlockState();
                for (int y = F + 2; y <= F + 4; y++) {
                    for (int d = -1; d <= 3; d++) {
                        int i = i0 + d;
                        if (i < 1 || i > 15 || !wsolid(k, west, i, y)) continue;
                        BlockState s;
                        if (d == -1 || d == 3) s = frame;
                        else if (y == F + 3 && (d == 0 || d == 2)) s = black;
                        else if (y == F + 2 && d == 1) s = black;
                        else s = bg;
                        wset(k, west, i, y, s);
                    }
                }
            }
            case 4 -> {
                BlockState red = Blocks.RED_CONCRETE.defaultBlockState();
                int[][] px = {{0, 2}, {1, 2}, {2, 2}, {1, 1}, {2, 1}, {0, 0}, {1, 0}, {2, 0}};
                for (int[] p : px) {
                    int i = i0 + p[0];
                    int y = F + 2 + p[1];
                    if (wsolid(k, west, i, y)) wset(k, west, i, y, red);
                }
            }
            case 5 -> {
                BlockState bars = west ? RealmKit.conn(Blocks.IRON_BARS, true, false, true, false)
                        : RealmKit.conn(Blocks.IRON_BARS, false, true, false, true);
                for (int i = i0; i < i0 + 3; i++) {
                    for (int y = F + 3; y <= F + 4; y++) {
                        if (wsolid(k, west, i, y)) wset(k, west, i, y, bars);
                    }
                }
            }
            case 6 -> {
                for (int i = i0; i < i0 + 3; i++) {
                    for (int y = F + 2; y <= F + 4; y++) {
                        if (wsolid(k, west, i, y) && RealmKit.rnd(i + k.x0, y + k.z0, (int) (h & 1023L)) < 0.55D) {
                            wset(k, west, i, y, Blocks.RED_TERRACOTTA.defaultBlockState());
                        }
                    }
                }
            }
            default -> {
            }
        }
    }

    private void decorate(RealmKit k, Kind kind, Palette pal, int ceilY, boolean dW, boolean dN, boolean dE, boolean dS) {
        final int F = FLOOR;
        final int cx = k.cx;
        final int cz = k.cz;
        final boolean home = kind == Kind.HOME;
        final boolean tall = ceilY - F > 6;
        final boolean flat = kind != Kind.POOL && kind != Kind.FLOODED && kind != Kind.WELL;
        final boolean wrong = !home && kind != Kind.DOOR && kind != Kind.CHURCH && k.r(70) < 0.07D;
        final int rx = Math.floorDiv(cx, 3);
        final int rz = Math.floorDiv(cz, 3);
        final BlockState alt = pick(ALT_FLOORS, hash(rx, rz, 71)).defaultBlockState();
        final BlockState trim = pick(BANDS, hash(rx, rz, 72)).defaultBlockState();
        final BlockState runner = pick(RUNNERS, hash(rx, rz, 73)).defaultBlockState();
        final BlockState bb = pick(BASEBOARDS, hash(rx, rz, 74)).defaultBlockState();
        final BlockState base = pal.floor();

        // ---- 1) patron de suelo (igual en una region de 2x2 habitaciones)
        if (flat && !home) {
            int pat = (int) ((hash(Math.floorDiv(cx, 2), Math.floorDiv(cz, 2), 72) >>> 1) % 5L);
            for (int lx = 1; lx < 16; lx++) {
                for (int lz = 1; lz < 16; lz++) {
                    if (!k.get(lx, F, lz).equals(base)) continue;
                    boolean use = switch (pat) {
                        case 0 -> ((lx + lz) & 1) == 0;
                        case 1 -> (lx % 4) < 2;
                        case 2 -> Math.min(Math.min(lx - 1, 15 - lx), Math.min(lz - 1, 15 - lz)) % 5 == 0;
                        case 3 -> (Math.abs(lx - 8) + Math.abs(lz - 8)) % 4 == 0;
                        default -> lx >= 7 && lx <= 9;
                    };
                    if (use) k.set(lx, F, lz, alt);
                }
            }
        }
        if (kind == Kind.POOL) {
            for (int lx = 2; lx <= 13; lx++) {
                for (int lz = 2; lz <= 13; lz++) {
                    if (!(lx >= 3 && lx <= 12 && lz >= 3 && lz <= 12)) k.set(lx, F, lz, alt);
                }
            }
        }

        // ---- 2) muros propios (oeste y norte): moldura, pilastras, adornos
        final BlockState post = Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState();
        for (int w = 0; w < 2; w++) {
            final boolean west = w == 0;
            for (int i = 1; i < 16; i++) {
                if (wsolid(k, west, i, F + 4)) wset(k, west, i, F + 4, trim);
            }
            for (int i : new int[]{0, 5, 10}) {
                for (int y = F + 1; y < ceilY; y++) {
                    if (wsolid(k, west, i, y)) wset(k, west, i, y, post);
                }
            }
            if (kind != Kind.CHURCH) {
                for (int s = 0; s < 2; s++) {
                    int i0 = s == 0 ? 11 : 2;
                    long hh = hash(cx * 2 + w, cz * 2 + s, 75);
                    int type = (int) ((hh >>> 1) % 8L);
                    slot(k, west, i0, type, hash(cx, cz, 76 + w * 2 + s));
                }
            }
        }

        // ---- 3) rodapie y alfombras que cruzan las puertas (continuidad entre salas)
        for (int i = 1; i < 16; i++) {
            boolean lane = i >= 6 && i <= 9;
            if (!(lane && dW)) putAir(k, 1, F + 1, i, bb);
            if (!(lane && dN)) putAir(k, i, F + 1, 1, bb);
            if (!(lane && dE)) putAir(k, 15, F + 1, i, bb);
            if (!(lane && dS)) putAir(k, i, F + 1, 15, bb);
        }
        for (int a = 0; a < 4; a++) {
            for (int b = 7; b <= 8; b++) {
                if (dW) putAir(k, 1 + a, F + 1, b, runner);
                if (dE) putAir(k, 12 + a, F + 1, b, runner);
                if (dN) putAir(k, b, F + 1, 1 + a, runner);
                if (dS) putAir(k, b, F + 1, 12 + a, runner);
            }
        }

        // ---- 4) techo: vigas, lamparas colgantes, tuberias, telaranas, rejillas
        if (!tall) {
            int bp = k.ri(78, 4);
            BlockState beamX = RealmKit.axis(Blocks.DARK_OAK_LOG, Direction.Axis.X);
            BlockState beamZ = RealmKit.axis(Blocks.DARK_OAK_LOG, Direction.Axis.Z);
            if (bp == 1 || bp == 3) for (int lx = 1; lx < 16; lx++) putAir(k, lx, ceilY - 1, 8, beamX);
            if (bp == 2 || bp == 3) for (int lz = 1; lz < 16; lz++) putAir(k, 8, ceilY - 1, lz, beamZ);
            if (k.r(79) < 0.55D && !wrong) {
                for (int[] p : new int[][]{{6, 4}, {10, 12}}) {
                    if (k.get(p[0], ceilY - 1, p[1]).isAir() && k.get(p[0], ceilY - 2, p[1]).isAir()) {
                        k.set(p[0], ceilY - 1, p[1], RealmKit.chain());
                        k.set(p[0], ceilY - 2, p[1], RealmKit.lantern(true));
                    }
                }
            }
            if (k.r(80) < 0.3D) {
                BlockState pipe = RealmKit.axis(Blocks.CHAIN, Direction.Axis.X);
                for (int lx = 1; lx < 16; lx++) putAir(k, lx, ceilY - 1, 2, pipe);
            }
            if (k.r(99) < 0.4D) {
                putAir(k, 1, ceilY - 2, 3 + k.ri(100, 9), RealmKit.trapdoor(Blocks.IRON_TRAPDOOR, Direction.EAST, true, false));
                putAir(k, 3 + k.ri(101, 9), ceilY - 2, 1, RealmKit.trapdoor(Blocks.IRON_TRAPDOOR, Direction.SOUTH, true, false));
            }
        } else {
            for (int[] p : new int[][]{{4, 4}, {11, 4}, {4, 11}, {11, 11}}) {
                putAir(k, p[0], ceilY - 1, p[1], RealmKit.chain());
                putAir(k, p[0], ceilY - 2, p[1], RealmKit.chain());
                putAir(k, p[0], ceilY - 3, p[1], RealmKit.chain());
                putAir(k, p[0], ceilY - 4, p[1], RealmKit.soulLantern(true));
            }
        }
        for (int[] c : new int[][]{{1, 1}, {15, 1}, {1, 15}, {15, 15}}) {
            if (k.rc(c[0], c[1], 83) < 0.5D) putAir(k, c[0], ceilY - 1, c[1], Blocks.COBWEB.defaultBlockState());
        }

        // ---- 5) basura, manchas y huellas (solo en suelos planos)
        if (flat) {
            boolean scatterKind = kind == Kind.EMPTY || kind == Kind.PILLARS || kind == Kind.HALL || kind == Kind.WAITING;
            if (scatterKind) {
                int n = 3 + k.ri(81, 6);
                for (int t = 0; t < n; t++) {
                    int lx = 2 + k.ri(90 + t * 2, 13);
                    int lz = 2 + k.ri(91 + t * 2, 13);
                    BlockState under = k.get(lx, F, lz);
                    if (!under.equals(base) && !under.equals(alt)) continue;
                    Direction dir = Direction.from2DDataValue(k.ri(140 + t, 4));
                    BlockState b = switch (k.ri(130 + t, 5)) {
                        case 0 -> RealmKit.slab(Blocks.COBBLESTONE_SLAB, false);
                        case 1 -> RealmKit.st(Blocks.GRAVEL);
                        case 2 -> RealmKit.stairs(Blocks.ANDESITE_STAIRS, dir, false);
                        case 3 -> RealmKit.st(Blocks.COBBLESTONE_WALL);
                        default -> RealmKit.candle(1, false);
                    };
                    putAir(k, lx, F + 1, lz, b);
                }
            }
            if (k.r(82) < 0.35D && !home) {
                int sx = 2 + k.ri(83, 10);
                int sz = 2 + k.ri(84, 10);
                for (int dx = 0; dx < 3; dx++) {
                    for (int dz = 0; dz < 2; dz++) {
                        BlockState u = k.get(sx + dx, F, sz + dz);
                        if ((u.equals(base) || u.equals(alt)) && k.rc(sx + dx, sz + dz, 85) < 0.75D) {
                            k.set(sx + dx, F, sz + dz, Blocks.RED_TERRACOTTA.defaultBlockState());
                        }
                    }
                }
            }
            if (k.r(86) < 0.25D && !home) {
                int off = k.ri(87, 5);
                for (int i = 0; i < 7; i++) {
                    putAir(k, 2 + i * 2, F + 1, 4 + (i & 1) * 2 + off, Blocks.BLACK_CARPET.defaultBlockState());
                }
            }
        }

        // ---- 6) muebles segun el tipo de sala
        switch (kind) {
            case EMPTY -> {
                if (k.r(88) < 0.6D) {
                    int bx = 8 + k.ri(89, 4);
                    int bz = 9 + k.ri(92, 4);
                    putAir(k, bx, F + 1, bz, RealmKit.slab(Blocks.DARK_OAK_SLAB, false));
                    putAir(k, bx + 1, F + 1, bz, RealmKit.slab(Blocks.DARK_OAK_SLAB, false));
                    Block mon = k.r(95) < 0.3D ? Blocks.SEA_LANTERN : Blocks.LIGHT_BLUE_STAINED_GLASS;
                    putAir(k, bx, F + 2, bz, RealmKit.st(mon));
                    putAir(k, bx + 1, F + 2, bz, RealmKit.st(Blocks.BLACK_CONCRETE));
                    putAir(k, bx, F + 1, bz + 1, RealmKit.stairs(Blocks.OAK_STAIRS, Direction.NORTH, false));
                }
                if (k.r(93) < 0.5D) {
                    for (int lz = 3; lz <= 4; lz++) {
                        putAir(k, 14, F + 1, lz, RealmKit.st(Blocks.LIGHT_GRAY_CONCRETE));
                        putAir(k, 14, F + 2, lz, RealmKit.st(Blocks.LIGHT_GRAY_CONCRETE));
                    }
                    putAir(k, 14, F + 3, 3, RealmKit.st(Blocks.POTTED_DEAD_BUSH));
                }
                if (k.r(94) < 0.5D) {
                    putAir(k, 4, F + 1, 10, RealmKit.slab(Blocks.OAK_SLAB, false));
                    putAir(k, 4, F + 2, 10, RealmKit.candle(2, true));
                    putAir(k, 3, F + 1, 10, RealmKit.stairs(Blocks.OAK_STAIRS, Direction.WEST, false));
                }
            }
            case PILLARS -> {
                for (int lx = 3; lx < 16; lx += 4) {
                    for (int lz = 3; lz < 16; lz += 4) {
                        k.set(lx, F + 1, lz, trim);
                        k.set(lx, ceilY - 1, lz, trim);
                        if (k.rc(lx, lz, 96) < 0.5D) putAir(k, lx - 1, F + 1, lz, RealmKit.candle(1 + k.ri(97, 3), true));
                    }
                }
            }
            case CHURCH -> {
                for (int w = 0; w < 2; w++) {
                    final boolean west = w == 0;
                    for (int s = 0; s < 2; s++) {
                        int i0 = s == 0 ? 2 : 11;
                        for (int d = 0; d < 3; d++) {
                            Block g = GLASS[(i0 + d + w) % GLASS.length];
                            int top = F + 9 - (d == 1 ? 0 : 2);
                            for (int y = F + 3; y <= top; y++) {
                                if (wsolid(k, west, i0 + d, y)) wset(k, west, i0 + d, y, g.defaultBlockState());
                            }
                        }
                    }
                }
                for (int lx : new int[]{3, 5, 7, 9}) {
                    putAir(k, lx, F + 2, 2, RealmKit.candle(3, true));
                    putAir(k, lx, F + 2, 14, RealmKit.candle(2, true));
                }
                for (int lx : new int[]{3, 7}) {
                    putAir(k, lx, F + 2, 6, RealmKit.candle(2, true));
                    putAir(k, lx, F + 2, 10, RealmKit.candle(2, true));
                }
                putAir(k, 13, F + 2, 7, RealmKit.candle(4, true));
                putAir(k, 13, F + 2, 9, RealmKit.candle(4, true));
            }
            case LIBRARY -> {
                for (int y = F + 1; y <= F + 3; y++) {
                    k.set(2, y, 4, ladder(Direction.WEST));
                    k.set(5, y, 10, ladder(Direction.EAST));
                }
                putAir(k, 13, F + 1, 3, RealmKit.slab(Blocks.OAK_SLAB, false));
                putAir(k, 14, F + 1, 3, RealmKit.slab(Blocks.OAK_SLAB, false));
                putAir(k, 13, F + 2, 3, RealmKit.candle(2, true));
                putAir(k, 14, F + 2, 3, RealmKit.st(Blocks.POTTED_DEAD_BUSH));
                putAir(k, 12, F + 1, 3, RealmKit.stairs(Blocks.OAK_STAIRS, Direction.EAST, false));
            }
            case CLASSROOM -> {
                putAir(k, 13, F + 1, 7, RealmKit.slab(Blocks.OAK_SLAB, false));
                putAir(k, 13, F + 1, 8, RealmKit.slab(Blocks.OAK_SLAB, false));
                putAir(k, 13, F + 2, 7, RealmKit.candle(2, true));
                int[][] chalk = {{2, 3}, {3, 3}, {4, 2}, {11, 3}, {12, 2}, {12, 3}};
                for (int[] c : chalk) {
                    if (k.get(15, F + c[1], c[0]).is(Blocks.BLACK_WOOL)) {
                        k.set(15, F + c[1], c[0], Blocks.WHITE_CONCRETE.defaultBlockState());
                    }
                }
                for (int lx : new int[]{4, 7, 10}) {
                    for (int lz : new int[]{3, 5, 10, 12}) {
                        if (k.rc(lx, lz, 98) < 0.35D && !k.get(lx, F + 1, lz + 1).isAir()) {
                            k.set(lx, F + 1, lz + 1, RealmKit.stairs(Blocks.OAK_STAIRS, Direction.EAST, true));
                        }
                    }
                }
            }
            case WAITING -> {
                for (int t = 0; t < 6; t++) {
                    Block c = pick(RUNNERS, hash(cx + t, cz, 150));
                    putAir(k, 4 + k.ri(150 + t * 2, 8), F + 1, 4 + k.ri(151 + t * 2, 8), c.defaultBlockState());
                }
                putAir(k, 7, F + 1, 8, RealmKit.slab(Blocks.OAK_SLAB, false));
                putAir(k, 9, F + 1, 8, RealmKit.slab(Blocks.OAK_SLAB, false));
                for (int lx = 13; lx <= 14; lx++) {
                    k.set(lx, F + 1, 14, RealmKit.st(Blocks.RED_CONCRETE));
                    k.set(lx, F + 2, 14, RealmKit.st(Blocks.SEA_LANTERN));
                }
            }
            case POOL -> {
                for (int y = F + 1; y <= F + 3; y++) {
                    k.set(14, y, 8, RealmKit.axis(Blocks.QUARTZ_PILLAR, Direction.Axis.Y));
                    k.set(13, y, 8, ladder(Direction.WEST));
                }
                for (int lx = 10; lx <= 12; lx++) k.set(lx, F + 3, 8, RealmKit.slab(Blocks.QUARTZ_SLAB, false));
                for (int lz : new int[]{4, 11}) {
                    k.set(2, F + 1, lz, RealmKit.st(Blocks.IRON_BARS));
                    k.set(2, F + 2, lz, RealmKit.st(Blocks.IRON_BARS));
                }
            }
            case FLOODED -> {
                for (int lx = 1; lx < 16; lx++) {
                    for (int lz = 1; lz < 16; lz++) {
                        if (k.rc(lx, lz, 300) < 0.05D && k.get(lx, F, lz).is(Blocks.WATER)) {
                            k.set(lx, F + 1, lz, RealmKit.st(Blocks.LILY_PAD));
                        }
                    }
                }
                for (int t = 0; t < 4; t++) {
                    int lx = 3 + k.ri(310 + t * 2, 11);
                    int lz = 3 + k.ri(311 + t * 2, 11);
                    int h = 1 + k.ri(320 + t, 3);
                    k.fill(lx, F, lz, lx, F + h, lz, pal.pillar());
                }
            }
            case VOID_HALL -> {
                for (int lx = 1; lx < 16; lx++) {
                    for (int lz = 1; lz < 16; lz++) {
                        int d = Math.max(Math.abs(lx - 8), Math.abs(lz - 8));
                        if (d % 3 == 0 && k.get(lx, F, lz).equals(base)) k.set(lx, F, lz, alt);
                    }
                }
                int[] c = {2, 8, 14};
                for (int a : c) {
                    for (int b : c) {
                        if (a != 8 || b != 8) putAir(k, a, F + 1, b, RealmKit.candle(4, true));
                    }
                }
                for (int i = 1; i < 16; i++) {
                    putAir(k, i, F + 1, 8, runner);
                    putAir(k, 8, F + 1, i, runner);
                }
            }
            case WELL -> {
                BlockState beamPost = RealmKit.axis(Blocks.DARK_OAK_LOG, Direction.Axis.Y);
                k.fill(5, F + 1, 8, 5, F + 4, 8, beamPost);
                k.fill(11, F + 1, 8, 11, F + 4, 8, beamPost);
                k.fill(5, F + 4, 8, 11, F + 4, 8, RealmKit.axis(Blocks.DARK_OAK_LOG, Direction.Axis.X));
                k.set(8, F + 3, 8, RealmKit.chain());
                k.set(8, F + 2, 8, RealmKit.chain());
                k.set(8, F + 1, 8, RealmKit.st(Blocks.CAULDRON));
            }
            case DOOR -> {
                for (int lx = 2; lx <= 9; lx++) {
                    for (int lz = 7; lz <= 9; lz++) putAir(k, lx, F + 1, lz, RealmKit.st(Blocks.RED_CARPET));
                }
                for (int lx : new int[]{2, 4, 6, 8}) {
                    putAir(k, lx, F + 1, 6, RealmKit.candle(2, true));
                    putAir(k, lx, F + 1, 10, RealmKit.candle(2, true));
                }
                putAir(k, 9, F + 1, 6, RealmKit.st(Blocks.REDSTONE_TORCH));
                putAir(k, 9, F + 1, 10, RealmKit.st(Blocks.REDSTONE_TORCH));
            }
            case HOME -> {
                k.fill(5, F + 1, 5, 10, F + 1, 10, RealmKit.st(Blocks.RED_CARPET));
                k.fill(7, F + 1, 7, 8, F + 1, 8, RealmKit.st(Blocks.BLACK_CARPET));
                putAir(k, 11, F + 1, 3, RealmKit.slab(Blocks.OAK_SLAB, false));
                putAir(k, 11, F + 2, 3, RealmKit.candle(2, true));
                putAir(k, 10, F + 1, 3, RealmKit.stairs(Blocks.OAK_STAIRS, Direction.EAST, false));
            }
            default -> {
            }
        }

        // ---- 7) el "cuarto equivocado": los muebles cuelgan del techo
        if (wrong && flat) {
            for (int t = 0; t < 8; t++) {
                int lx = 2 + k.ri(110 + t * 2, 13);
                int lz = 2 + k.ri(111 + t * 2, 13);
                Direction dir = Direction.from2DDataValue(k.ri(120 + t, 4));
                putAir(k, lx, ceilY - 1, lz, t % 2 == 0 ? RealmKit.stairs(Blocks.OAK_STAIRS, dir, true)
                        : RealmKit.slab(Blocks.OAK_SLAB, true));
            }
            putAir(k, 8, ceilY - 1, 8, RealmKit.slab(Blocks.OAK_SLAB, true));
            putAir(k, 9, ceilY - 1, 8, RealmKit.slab(Blocks.OAK_SLAB, true));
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
