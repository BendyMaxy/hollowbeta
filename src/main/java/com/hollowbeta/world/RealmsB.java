package com.hollowbeta.world;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import static com.hollowbeta.world.RealmKit.FLOOR;
import static com.hollowbeta.world.RealmKit.axis;
import static com.hollowbeta.world.RealmKit.candle;
import static com.hollowbeta.world.RealmKit.chain;
import static com.hollowbeta.world.RealmKit.conn;
import static com.hollowbeta.world.RealmKit.lamp;
import static com.hollowbeta.world.RealmKit.slab;
import static com.hollowbeta.world.RealmKit.st;
import static com.hollowbeta.world.RealmKit.stairs;

/** Capas 10..16: motel, feria, laboratorio, cementerio, vientre, catedral invertida, el origen. */
public final class RealmsB {

    public static void build(RealmKit k) {
        switch (k.realm) {
            case 10 -> motel(k);
            case 11 -> fair(k);
            case 12 -> lab(k);
            case 13 -> graveyard(k);
            case 14 -> womb(k);
            case 15 -> cathedral(k);
            case 16 -> source(k);
            default -> k.foundation(st(Blocks.STONE));
        }
    }

    private static final BlockState AIR = st(Blocks.AIR);

    private static void base(RealmKit k, BlockState wall, BlockState fa, BlockState fb, int mode, BlockState ceil, int ceilY, double doors) {
        k.foundation(fa);
        RC.floor(k, fa, fb, mode);
        k.ceiling(ceilY, ceil);
        RC.shell(k, wall, ceilY, doors);
    }

    // ================================================================== 10 MOTEL

    private static void motel(RealmKit k) {
        int cy = 65;
        base(k, st(Blocks.PURPLE_TERRACOTTA), st(Blocks.RED_WOOL), st(Blocks.BLACK_WOOL), 3, st(Blocks.BLACK_CONCRETE), cy, 0.88D);
        for (int i = 1; i < 16; i++) { // tira de neon a media pared
            if (!k.get(0, FLOOR + 3, i).isAir()) k.set(0, FLOOR + 3, i, i % 3 == 0 ? lamp(true) : st(Blocks.MAGENTA_STAINED_GLASS));
            if (!k.get(i, FLOOR + 3, 0).isAir()) k.set(i, FLOOR + 3, 0, i % 3 == 0 ? lamp(true) : st(Blocks.MAGENTA_STAINED_GLASS));
        }
        RC.baseboard(k, slab(Blocks.DARK_OAK_SLAB, false), 0.88D);
        RC.cornice(k, Blocks.DARK_OAK_STAIRS, cy - 1);
        RC.hanging(k, cy, 1, 0.8D, false);
        RC.cobweb(k, cy, 60);
        if (k.isKey()) return;
        switch (k.ri(8, 5)) {
            case 0 -> { // habitacion: cama, mesilla, tele
                k.fill(3, FLOOR + 1, 4, 5, FLOOR + 1, 9, st(Blocks.RED_WOOL));
                k.fill(3, FLOOR + 1, 4, 5, FLOOR + 2, 4, st(Blocks.WHITE_WOOL));
                k.set(6, FLOOR + 1, 4, st(Blocks.DARK_OAK_PLANKS));
                k.set(6, FLOOR + 2, 4, candle(2, true));
                k.fill(13, FLOOR + 1, 6, 13, FLOOR + 1, 9, st(Blocks.DARK_OAK_PLANKS));
                k.fill(13, FLOOR + 2, 7, 13, FLOOR + 3, 8, st(Blocks.BLACK_CONCRETE));
                k.set(13, FLOOR + 2, 7, st(Blocks.SEA_LANTERN));
            }
            case 1 -> { // bano
                k.fill(2, FLOOR, 2, 15, FLOOR, 15, st(Blocks.WHITE_TERRACOTTA));
                k.fill(3, FLOOR + 1, 3, 7, FLOOR + 1, 4, st(Blocks.QUARTZ_BLOCK));
                k.fill(4, FLOOR + 1, 3, 6, FLOOR + 1, 3, st(Blocks.WATER));
                k.fill(11, FLOOR + 1, 3, 11, FLOOR + 2, 3, st(Blocks.QUARTZ_BLOCK));
                k.fill(9, FLOOR + 2, 1, 13, FLOOR + 3, 1, st(Blocks.GLASS));
            }
            case 2 -> { // piscina vacia con escalerilla
                k.fill(3, FLOOR - 1, 3, 12, FLOOR, 12, AIR);
                k.fill(3, FLOOR - 2, 3, 12, FLOOR - 2, 12, st(Blocks.LIGHT_BLUE_TERRACOTTA));
                k.fill(3, FLOOR - 1, 3, 12, FLOOR - 1, 3, st(Blocks.LIGHT_BLUE_TERRACOTTA));
                k.fill(12, FLOOR + 1, 4, 12, FLOOR + 2, 4, conn(Blocks.IRON_BARS, false, false, false, false));
                k.set(8, FLOOR - 1, 8, st(Blocks.RED_CARPET));
            }
            case 3 -> { // habitacion 33: todo al reves, pegado al techo
                k.fill(3, cy - 1, 4, 5, cy - 1, 9, st(Blocks.RED_WOOL));
                k.fill(3, cy - 2, 4, 5, cy - 2, 4, st(Blocks.WHITE_WOOL));
                k.fill(12, cy - 1, 6, 12, cy - 3, 9, st(Blocks.DARK_OAK_PLANKS));
                k.set(8, cy - 1, 8, stairs(Blocks.DARK_OAK_STAIRS, Direction.NORTH, true));
                k.set(8, FLOOR + 1, 8, st(Blocks.LIGHT_GRAY_CARPET));
                RC.glyph3(k, 5, FLOOR + 1, st(Blocks.RED_CONCRETE));
                RC.glyph3(k, 9, FLOOR + 1, st(Blocks.RED_CONCRETE));
            }
            default -> { // puertas numeradas
                for (int lz = 3; lz <= 12; lz += 4) {
                    k.fill(1, FLOOR + 1, lz - 1, 1, FLOOR + 4, lz + 1, st(Blocks.DARK_OAK_PLANKS));
                    k.ironDoor(1, FLOOR + 1, lz);
                    k.set(1, FLOOR + 4, lz, lamp(true));
                }
            }
        }
        RC.stain(k, 100, 1);
    }

