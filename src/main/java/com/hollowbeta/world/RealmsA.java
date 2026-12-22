package com.hollowbeta.world;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RailBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;

import static com.hollowbeta.world.RealmKit.FLOOR;
import static com.hollowbeta.world.RealmKit.axis;
import static com.hollowbeta.world.RealmKit.candle;
import static com.hollowbeta.world.RealmKit.chain;
import static com.hollowbeta.world.RealmKit.conn;
import static com.hollowbeta.world.RealmKit.lamp;
import static com.hollowbeta.world.RealmKit.lantern;
import static com.hollowbeta.world.RealmKit.slab;
import static com.hollowbeta.world.RealmKit.st;
import static com.hollowbeta.world.RealmKit.stairs;
import static com.hollowbeta.world.RealmKit.trapdoor;

/** Capas 2..9: cibercafe, escuela, supermercado, clinica, catacumbas, cuarto de juegos, antenas, metro. */
public final class RealmsA {

    public static void build(RealmKit k) {
        switch (k.realm) {
            case 2 -> cafe(k);
            case 3 -> school(k);
            case 4 -> market(k);
            case 5 -> clinic(k);
            case 6 -> catacomb(k);
            case 7 -> nursery(k);
            case 8 -> antennas(k);
            case 9 -> metro(k);
            default -> k.foundation(st(Blocks.STONE));
        }
    }

    private static final BlockState AIR = st(Blocks.AIR);

    /** Base comun de las capas de habitaciones. */
    private static void base(RealmKit k, BlockState wall, BlockState fa, BlockState fb, int mode, BlockState ceil, int ceilY, double doors) {
        k.foundation(fa);
        RC.floor(k, fa, fb, mode);
        k.ceiling(ceilY, ceil);
        RC.shell(k, wall, ceilY, doors);
    }

    private static void ceilingLamps(RealmKit k, int ceilY, double lit) {
        for (int lx = 4; lx <= 12; lx += 4) {
            for (int lz = 4; lz <= 12; lz += 4) {
                if ((lx + lz) % 8 == 0 || k.isKey()) k.set(lx, ceilY, lz, lamp(k.rc(lx, lz, 5) < lit));
            }
        }
    }

    // ================================================================== 2 CAFE

    private static void cafe(RealmKit k) {
        int cy = 66;
        base(k, st(Blocks.GRAY_TERRACOTTA), st(Blocks.GRAY_WOOL), st(Blocks.CYAN_WOOL), 0, st(Blocks.SMOOTH_STONE), cy, 0.85D);
        ceilingLamps(k, cy, 0.7D);
        RC.baseboard(k, slab(Blocks.SMOOTH_STONE_SLAB, false), 0.85D);
        RC.cornice(k, Blocks.POLISHED_ANDESITE_STAIRS, cy - 1);
        RC.windowW(k, 11, 3, Blocks.CYAN_STAINED_GLASS_PANE);
        RC.cobweb(k, cy, 10);
        if (k.isKey()) return;
        switch (k.ri(1, 5)) {
            case 0 -> {
                for (int lz = 3; lz <= 11; lz += 4) {
                    for (int lx = 3; lx <= 12; lx += 3) {
                        RC.desk(k, lx, lz, Blocks.OAK_PLANKS, k.rc(lx, lz, 9) < 0.7D ? st(Blocks.SEA_LANTERN) : st(Blocks.BLACK_CONCRETE));
                        RC.chair(k, lx, lz + 1, Direction.SOUTH, Blocks.OAK_STAIRS);
                    }
                }
            }
            case 1 -> {
                for (int lx = 4; lx <= 12; lx += 4) {
                    for (int lz = 2; lz <= 13; lz++) {
                        if (lz != 7 && lz != 8) k.fill(lx, FLOOR + 1, lz, lx, FLOOR + 3, lz, conn(Blocks.IRON_BARS, true, false, true, false));
                    }
                    RC.desk(k, lx - 3, 3, Blocks.SPRUCE_PLANKS, st(Blocks.SEA_LANTERN));
                    RC.desk(k, lx - 3, 11, Blocks.SPRUCE_PLANKS, st(Blocks.BLACK_CONCRETE));
                }
            }
            case 2 -> {
                k.fill(4, FLOOR, 4, 11, FLOOR, 11, st(Blocks.RED_WOOL));
                k.fill(5, FLOOR + 1, 5, 6, FLOOR + 1, 10, stairs(Blocks.SPRUCE_STAIRS, Direction.EAST, false));
                k.fill(9, FLOOR + 1, 5, 10, FLOOR + 1, 10, stairs(Blocks.SPRUCE_STAIRS, Direction.WEST, false));
                k.set(8, FLOOR + 1, 7, slab(Blocks.SPRUCE_SLAB, false));
                k.set(8, FLOOR + 2, 7, candle(4, true));
            }
            case 3 -> {
                for (int lx : new int[]{3, 4, 11, 12}) {
                    for (int lz = 2; lz <= 13; lz++) {
                        if (k.rc(lx, lz, 4) < 0.8D) k.fill(lx, FLOOR + 1, lz, lx, FLOOR + 2 + (lz & 1), lz, st(Blocks.BARREL));
                    }
                }
                for (int lz = 3; lz <= 12; lz += 3) k.fill(7, cy - 4, lz, 8, cy - 1, lz, chain());
            }
            default -> {
                for (int lz = 3; lz <= 12; lz += 2) RC.chair(k, 2, lz, Direction.WEST, Blocks.OAK_STAIRS);
                k.fill(13, FLOOR + 1, 8, 13, FLOOR + 5, 8, st(Blocks.SEA_LANTERN));
                RC.glyph3(k, 6, FLOOR + 1, st(Blocks.RED_CONCRETE));
            }
        }
        RC.stain(k, 60, 2);
    }

    // ================================================================== 3 SCHOOL

    private static void school(RealmKit k) {
        int cy = 66;
        base(k, st(Blocks.WHITE_TERRACOTTA), st(Blocks.LIGHT_GRAY_CONCRETE), st(Blocks.GREEN_TERRACOTTA), 4, st(Blocks.SMOOTH_QUARTZ), cy, 0.85D);
        for (int i = 1; i < 16; i++) { // franja verde pintada en las paredes
            k.set(0, FLOOR + 1, i, st(Blocks.GREEN_TERRACOTTA));
            k.set(0, FLOOR + 2, i, st(Blocks.GREEN_TERRACOTTA));
            k.set(i, FLOOR + 1, 0, st(Blocks.GREEN_TERRACOTTA));
            k.set(i, FLOOR + 2, 0, st(Blocks.GREEN_TERRACOTTA));
        }
        ceilingLamps(k, cy, 0.6D);
        RC.baseboard(k, slab(Blocks.POLISHED_ANDESITE_SLAB, false), 0.85D);
        RC.windowW(k, 3, 4, Blocks.GLASS_PANE);
        RC.cobweb(k, cy, 20);
        if (k.isKey()) return;
        switch (k.ri(2, 5)) {
            case 0 -> {
                k.fill(1, FLOOR + 2, 4, 1, FLOOR + 4, 11, st(Blocks.BLACK_CONCRETE));
                RC.glyph3(k, 6, FLOOR + 2, st(Blocks.WHITE_CONCRETE));
                for (int lx = 4; lx <= 12; lx += 3) {
                    for (int lz = 3; lz <= 12; lz += 3) {
                        if (k.rc(lx, lz, 3) < 0.15D) continue;
                        k.set(lx, FLOOR + 1, lz, slab(Blocks.OAK_SLAB, false));
                        RC.chair(k, lx, lz + 1, Direction.SOUTH, Blocks.OAK_STAIRS);
                    }
                }
            }
            case 1 -> {
                for (int lz = 2; lz <= 13; lz++) {
                    k.fill(2, FLOOR + 1, lz, 2, FLOOR + 3, lz, (lz & 1) == 0 ? st(Blocks.GRAY_CONCRETE) : conn(Blocks.IRON_BARS, false, false, true, true));
                    k.fill(14, FLOOR + 1, lz, 14, FLOOR + 3, lz, (lz & 1) == 0 ? st(Blocks.GRAY_CONCRETE) : conn(Blocks.IRON_BARS, false, false, true, true));
                }
                k.set(3, FLOOR + 1, 9, st(Blocks.RED_CARPET));
            }
            case 2 -> {
                RC.floor(k, st(Blocks.ORANGE_TERRACOTTA), st(Blocks.SPRUCE_PLANKS), 2);
                k.fill(14, FLOOR + 1, 8, 14, FLOOR + 5, 8, st(Blocks.OAK_FENCE));
                k.fill(15, FLOOR + 5, 6, 15, FLOOR + 6, 10, st(Blocks.WHITE_STAINED_GLASS));
                k.set(13, FLOOR + 5, 8, st(Blocks.IRON_BARS));
            }
            case 3 -> {
                for (int h = 0; h < 4; h++) {
                    int w = 6 - h * 2;
                    for (int x = 8 - w / 2; x < 8 + w / 2; x++) {
                        for (int z = 6; z < 10; z++) RC.chair(k, x, z, Direction.from2DDataValue((x + z + h) & 3), Blocks.OAK_STAIRS);
                    }
                    k.fill(8 - w / 2, FLOOR + 1 + h, 6, 7 + w / 2, FLOOR + 1 + h, 9, stairs(Blocks.OAK_STAIRS, Direction.from2DDataValue(h), false));
                }
            }
            default -> { // columpios rotos
                for (int lx = 4; lx <= 12; lx += 4) {
                    k.fill(lx, FLOOR + 1, 2, lx, cy - 1, 2, st(Blocks.OAK_FENCE));
                    k.fill(lx, FLOOR + 1, 13, lx, cy - 1, 13, st(Blocks.OAK_FENCE));
                    k.fill(lx, cy - 1, 2, lx, cy - 1, 13, st(Blocks.OAK_FENCE));
                }
                k.fill(6, cy - 5, 7, 6, cy - 2, 7, chain());
                k.set(6, FLOOR + 3, 7, slab(Blocks.OAK_SLAB, true));
                k.fill(10, cy - 4, 8, 10, cy - 2, 8, chain());
            }
        }
        RC.stain(k, 70, 1);
    }