    // ================================================================== 11 FAIR

    private static void fair(RealmKit k) {
        k.foundation(st(Blocks.GRASS_BLOCK));
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int x = k.x0 + lx;
                int z = k.z0 + lz;
                if (Math.floorMod(x, 24) < 3 || Math.floorMod(z, 24) < 3) k.set(lx, FLOOR, lz, st(Blocks.DIRT_PATH));
                else if (k.rc(lx, lz, 3) < 0.05D) k.set(lx, FLOOR + 1, lz, st(Blocks.RED_CARPET));
            }
        }
        BlockState[] c = {st(Blocks.RED_WOOL), st(Blocks.WHITE_WOOL), st(Blocks.YELLOW_WOOL), st(Blocks.BLUE_WOOL)};
        RC.scatter(k, 44, 11, 0.5D, (kk, lx, lz, r) -> { // carrusel
            for (int dx = -5; dx <= 5; dx++) {
                for (int dz = -5; dz <= 5; dz++) {
                    int d = dx * dx + dz * dz;
                    if (d <= 25) kk.set(lx + dx, FLOOR + 1, lz + dz, c[Math.floorMod(dx + dz, 4)]);
                    if (d >= 16 && d <= 25 && ((dx + dz) & 1) == 0) kk.fill(lx + dx, FLOOR + 2, lz + dz, lx + dx, FLOOR + 3, lz + dz, st(Blocks.OAK_FENCE));
                }
            }
            kk.fill(lx, FLOOR + 2, lz, lx, FLOOR + 7, lz, st(Blocks.GOLD_BLOCK));
            for (int dx = -5; dx <= 5; dx++) {
                for (int dz = -5; dz <= 5; dz++) {
                    if (dx * dx + dz * dz <= 25) kk.set(lx + dx, FLOOR + 8, lz + dz, c[Math.floorMod(dx - dz, 4)]);
                }
            }
            kk.set(lx, FLOOR + 9, lz, st(Blocks.RED_WOOL));
        });
        RC.scatter(k, 56, 21, 0.32D, (kk, lx, lz, r) -> { // noria
            for (int a = 0; a < 40; a++) {
                double t = a * Math.PI / 20.0D;
                int dx = (int) Math.round(Math.cos(t) * 8);
                int dy = (int) Math.round(Math.sin(t) * 8);
                kk.set(lx + dx, FLOOR + 10 + dy, lz, conn(Blocks.IRON_BARS, false, false, false, false));
                if (a % 5 == 0) kk.set(lx + dx, FLOOR + 9 + dy, lz, c[(a / 5) & 3]);
            }
            kk.fill(lx - 6, FLOOR + 1, lz, lx, FLOOR + 10, lz, conn(Blocks.IRON_BARS, false, false, false, false));
            kk.fill(lx + 6, FLOOR + 1, lz, lx, FLOOR + 10, lz, conn(Blocks.IRON_BARS, false, false, false, false));
        });
        RC.scatter(k, 26, 31, 0.4D, (kk, lx, lz, r) -> { // carpas a rayas
            for (int dx = -3; dx <= 3; dx++) {
                for (int dz = -3; dz <= 3; dz++) {
                    int h = 5 - Math.max(Math.abs(dx), Math.abs(dz));
                    if (h <= 0) continue;
                    kk.set(lx + dx, FLOOR + 1 + h, lz + dz, (dx + dz) % 2 == 0 ? st(Blocks.RED_WOOL) : st(Blocks.WHITE_WOOL));
                }
            }
            for (int h = 1; h <= 3; h++) {
                kk.set(lx - 3, FLOOR + h, lz - 3, st(Blocks.OAK_FENCE));
                kk.set(lx + 3, FLOOR + h, lz - 3, st(Blocks.OAK_FENCE));
                kk.set(lx - 3, FLOOR + h, lz + 3, st(Blocks.OAK_FENCE));
                kk.set(lx + 3, FLOOR + h, lz + 3, st(Blocks.OAK_FENCE));
            }
        });
        RC.scatter(k, 14, 41, 0.45D, (kk, lx, lz, r) -> { // globos
            int h = 5 + (int) (r * 8);
            kk.fill(lx, FLOOR + 1, lz, lx, FLOOR + h, lz, chain());
            kk.set(lx, FLOOR + h + 1, lz, c[(int) (r * 4) & 3]);
            kk.set(lx, FLOOR + h + 2, lz, c[(int) (r * 4) & 3]);
        });
        RC.scatter(k, 50, 51, 0.25D, (kk, lx, lz, r) -> { // payaso
            kk.fill(lx, FLOOR + 1, lz, lx + 1, FLOOR + 3, lz, st(Blocks.WHITE_WOOL));
            kk.fill(lx - 1, FLOOR + 3, lz, lx + 2, FLOOR + 4, lz, st(Blocks.RED_WOOL));
            kk.fill(lx, FLOOR + 5, lz, lx + 1, FLOOR + 6, lz, st(Blocks.WHITE_TERRACOTTA));
            kk.set(lx, FLOOR + 5, lz - 1, st(Blocks.RED_CONCRETE));
            kk.set(lx - 1, FLOOR + 6, lz, st(Blocks.ORANGE_WOOL));
            kk.set(lx + 2, FLOOR + 6, lz, st(Blocks.ORANGE_WOOL));
            kk.set(lx, FLOOR + 6, lz - 1, st(Blocks.BLACK_CONCRETE));
            kk.set(lx + 1, FLOOR + 6, lz - 1, st(Blocks.BLACK_CONCRETE));
        });
    }

    // ================================================================== 12 LAB

    private static void lab(RealmKit k) {
        int cy = 66;
        base(k, st(Blocks.WHITE_CONCRETE), st(Blocks.LIGHT_GRAY_CONCRETE), st(Blocks.LIGHT_BLUE_CONCRETE), 0, st(Blocks.WHITE_CONCRETE), cy, 0.82D);
        for (int i = 1; i < 16; i++) {
            k.set(0, FLOOR + 1, i, st(Blocks.LIGHT_BLUE_CONCRETE));
            k.set(i, FLOOR + 1, 0, st(Blocks.LIGHT_BLUE_CONCRETE));
        }
        for (int lx = 4; lx <= 12; lx += 4) {
            for (int lz = 4; lz <= 12; lz += 8) k.set(lx, cy, lz, st(Blocks.SEA_LANTERN));
        }
        RC.baseboard(k, slab(Blocks.SMOOTH_QUARTZ_SLAB, false), 0.82D);
        for (int lx = 3; lx <= 13; lx += 5) k.fill(lx, cy - 1, 1, lx, cy - 1, 14, chain());
        if (k.isKey()) return;
        switch (k.ri(9, 5)) {
            case 0 -> { // servidores
                for (int lx : new int[]{3, 6, 9, 12}) {
                    for (int lz = 2; lz <= 13; lz++) {
                        if (lz == 7 || lz == 8) continue;
                        k.fill(lx, FLOOR + 1, lz, lx, FLOOR + 3, lz, (lz & 1) == 0 ? st(Blocks.IRON_BLOCK) : (k.rc(lx, lz, 2) < 0.8D ? lamp(true) : st(Blocks.BLACK_CONCRETE)));
                    }
                }
            }
            case 1 -> { // tanques
                for (int lx = 4; lx <= 11; lx += 7) {
                    for (int lz = 4; lz <= 11; lz += 7) {
                        k.ring(lx - 1, FLOOR + 1, lz - 1, lx + 1, FLOOR + 5, lz + 1, st(Blocks.LIME_STAINED_GLASS));
                        k.fill(lx, FLOOR + 1, lz, lx, FLOOR + 4, lz, st(Blocks.WATER));
                        k.fill(lx - 1, FLOOR + 6, lz - 1, lx + 1, FLOOR + 6, lz + 1, st(Blocks.IRON_BLOCK));
                        k.set(lx, FLOOR + 2, lz, st(Blocks.RED_WOOL));
                        k.set(lx, FLOOR + 3, lz, st(Blocks.WHITE_TERRACOTTA));
                    }
                }
            }
            case 2 -> { // mesa de cirugia
                k.fill(6, FLOOR + 1, 6, 9, FLOOR + 1, 9, st(Blocks.IRON_BLOCK));
                k.set(7, FLOOR + 2, 7, st(Blocks.WHITE_CARPET));
                k.fill(6, cy - 1, 6, 9, cy - 1, 9, st(Blocks.SEA_LANTERN));
                RC.stain(k, 110, 6);
            }
            case 3 -> { // celdas
                for (int lz = 3; lz <= 12; lz += 5) {
                    k.ring(2, FLOOR + 1, lz, 6, FLOOR + 3, lz + 3, conn(Blocks.IRON_BARS, false, false, false, false));
                    k.fill(3, FLOOR + 1, lz + 1, 4, FLOOR + 1, lz + 1, st(Blocks.WHITE_WOOL));
                }
                RC.glyph3(k, 11, FLOOR + 1, st(Blocks.RED_CONCRETE));
            }
            default -> { // terminales y cables
                for (int lx = 3; lx <= 12; lx += 3) {
                    RC.desk(k, lx, 3, Blocks.IRON_BLOCK, st(Blocks.SEA_LANTERN));
                    RC.desk(k, lx, 12, Blocks.IRON_BLOCK, k.rc(lx, 12, 4) < 0.5D ? st(Blocks.SEA_LANTERN) : st(Blocks.BLACK_CONCRETE));
                    k.fill(lx, FLOOR + 1, 4, lx, FLOOR + 1, 11, axis(Blocks.CHAIN, Direction.Axis.Z));
                }
            }
        }
    }

    // ================================================================== 13 GRAVEYARD

    private static void graveyard(RealmKit k) {
        k.foundation(st(Blocks.PODZOL));
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                double r = k.rc(lx, lz, 3);
                if (r < 0.25D) k.set(lx, FLOOR, lz, st(Blocks.COARSE_DIRT));
                else if (r < 0.35D) k.set(lx, FLOOR, lz, st(Blocks.GRAVEL));
                else if (r < 0.40D) k.set(lx, FLOOR + 1, lz, st(Blocks.DEAD_BUSH));
            }
        }
        RC.scatter(k, 5, 11, 0.5D, (kk, lx, lz, r) -> { // lapidas en filas
            if (Math.floorMod(kk.x0 + lx, 10) > 6) return;
            kk.fill(lx, FLOOR + 1, lz, lx, FLOOR + 2 + (r < 0.3D ? 1 : 0), lz, st(r < 0.5D ? Blocks.POLISHED_ANDESITE : Blocks.COBBLESTONE_WALL));
            kk.set(lx, FLOOR + 1, lz + 1, st(Blocks.COARSE_DIRT));
            kk.set(lx, FLOOR + 1, lz + 2, st(Blocks.COARSE_DIRT));
            if (r > 0.85D) {
                kk.fill(lx, FLOOR + 3, lz, lx, FLOOR + 5, lz, st(Blocks.OAK_FENCE));
                kk.fill(lx - 1, FLOOR + 4, lz, lx + 1, FLOOR + 4, lz, st(Blocks.OAK_FENCE));
            }
        });
        RC.scatter(k, 40, 21, 0.3D, (kk, lx, lz, r) -> { // mausoleo
            kk.fill(lx, FLOOR + 1, lz, lx + 6, FLOOR + 5, lz + 6, st(Blocks.STONE_BRICKS));
            kk.air(lx + 1, FLOOR + 1, lz + 1, lx + 5, FLOOR + 4, lz + 5);
            kk.air(lx + 3, FLOOR + 1, lz + 6, lx + 3, FLOOR + 2, lz + 6);
            kk.fill(lx - 1, FLOOR + 6, lz - 1, lx + 7, FLOOR + 6, lz + 7, slab(Blocks.STONE_BRICK_SLAB, false));
            kk.fill(lx + 3, FLOOR + 1, lz + 3, lx + 3, FLOOR + 1, lz + 4, st(Blocks.POLISHED_DEEPSLATE));
            kk.set(lx + 2, FLOOR + 1, lz + 2, candle(3, true));
            kk.set(lx + 3, FLOOR + 7, lz + 3, st(Blocks.OAK_FENCE));
        });
        RC.scatter(k, 16, 31, 0.3D, (kk, lx, lz, r) -> { // arboles muertos
            int h = 5 + (int) (r * 4);
            kk.fill(lx, FLOOR + 1, lz, lx, FLOOR + h, lz, st(Blocks.DARK_OAK_LOG));
            kk.fill(lx + 1, FLOOR + h - 2, lz, lx + 3, FLOOR + h - 2, lz, axis(Blocks.DARK_OAK_LOG, Direction.Axis.X));
            kk.fill(lx - 3, FLOOR + h - 1, lz, lx - 1, FLOOR + h - 1, lz, axis(Blocks.DARK_OAK_LOG, Direction.Axis.X));
        });
        RC.scatter(k, 30, 41, 0.3D, (kk, lx, lz, r) -> { // farolas
            kk.fill(lx, FLOOR + 1, lz, lx, FLOOR + 4, lz, st(Blocks.COBBLESTONE_WALL));
            kk.set(lx, FLOOR + 5, lz, RealmKit.lantern(false));
        });
        RC.scatter(k, 14, 51, 0.15D, (kk, lx, lz, r) -> { // tumbas abiertas
            kk.air(lx, FLOOR, lz, lx + 1, FLOOR + 1, lz + 2);
            kk.set(lx, FLOOR + 1, lz - 1, st(Blocks.OAK_PLANKS));
        });
        RC.scatter(k, 22, 61, 0.35D, (kk, lx, lz, r) -> { // verja
            for (int i = 0; i < 7; i++) {
                kk.fill(lx + i, FLOOR + 1, lz, lx + i, FLOOR + 3, lz, (i % 3 == 0) ? st(Blocks.COBBLESTONE_WALL) : conn(Blocks.IRON_BARS, false, true, false, true));
            }
        });
    }

    // ================================================================== 14 WOMB

    private static void womb(RealmKit k) {
        int cy = 68;
        base(k, st(Blocks.NETHER_WART_BLOCK), st(Blocks.NETHER_WART_BLOCK), st(Blocks.RED_TERRACOTTA), 3, st(Blocks.NETHER_WART_BLOCK), cy, 0.9D);
        for (int i = 0; i < 16; i++) {
            for (int y = FLOOR + 1; y < cy; y++) {
                double r = k.rc(i, y, 13);
                BlockState w = r < 0.15D ? st(Blocks.SHROOMLIGHT) : r < 0.45D ? st(Blocks.RED_NETHER_BRICKS) : st(Blocks.NETHER_WART_BLOCK);
                if (!k.get(0, y, i).isAir()) k.set(0, y, i, w);
                if (!k.get(i, y, 0).isAir()) k.set(i, y, 0, w);
            }
        }
        for (int i = 0; i < 12; i++) { // venas y bultos en el techo y en el suelo
            int lx = 1 + k.ri(500 + i, 14);
            int lz = 1 + k.ri(520 + i, 14);
            k.fill(lx, cy - 1 - k.ri(540 + i, 4), lz, lx, cy - 1, lz, st(Blocks.NETHER_WART_BLOCK));
            k.set(lx, cy - 1, lz, st(Blocks.SHROOMLIGHT));
            if (k.rc(lx, lz, 9) < 0.5D) k.set(lx, FLOOR + 1, lz, st(Blocks.CRIMSON_ROOTS));
        }
        if (k.isKey()) return;
        switch (k.ri(10, 5)) {
            case 0 -> { // dientes
                for (int lx = 3; lx <= 12; lx += 2) {
                    k.fill(lx, FLOOR + 1, 4, lx, FLOOR + 3, 4, st(Blocks.QUARTZ_BLOCK));
                    k.fill(lx, cy - 3, 11, lx, cy - 1, 11, st(Blocks.QUARTZ_BLOCK));
                    k.set(lx, FLOOR + 4, 4, stairs(Blocks.QUARTZ_STAIRS, Direction.NORTH, true));
                }
            }
            case 1 -> { // corazon
                k.fill(6, FLOOR + 2, 6, 9, FLOOR + 5, 9, st(Blocks.RED_WOOL));
                k.fill(7, FLOOR + 6, 7, 8, FLOOR + 6, 8, st(Blocks.SHROOMLIGHT));
                k.fill(7, FLOOR + 7, 7, 8, cy - 1, 8, st(Blocks.NETHER_WART_BLOCK));
                k.ring(4, FLOOR + 1, 4, 11, FLOOR + 1, 11, st(Blocks.RED_NETHER_BRICKS));
            }
            case 2 -> { // charcos
                k.fill(4, FLOOR, 4, 11, FLOOR, 11, st(Blocks.LAVA));
                k.ring(3, FLOOR + 1, 3, 12, FLOOR + 1, 12, st(Blocks.NETHER_BRICK_FENCE));
            }
            case 3 -> { // columnas retorcidas
                for (int lx = 4; lx <= 12; lx += 4) {
                    for (int lz = 4; lz <= 12; lz += 4) {
                        for (int y = FLOOR + 1; y < cy; y++) {
                            int off = (y & 2) == 0 ? 0 : 1;
                            k.set(lx + off, y, lz, y % 3 == 0 ? st(Blocks.CRIMSON_STEM) : st(Blocks.WARPED_WART_BLOCK));
                        }
                    }
                }
            }
            default -> { // la cama
                k.fill(5, FLOOR + 1, 5, 10, FLOOR + 1, 10, st(Blocks.WHITE_WOOL));
                k.fill(5, FLOOR + 2, 5, 10, FLOOR + 2, 6, st(Blocks.WHITE_CARPET));
                k.set(7, FLOOR + 2, 8, st(Blocks.RED_WOOL));
                k.ring(4, FLOOR + 1, 4, 11, FLOOR + 3, 11, conn(Blocks.WHITE_STAINED_GLASS_PANE, true, true, true, true));
                k.air(7, FLOOR + 1, 4, 8, FLOOR + 3, 4);
            }
        }
    }

    // ================================================================== 15 CATHEDRAL

    private static void cathedral(RealmKit k) {
        int cy = 78;
        base(k, st(Blocks.POLISHED_DEEPSLATE), st(Blocks.WHITE_CONCRETE), st(Blocks.BLACK_CONCRETE), 4, st(Blocks.STONE_BRICKS), cy, 0.9D);
        BlockState[] glass = {st(Blocks.RED_STAINED_GLASS), st(Blocks.BLUE_STAINED_GLASS), st(Blocks.YELLOW_STAINED_GLASS), st(Blocks.PURPLE_STAINED_GLASS), st(Blocks.ORANGE_STAINED_GLASS)};
        BlockState gl = glass[k.ri(11, glass.length)];
        for (int lz = 3; lz <= 12; lz++) { // vitral con arco
            int top = (lz == 3 || lz == 12) ? 70 : (lz == 4 || lz == 11) ? 72 : 74;
            for (int y = 64; y <= top; y++) if (!k.get(0, y, lz).isAir()) k.set(0, y, lz, (lz + y) % 3 == 0 ? glass[(lz + y) % glass.length] : gl);
        }
        for (int lx = 3; lx <= 12; lx++) {
            int top = (lx == 3 || lx == 12) ? 70 : (lx == 4 || lx == 11) ? 72 : 74;
            for (int y = 64; y <= top; y++) if (!k.get(lx, y, 0).isAir()) k.set(lx, y, 0, gl);
        }
        for (int i = 1; i < 16; i++) { // cornisa y arcos de la nave
            k.set(1, cy - 1, i, stairs(Blocks.STONE_BRICK_STAIRS, Direction.EAST, true));
            k.set(i, cy - 1, 1, stairs(Blocks.STONE_BRICK_STAIRS, Direction.SOUTH, true));
        }
        for (int lx = 4; lx <= 12; lx += 8) { // columnas COLGANDO del techo, terminan en punta
            for (int lz = 4; lz <= 12; lz += 8) {
                k.fill(lx, cy - 14, lz, lx + 1, cy - 1, lz + 1, st(Blocks.QUARTZ_PILLAR));
                k.fill(lx, cy - 15, lz, lx + 1, cy - 15, lz + 1, slab(Blocks.QUARTZ_SLAB, true));
                k.set(lx, cy - 16, lz, st(Blocks.GOLD_BLOCK));
            }
        }
        if (k.isKey()) return;
        switch (k.ri(12, 4)) {
            case 0 -> { // bancos colgando
                for (int lz = 3; lz <= 12; lz += 3) {
                    k.fill(3, cy - 12, lz, 3, cy - 2, lz, chain());
                    k.fill(7, cy - 12, lz, 7, cy - 2, lz, chain());
                    k.fill(3, cy - 13, lz, 7, cy - 13, lz, stairs(Blocks.DARK_OAK_STAIRS, Direction.EAST, true));
                }
            }
            case 1 -> { // cruz invertida gigante en el muro
                k.fill(1, FLOOR + 3, 8, 1, FLOOR + 17, 8, st(Blocks.GOLD_BLOCK));
                k.fill(1, FLOOR + 6, 5, 1, FLOOR + 6, 11, st(Blocks.GOLD_BLOCK));
                k.set(2, FLOOR + 1, 8, st(Blocks.OBSIDIAN));
                k.fill(2, FLOOR + 1, 6, 2, FLOOR + 1, 10, st(Blocks.OBSIDIAN));
                k.set(2, FLOOR + 2, 6, candle(4, true));
                k.set(2, FLOOR + 2, 10, candle(4, true));
            }
            case 2 -> { // escaleras a ninguna parte
                for (int i = 0; i < 12; i++) {
                    k.fill(2 + i, FLOOR + 1 + i, 5, 2 + i, FLOOR + 1 + i, 10, stairs(Blocks.STONE_BRICK_STAIRS, Direction.EAST, false));
                    k.fill(2 + i, FLOOR + i, 5, 2 + i, FLOOR + i, 10, st(Blocks.STONE_BRICKS));
                }
            }
            default -> { // ojos en las lamparas colgantes
                for (int lx = 5; lx <= 11; lx += 6) {
                    k.fill(lx, cy - 8, 8, lx, cy - 1, 8, chain());
                    k.fill(lx - 1, cy - 11, 7, lx + 1, cy - 9, 9, st(Blocks.WHITE_CONCRETE));
                    k.set(lx, cy - 10, 7, st(Blocks.BLACK_CONCRETE));
                    k.set(lx, cy - 10, 9, st(Blocks.BLACK_CONCRETE));
                }
            }
        }
    }

    // ================================================================== 16 SOURCE

    private static void source(RealmKit k) {
        BlockState black = st(Blocks.BLACK_CONCRETE);
        BlockState white = st(Blocks.WHITE_CONCRETE);
        boolean path = k.cx == 0 && k.cz >= 0 && k.cz <= 7;
        if (!path) return;
        k.fill(0, RealmKit.BASE, 0, 15, RealmKit.BASE, 15, st(Blocks.BEDROCK));
        int from = k.isArrival() ? 0 : 5;
        int to = k.isArrival() ? 15 : 11;
        for (int lx = from; lx <= to; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int z = k.z0 + lz;
                k.set(lx, FLOOR, lz, ((lx + z) & 1) == 0 ? white : black);
            }
        }
        // barandas de cadenas rotas y monitores a los lados
        for (int lz = 0; lz < 16; lz += 3) {
            if (k.cz == 0 && k.isArrival()) break;
            k.fill(5, FLOOR + 1, lz, 5, FLOOR + 2, lz, k.rc(5, lz, 7) < 0.7D ? chain() : AIR);
            k.fill(11, FLOOR + 1, lz, 11, FLOOR + 2, lz, k.rc(11, lz, 8) < 0.7D ? chain() : AIR);
        }
        if (k.cz >= 1 && k.cz <= 6) {
            boolean faceChunk = (k.cz & 1) == 1;
            for (int side = 0; side < 2; side++) {
                int px = side == 0 ? 1 : 14;
                if (faceChunk) { // un rostro enorme de bloques en la oscuridad
                    k.fill(px, FLOOR + 2, 1, px, FLOOR + 13, 14, white);
                    k.fill(px, FLOOR + 8, 3, px, FLOOR + 10, 5, black);
                    k.fill(px, FLOOR + 8, 10, px, FLOOR + 10, 12, black);
                    k.fill(px, FLOOR + 5, 7, px, FLOOR + 6, 8, black);
                    k.fill(px, FLOOR + 3, 3, px, FLOOR + 3, 12, black);
                    for (int lz = 3; lz <= 12; lz += 2) k.set(px, FLOOR + 3, lz, white);
                } else { // monitores
                    for (int y = FLOOR + 3; y <= FLOOR + 9; y += 4) {
                        k.fill(px, y, 3, px, y + 2, 7, black);
                        k.fill(px, y + 1, 4, px, y + 1, 6, st(Blocks.SEA_LANTERN));
                        k.fill(px, y, 9, px, y + 2, 13, black);
                        k.fill(px, y + 1, 10, px, y + 1, 12, k.rc(px, y, 6) < 0.5D ? st(Blocks.SEA_LANTERN) : st(Blocks.LIGHT_GRAY_CONCRETE));
                    }
                }
            }
        }
        if (k.cz == 5) { // el trono, de espaldas a ti
            k.fill(7, FLOOR + 1, 12, 9, FLOOR + 1, 12, st(Blocks.OBSIDIAN));
            k.fill(7, FLOOR + 2, 13, 9, FLOOR + 6, 13, st(Blocks.OBSIDIAN));
            k.set(8, FLOOR + 2, 12, stairs(Blocks.QUARTZ_STAIRS, Direction.NORTH, false));
            k.fill(8, FLOOR + 3, 12, 8, FLOOR + 4, 12, st(Blocks.WHITE_CONCRETE));
            k.set(8, FLOOR + 5, 12, st(Blocks.WHITE_TERRACOTTA));
            k.set(7, FLOOR + 2, 11, candle(4, true));
            k.set(9, FLOOR + 2, 11, candle(4, true));
        }
    }

    private RealmsB() {}
}