    // ================================================================== 4 MARKET

    private static void market(RealmKit k) {
        int cy = 67;
        base(k, st(Blocks.WHITE_CONCRETE), st(Blocks.WHITE_TERRACOTTA), st(Blocks.LIME_TERRACOTTA), 0, st(Blocks.LIGHT_GRAY_CONCRETE), cy, 0.92D);
        for (int lx = 2; lx < 15; lx += 4) {
            for (int lz = 2; lz < 15; lz += 4) k.set(lx, cy, lz, lamp(k.rc(lx, lz, 5) < 0.55D));
        }
        RC.baseboard(k, slab(Blocks.SMOOTH_QUARTZ_SLAB, false), 0.92D);
        if (k.isKey()) return;
        switch (k.ri(3, 5)) {
            case 0 -> {
                for (int lx : new int[]{3, 7, 11}) {
                    for (int lz = 2; lz <= 13; lz++) {
                        if (lz == 7 || lz == 8) continue;
                        k.fill(lx, FLOOR + 1, lz, lx, FLOOR + 3, lz, st(Blocks.BOOKSHELF));
                        BlockState goods = switch (k.ri(lx * 31 + lz, 4)) {
                            case 0 -> st(Blocks.RED_WOOL);
                            case 1 -> st(Blocks.YELLOW_WOOL);
                            case 2 -> st(Blocks.ORANGE_WOOL);
                            default -> st(Blocks.WHITE_WOOL);
                        };
                        k.set(lx + 1, FLOOR + 2, lz, goods);
                    }
                }
            }
            case 1 -> {
                for (int lz = 2; lz <= 13; lz += 3) {
                    k.fill(2, FLOOR + 1, lz, 6, FLOOR + 2, lz, st(Blocks.LIGHT_BLUE_STAINED_GLASS));
                    k.fill(2, FLOOR + 1, lz + 1, 6, FLOOR + 1, lz + 1, st(Blocks.SNOW_BLOCK));
                    k.set(4, FLOOR + 1, lz, st(Blocks.SEA_LANTERN));
                }
            }
            case 2 -> {
                for (int lz = 3; lz <= 12; lz += 3) {
                    k.fill(3, FLOOR + 1, lz, 6, FLOOR + 1, lz, st(Blocks.BLACK_CONCRETE));
                    k.set(3, FLOOR + 2, lz, lamp(true));
                    k.set(2, FLOOR + 1, lz, stairs(Blocks.SMOOTH_QUARTZ_STAIRS, Direction.WEST, false));
                }
                k.fill(12, FLOOR + 1, 3, 13, FLOOR + 2, 4, st(Blocks.OAK_PLANKS));
                k.fill(11, FLOOR + 1, 10, 13, FLOOR + 3, 12, st(Blocks.BARREL));
            }
            case 3 -> {
                for (int i = 0; i < 6; i++) {
                    int lx = 2 + k.ri(300 + i, 11);
                    int lz = 2 + k.ri(310 + i, 11);
                    k.set(lx, FLOOR, lz, st(Blocks.WATER));
                    k.set(lx + 1, FLOOR, lz, st(Blocks.WATER));
                }
                for (int lx = 4; lx <= 12; lx += 8) k.fill(lx, FLOOR + 1, 4, lx + 1, FLOOR + 2, 5, st(Blocks.OAK_PLANKS));
            }
            default -> { // el pasillo 9
                RC.glyph3(k, 6, FLOOR + 1, st(Blocks.RED_CONCRETE));
                for (int lx = 5; lx <= 12; lx += 7) {
                    k.fill(lx, FLOOR + 1, 2, lx, FLOOR + 4, 13, st(Blocks.BOOKSHELF));
                    k.fill(lx, FLOOR + 1, 7, lx, FLOOR + 3, 8, AIR);
                }
                k.fill(8, cy - 1, 2, 8, cy - 1, 13, st(Blocks.IRON_BARS));
            }
        }
    }

    // ================================================================== 5 CLINIC

    private static void clinic(RealmKit k) {
        int cy = 66;
        base(k, st(Blocks.WHITE_CONCRETE), st(Blocks.LIGHT_GRAY_CONCRETE), st(Blocks.LIME_TERRACOTTA), 1, st(Blocks.WHITE_CONCRETE), cy, 0.8D);
        for (int i = 1; i < 16; i++) { // friso verde palido
            k.set(0, FLOOR + 3, i, st(Blocks.LIME_TERRACOTTA));
            k.set(i, FLOOR + 3, 0, st(Blocks.LIME_TERRACOTTA));
        }
        ceilingLamps(k, cy, 0.5D);
        RC.baseboard(k, slab(Blocks.SMOOTH_QUARTZ_SLAB, false), 0.8D);
        RC.hanging(k, cy, 1, 0.0D, false);
        RC.cobweb(k, cy, 30);
        if (k.isKey()) return;
        switch (k.ri(4, 5)) {
            case 0 -> {
                for (int lz = 3; lz <= 12; lz += 3) {
                    k.fill(3, FLOOR + 1, lz, 4, FLOOR + 1, lz, st(Blocks.WHITE_WOOL));
                    k.set(5, FLOOR + 1, lz, st(Blocks.RED_WOOL));
                    k.fill(2, FLOOR + 1, lz + 1, 6, FLOOR + 3, lz + 1, conn(Blocks.WHITE_STAINED_GLASS_PANE, false, true, false, true));
                }
            }
            case 1 -> {
                k.fill(6, FLOOR + 1, 6, 9, FLOOR + 1, 9, st(Blocks.IRON_BLOCK));
                k.fill(7, FLOOR + 2, 7, 8, FLOOR + 2, 8, st(Blocks.LIGHT_BLUE_CARPET));
                k.set(7, FLOOR + 2, 7, st(Blocks.RED_CARPET));
                k.fill(6, cy - 1, 6, 9, cy - 1, 9, st(Blocks.SEA_LANTERN));
                k.set(3, FLOOR + 1, 3, st(Blocks.CAULDRON));
            }
            case 2 -> {
                for (int lz = 3; lz <= 12; lz += 3) {
                    k.set(4, FLOOR + 1, lz, stairs(Blocks.QUARTZ_STAIRS, Direction.WEST, false));
                    k.set(4, FLOOR + 2, lz, trapdoor(Blocks.IRON_TRAPDOOR, Direction.EAST, true, false));
                    k.set(12, FLOOR + 1, lz + (lz & 1), stairs(Blocks.QUARTZ_STAIRS, Direction.EAST, false));
                }
            }
            case 3 -> {
                for (int lx = 3; lx <= 12; lx += 3) {
                    k.fill(lx, FLOOR + 1, 3, lx, FLOOR + 1, 4, st(Blocks.WHITE_WOOL));
                    k.fill(lx, FLOOR + 1, 11, lx, FLOOR + 1, 12, st(Blocks.WHITE_WOOL));
                    k.set(lx, FLOOR + 2, 4, st(Blocks.WHITE_CARPET));
                }
                RC.stain(k, 80, 5);
            }
            default -> {
                k.fill(13, FLOOR + 1, 4, 14, FLOOR + 3, 11, st(Blocks.IRON_BARS));
                k.fill(14, FLOOR + 1, 5, 14, FLOOR + 3, 10, AIR);
                k.set(14, FLOOR + 1, 7, st(Blocks.WHITE_WOOL));
                RC.glyph3(k, 5, FLOOR + 1, st(Blocks.RED_CONCRETE));
            }
        }
        RC.stain(k, 90, 1);
    }

    // ================================================================== 6 CATACOMB

    private static BlockState brick(RealmKit k, int lx, int lz, int y) {
        double r = k.rc(lx + y * 3, lz, 12);
        return r < 0.5D ? st(Blocks.STONE_BRICKS) : r < 0.75D ? st(Blocks.MOSSY_STONE_BRICKS) : r < 0.92D ? st(Blocks.CRACKED_STONE_BRICKS) : st(Blocks.DEEPSLATE_BRICKS);
    }

    private static void catacomb(RealmKit k) {
        int cy = 67;
        base(k, st(Blocks.STONE_BRICKS), st(Blocks.DEEPSLATE_TILES), st(Blocks.COBBLED_DEEPSLATE), 1, st(Blocks.STONE_BRICKS), cy, 0.82D);
        for (int i = 0; i < 16; i++) { // muros con piedra variada
            for (int y = FLOOR + 1; y < cy; y++) {
                if (!k.get(0, y, i).isAir()) k.set(0, y, i, brick(k, 0, i, y));
                if (!k.get(i, y, 0).isAir()) k.set(i, y, 0, brick(k, i, 0, y));
            }
        }
        for (int lx = 3; lx < 16; lx += 4) { // arcos
            k.set(lx, cy - 1, 2, stairs(Blocks.STONE_BRICK_STAIRS, Direction.NORTH, true));
        }
        RC.cornice(k, Blocks.STONE_BRICK_STAIRS, cy - 1);
        RC.cobweb(k, cy, 40);
        if (k.r(2) < 0.6D) { // ossuario: paredes de huesos
            for (int lz = 2; lz < 15; lz++) {
                for (int y = FLOOR + 1; y <= FLOOR + 4; y++) {
                    k.set(1, y, lz, ((lz + y) & 1) == 0 ? st(Blocks.BONE_BLOCK) : st(Blocks.STONE_BRICK_SLAB));
                }
            }
        }
        if (k.isKey()) return;
        switch (k.ri(5, 5)) {
            case 0 -> {
                k.fill(5, FLOOR + 1, 5, 10, FLOOR + 1, 10, st(Blocks.POLISHED_DEEPSLATE));
                k.fill(7, FLOOR + 2, 5, 8, FLOOR + 2, 10, st(Blocks.OBSIDIAN));
                k.fill(12, FLOOR + 1, 8, 12, FLOOR + 7, 8, st(Blocks.DARK_OAK_LOG));
                k.fill(12, FLOOR + 3, 6, 12, FLOOR + 3, 10, axis(Blocks.DARK_OAK_LOG, Direction.Axis.Z));
                for (int lz : new int[]{5, 10}) k.set(6, FLOOR + 2, lz, candle(4, true));
            }
            case 1 -> {
                for (int lz = 3; lz <= 12; lz += 5) {
                    k.fill(3, FLOOR + 1, lz, 8, FLOOR + 1, lz + 1, st(Blocks.STONE_BRICKS));
                    k.fill(3, FLOOR + 2, lz, 8, FLOOR + 2, lz + 1, slab(Blocks.STONE_BRICK_SLAB, false));
                    k.set(2, FLOOR + 1, lz, candle(2, true));
                }
            }
            case 2 -> {
                k.fill(2, FLOOR, 2, 13, FLOOR, 13, st(Blocks.WATER));
                k.fill(2, FLOOR - 1, 2, 13, FLOOR - 1, 13, st(Blocks.MOSSY_COBBLESTONE));
                for (int lx = 4; lx <= 12; lx += 4) k.fill(lx, FLOOR + 1, 4, lx, cy - 1, 4, st(Blocks.STONE_BRICK_WALL));
            }
            case 3 -> {
                for (int i = 0; i < 9; i++) {
                    int lx = 2 + k.ri(400 + i, 12);
                    int lz = 2 + k.ri(420 + i, 12);
                    k.fill(lx, cy - 1 - k.ri(440 + i, 3), lz, lx, cy - 1, lz, st(Blocks.HANGING_ROOTS));
                }
                k.fill(6, FLOOR + 1, 6, 9, FLOOR + 1, 9, st(Blocks.ROOTED_DIRT));
            }
            default -> {
                for (int lx = 4; lx <= 12; lx += 4) {
                    for (int lz = 4; lz <= 12; lz += 4) {
                        k.fill(lx, FLOOR + 1, lz, lx, cy - 1, lz, st(Blocks.STONE_BRICK_WALL));
                        k.set(lx, FLOOR + 1, lz, st(Blocks.STONE_BRICKS));
                        if (k.rc(lx, lz, 8) < 0.5D) k.set(lx + 1, FLOOR + 1, lz, candle(3, true));
                    }
                }
            }
        }
    }

    // ================================================================== 7 NURSERY

    private static void nursery(RealmKit k) {
        int cy = 72;
        BlockState[] cols = {st(Blocks.PINK_WOOL), st(Blocks.YELLOW_WOOL), st(Blocks.LIGHT_BLUE_WOOL), st(Blocks.LIME_WOOL), st(Blocks.MAGENTA_WOOL), st(Blocks.ORANGE_WOOL)};
        BlockState fa = cols[Math.floorMod(Math.floorDiv(k.cx, 2) + Math.floorDiv(k.cz, 2), cols.length)];
        BlockState fb = st(Blocks.WHITE_WOOL);
        base(k, st(Blocks.PINK_WOOL), fa, fb, 4, st(Blocks.WHITE_WOOL), cy, 0.9D);
        for (int i = 0; i < 16; i++) { // papel tapiz de rayas
            for (int y = FLOOR + 1; y < cy; y++) {
                BlockState w = (((k.z0 + i) / 2) & 1) == 0 ? st(Blocks.PINK_WOOL) : st(Blocks.YELLOW_WOOL);
                BlockState n = (((k.x0 + i) / 2) & 1) == 0 ? st(Blocks.PINK_WOOL) : st(Blocks.YELLOW_WOOL);
                if (!k.get(0, y, i).isAir()) k.set(0, y, i, w);
                if (!k.get(i, y, 0).isAir()) k.set(i, y, 0, n);
            }
        }
        for (int lx = 4; lx <= 12; lx += 8) {
            for (int lz = 4; lz <= 12; lz += 8) k.set(lx, cy, lz, lamp(true));
        }
        RC.baseboard(k, slab(Blocks.BIRCH_SLAB, false), 0.9D);
        if (k.isKey()) return;
        switch (k.ri(6, 5)) {
            case 0 -> { // cuna gigante
                k.ring(3, FLOOR + 1, 3, 12, FLOOR + 5, 12, st(Blocks.SPRUCE_FENCE));
                k.fill(4, FLOOR + 1, 4, 11, FLOOR + 1, 11, st(Blocks.WHITE_WOOL));
                k.set(8, FLOOR + 2, 8, st(Blocks.RED_WOOL));
            }
            case 1 -> { // cubos de letras
                BlockState[] w = {st(Blocks.RED_CONCRETE), st(Blocks.BLUE_CONCRETE), st(Blocks.YELLOW_CONCRETE)};
                for (int i = 0; i < 3; i++) k.fill(3 + i * 4, FLOOR + 1, 4 + (i & 1) * 5, 5 + i * 4, FLOOR + 3, 6 + (i & 1) * 5, w[i]);
                k.fill(7, FLOOR + 4, 6, 9, FLOOR + 6, 8, w[0]);
            }
            case 2 -> { // tren de juguete
                for (int lx = 3; lx <= 12; lx++) {
                    k.set(lx, FLOOR + 1, 3, st(Blocks.RAIL));
                    k.set(lx, FLOOR + 1, 12, st(Blocks.RAIL));
                }
                for (int lz = 4; lz <= 11; lz++) {
                    k.set(3, FLOOR + 1, lz, st(Blocks.RAIL));
                    k.set(12, FLOOR + 1, lz, st(Blocks.RAIL));
                }
                k.fill(6, FLOOR + 1, 3, 8, FLOOR + 2, 3, st(Blocks.RED_CONCRETE));
            }
            case 3 -> { // caja de musica y bailarina
                k.fill(6, FLOOR + 1, 6, 9, FLOOR + 3, 9, st(Blocks.PURPLE_WOOL));
                k.set(7, FLOOR + 4, 7, st(Blocks.NOTE_BLOCK));
                k.fill(7, FLOOR + 5, 7, 7, FLOOR + 7, 7, st(Blocks.WHITE_CANDLE));
                k.fill(7, cy - 6, 7, 7, cy - 1, 7, chain());
            }
            default -> { // el cuarto de los ojos pintados
                for (int lz = 3; lz <= 12; lz += 3) {
                    k.set(1, FLOOR + 3, lz, st(Blocks.WHITE_CONCRETE));
                    k.set(1, FLOOR + 3, lz + 1, st(Blocks.WHITE_CONCRETE));
                    k.set(1, FLOOR + 2, lz, st(Blocks.BLACK_CONCRETE));
                }
                RC.glyph3(k, 6, FLOOR + 1, st(Blocks.RED_CONCRETE));
            }
        }
        RC.stain(k, 95, 1);
    }

    // ================================================================== 8 ANTENNAS

    private static void antennas(RealmKit k) {
        k.foundation(st(Blocks.COARSE_DIRT));
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                double r = k.rc(lx, lz, 3);
                if (r < 0.22D) k.set(lx, RealmKit.FLOOR, lz, st(Blocks.GRAVEL));
                else if (r < 0.34D) k.set(lx, RealmKit.FLOOR, lz, st(Blocks.PODZOL));
                else if (r < 0.40D) k.set(lx, RealmKit.FLOOR + 1, lz, st(Blocks.DEAD_BUSH));
            }
        }
        RC.scatter(k, 40, 11, 0.55D, (kk, lx, lz, r) -> { // torres
            for (int y = 1; y <= 28; y++) {
                BlockState b = conn(Blocks.IRON_BARS, false, false, false, false);
                kk.set(lx, FLOOR + y, lz, b);
                kk.set(lx + 2, FLOOR + y, lz, b);
                kk.set(lx, FLOOR + y, lz + 2, b);
                kk.set(lx + 2, FLOOR + y, lz + 2, b);
                if (y % 7 == 0) kk.fill(lx, FLOOR + y, lz, lx + 2, FLOOR + y, lz + 2, st(Blocks.IRON_BLOCK));
            }
            kk.set(lx + 1, FLOOR + 29, lz + 1, lamp(true));
            kk.set(lx + 1, FLOOR + 30, lz + 1, st(Blocks.IRON_BARS));
            kk.ring(lx - 3, FLOOR + 1, lz - 3, lx + 5, FLOOR + 1, lz + 5, st(Blocks.NETHER_BRICK_FENCE));
            kk.air(lx + 1, FLOOR + 1, lz - 3, lx + 1, FLOOR + 1, lz - 3);
        });
        RC.scatter(k, 24, 21, 0.28D, (kk, lx, lz, r) -> { // casetas
            kk.fill(lx, FLOOR + 1, lz, lx + 4, FLOOR + 3, lz + 3, st(Blocks.GRAY_CONCRETE));
            kk.air(lx + 1, FLOOR + 1, lz + 1, lx + 3, FLOOR + 2, lz + 2);
            kk.air(lx + 2, FLOOR + 1, lz + 3, lx + 2, FLOOR + 2, lz + 3);
            kk.set(lx + 2, FLOOR + 3, lz + 1, st(Blocks.SMOOTH_STONE_SLAB));
            kk.set(lx + 1, FLOOR + 1, lz + 1, st(Blocks.SEA_LANTERN));
            kk.fill(lx + 3, FLOOR + 4, lz, lx + 3, FLOOR + 7, lz, conn(Blocks.IRON_BARS, false, false, false, false));
        });
        RC.scatter(k, 18, 31, 0.4D, (kk, lx, lz, r) -> { // arboles muertos
            int h = 4 + (int) (r * 4);
            kk.fill(lx, FLOOR + 1, lz, lx, FLOOR + h, lz, st(Blocks.DARK_OAK_LOG));
            kk.fill(lx + 1, FLOOR + h - 1, lz, lx + 2, FLOOR + h - 1, lz, axis(Blocks.DARK_OAK_LOG, Direction.Axis.X));
            kk.fill(lx - 2, FLOOR + h - 2, lz, lx - 1, FLOOR + h - 2, lz, axis(Blocks.DARK_OAK_LOG, Direction.Axis.X));
        });
        RC.scatter(k, 30, 41, 0.3D, (kk, lx, lz, r) -> { // bunker
            kk.fill(lx, FLOOR + 1, lz, lx + 6, FLOOR + 2, lz + 6, st(Blocks.STONE_BRICKS));
            kk.air(lx + 1, FLOOR + 1, lz + 1, lx + 5, FLOOR + 1, lz + 5);
            kk.ironDoor(lx + 3, FLOOR + 1, lz + 6);
            kk.set(lx + 3, FLOOR + 3, lz + 3, st(Blocks.REDSTONE_LAMP));
        });
    }

    // ================================================================== 9 METRO

    private static void metro(RealmKit k) {
        int cy = 67;
        base(k, st(Blocks.WHITE_TERRACOTTA), st(Blocks.LIGHT_GRAY_CONCRETE), st(Blocks.ORANGE_TERRACOTTA), 1, st(Blocks.SMOOTH_STONE), cy, 0.9D);
        for (int i = 1; i < 16; i++) { // azulejos de dos colores en la pared
            for (int y = FLOOR + 1; y <= FLOOR + 2; y++) {
                if (!k.get(0, y, i).isAir()) k.set(0, y, i, st(Blocks.ORANGE_TERRACOTTA));
                if (!k.get(i, y, 0).isAir()) k.set(i, y, 0, st(Blocks.ORANGE_TERRACOTTA));
            }
        }
        for (int lx = 4; lx <= 12; lx += 8) {
            for (int lz = 4; lz <= 12; lz += 4) k.set(lx, cy, lz, lamp(k.rc(lx, lz, 5) < 0.6D));
        }
        RC.cobweb(k, cy, 50);
        if (k.isKey()) return;
        switch (k.ri(7, 5)) {
            case 0 -> { // anden
                k.fill(1, FLOOR, 5, 15, FLOOR, 5, st(Blocks.YELLOW_CONCRETE));
                for (int lx = 3; lx <= 13; lx += 5) {
                    k.fill(lx, FLOOR + 1, 3, lx + 1, FLOOR + 1, 3, stairs(Blocks.OAK_STAIRS, Direction.NORTH, false));
                }
                for (int lx = 3; lx <= 13; lx += 5) k.fill(lx, FLOOR + 1, 11, lx, cy - 1, 11, st(Blocks.WHITE_CONCRETE));
            }
            case 1 -> { // via
                k.fill(0, FLOOR, 5, 15, FLOOR, 10, st(Blocks.GRAVEL));
                BlockState rail = st(Blocks.RAIL).setValue(RailBlock.SHAPE, RailShape.EAST_WEST);
                for (int lx = 0; lx < 16; lx++) {
                    k.set(lx, FLOOR + 1, 6, rail);
                    k.set(lx, FLOOR + 1, 9, rail);
                }
                k.set(7, FLOOR + 1, 7, candle(1, true));
            }
            case 2 -> { // vagon abandonado
                k.fill(0, FLOOR + 1, 4, 15, FLOOR + 4, 11, st(Blocks.ORANGE_CONCRETE));
                k.air(0, FLOOR + 1, 5, 15, FLOOR + 3, 10);
                k.air(6, FLOOR + 1, 4, 9, FLOOR + 3, 4);
                k.air(6, FLOOR + 1, 11, 9, FLOOR + 3, 11);
                for (int lx = 2; lx <= 13; lx += 3) {
                    k.fill(lx, FLOOR + 2, 4, lx + 1, FLOOR + 3, 4, st(Blocks.LIGHT_BLUE_STAINED_GLASS));
                    k.fill(lx, FLOOR + 2, 11, lx + 1, FLOOR + 3, 11, st(Blocks.LIGHT_BLUE_STAINED_GLASS));
                    k.set(lx, FLOOR + 1, 5, stairs(Blocks.SPRUCE_STAIRS, Direction.SOUTH, false));
                    k.set(lx, FLOOR + 1, 10, stairs(Blocks.SPRUCE_STAIRS, Direction.NORTH, false));
                }
                k.set(8, FLOOR + 3, 7, lantern(false));
            }
            case 3 -> { // escaleras a ninguna parte
                for (int i = 0; i < 6; i++) {
                    k.fill(3 + i, FLOOR + 1 + i, 4, 3 + i, FLOOR + 1 + i, 9, stairs(Blocks.STONE_BRICK_STAIRS, Direction.EAST, false));
                    k.fill(3 + i, FLOOR + i, 4, 3 + i, FLOOR + i, 9, st(Blocks.STONE_BRICKS));
                }
            }
            default -> { // barreras y cartelera
                for (int lz = 4; lz <= 11; lz += 3) k.fill(6, FLOOR + 1, lz, 6, FLOOR + 2, lz, conn(Blocks.IRON_BARS, true, false, true, false));
                k.fill(1, FLOOR + 2, 4, 1, FLOOR + 4, 11, st(Blocks.BLACK_CONCRETE));
                RC.glyph3(k, 6, FLOOR + 2, st(Blocks.WHITE_CONCRETE));
            }
        }
    }

    private RealmsA() {}
}
