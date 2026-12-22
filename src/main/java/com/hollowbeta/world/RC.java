package com.hollowbeta.world;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import static com.hollowbeta.world.RealmKit.FLOOR;
import static com.hollowbeta.world.RealmKit.st;

/** Utilidades comunes a las capas: puertas garantizadas, patrones, adornos y "scatter" por celdas. */
final class RC {

    interface Prop {
        void draw(RealmKit k, int lx, int lz, double r);
    }

    // ------------------------------------------------------------------ puertas

    private static boolean pathW(int cx, int cz, int tx, int tz) {
        return cz == 0 && cx > Math.min(0, tx) && cx <= Math.max(0, tx);
    }

    private static boolean pathN(int cx, int cz, int tx, int tz) {
        return cx == tx && cz > Math.min(0, tz) && cz <= Math.max(0, tz);
    }

    /** Hueco de puerta en el muro oeste del chunk (cx,cz). Siempre abierto en el camino a archivo y puerta. */
    static boolean doorW(RealmKit k, int cx, int cz, double p) {
        Realms.Realm d = k.def;
        if (pathW(cx, cz, d.logCx(), d.logCz()) || pathW(cx, cz, d.doorCx(), d.doorCz())) return true;
        return RealmKit.rnd(cx, cz, 910 + k.realm) < p;
    }

    static boolean doorN(RealmKit k, int cx, int cz, double p) {
        Realms.Realm d = k.def;
        if (pathN(cx, cz, d.logCx(), d.logCz()) || pathN(cx, cz, d.doorCx(), d.doorCz())) return true;
        return RealmKit.rnd(cx, cz, 930 + k.realm) < p;
    }

    /** Muros compartidos con las puertas de arriba. */
    static void shell(RealmKit k, BlockState wall, int topY, double p) {
        k.walls(wall, topY, doorW(k, k.cx, k.cz, p), doorN(k, k.cx, k.cz, p));
    }

    // ------------------------------------------------------------------ patrones de suelo y adornos

    /** modo 0 damero, 1 rayas, 2 borde y centro, 3 rombos, 4 cuadros grandes. Usa coordenadas del mundo (continuo entre chunks). */
    static void floor(RealmKit k, BlockState a, BlockState b, int mode) {
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int x = k.x0 + lx;
                int z = k.z0 + lz;
                boolean useB = switch (mode) {
                    case 0 -> ((x + z) & 1) == 0;
                    case 1 -> Math.floorMod(x, 4) < 2;
                    case 2 -> lx == 1 || lz == 1 || lx == 15 || lz == 15 || (lx > 4 && lx < 12 && lz > 4 && lz < 12);
                    case 3 -> Math.floorMod(Math.abs(Math.floorMod(x, 8) - 4) + Math.abs(Math.floorMod(z, 8) - 4), 4) < 2;
                    default -> ((Math.floorDiv(x, 3) + Math.floorDiv(z, 3)) & 1) == 0;
                };
                k.set(lx, FLOOR, lz, useB ? b : a);
            }
        }
    }

    /** Rodapie de losas pegado a los muros, sin tapar los huecos de puerta (E y S dependen del vecino). */
    static void baseboard(RealmKit k, BlockState s, double p) {
        boolean gapE = doorW(k, k.cx + 1, k.cz, p);
        boolean gapS = doorN(k, k.cx, k.cz + 1, p);
        boolean gapW = doorW(k, k.cx, k.cz, p);
        boolean gapN = doorN(k, k.cx, k.cz, p);
        for (int i = 1; i < 16; i++) {
            boolean mid = i >= 6 && i <= 9;
            if (!(gapW && mid)) k.set(1, FLOOR + 1, i, s);
            if (!(gapN && mid)) k.set(i, FLOOR + 1, 1, s);
            if (!(gapE && mid)) k.set(15, FLOOR + 1, i, s);
            if (!(gapS && mid)) k.set(i, FLOOR + 1, 15, s);
        }
    }

    /** Moldura superior de escaleras invertidas pegada a los muros (justo bajo el techo). */
    static void cornice(RealmKit k, Block b, int y) {
        for (int i = 1; i < 16; i++) {
            k.set(1, y, i, RealmKit.stairs(b, Direction.EAST, true));
            k.set(i, y, 1, RealmKit.stairs(b, Direction.SOUTH, true));
        }
    }

    /** Lamparas colgantes de cadena y linterna en rejilla de 8 (alguna apagada: cadena sola). */
    static void hanging(RealmKit k, int ceilY, int len, double lit, boolean soul) {
        for (int lx = 4; lx <= 12; lx += 8) {
            for (int lz = 4; lz <= 12; lz += 8) {
                for (int i = 1; i <= len; i++) k.set(lx, ceilY - i, lz, RealmKit.chain());
                if (k.rc(lx, lz, 77) < lit) k.set(lx, ceilY - len - 1, lz, soul ? RealmKit.soulLantern(true) : RealmKit.lantern(true));
            }
        }
    }

    /** Un "3" de 3x5 sobre el muro oeste interior (lx=1). */
    static void glyph3(RealmKit k, int lz0, int y0, BlockState s) {
        String[] g = {"###", "..#", "###", "..#", "###"};
        for (int row = 0; row < 5; row++) {
            for (int col = 0; col < 3; col++) {
                if (g[row].charAt(col) == '#') k.set(1, y0 + 4 - row, lz0 + col, s);
            }
        }
    }

    static void chair(RealmKit k, int lx, int lz, Direction face, Block wood) {
        k.set(lx, FLOOR + 1, lz, RealmKit.stairs(wood, face, false));
    }

    /** Escritorio: mesa de 2x1 con un objeto encima. */
    static void desk(RealmKit k, int lx, int lz, Block top, BlockState item) {
        k.set(lx, FLOOR + 1, lz, st(top));
        k.set(lx + 1, FLOOR + 1, lz, st(top));
        if (item != null) k.set(lx, FLOOR + 2, lz, item);
    }

    static void stain(RealmKit k, int salt, int count) {
        for (int i = 0; i < count; i++) {
            int lx = 2 + k.ri(salt + i * 2, 12);
            int lz = 2 + k.ri(salt + i * 2 + 1, 12);
            k.set(lx, FLOOR + 1, lz, st(Blocks.RED_CARPET));
        }
    }

    static void cobweb(RealmKit k, int ceilY, int salt) {
        for (int i = 0; i < 4; i++) {
            if (k.r(salt + i) < 0.5) {
                int lx = (i & 1) == 0 ? 1 : 14;
                int lz = (i & 2) == 0 ? 1 : 14;
                k.set(lx, ceilY - 1, lz, st(Blocks.COBWEB));
            }
        }
    }

    /** Ventana falsa: panel de cristal en el muro oeste (lx=0) a la altura de los ojos. */
    static void windowW(RealmKit k, int lz0, int w, Block pane) {
        for (int z = lz0; z < lz0 + w; z++) {
            k.set(0, FLOOR + 2, z, st(pane));
            k.set(0, FLOOR + 3, z, st(pane));
        }
    }

    /** Repite una prop por celdas de 'cell' bloques con probabilidad 'p' (centro aleatorio dentro de la celda). */
    static void scatter(RealmKit k, int cell, int salt, double p, Prop prop) {
        int minCx = Math.floorDiv(k.x0 - cell, cell);
        int maxCx = Math.floorDiv(k.x0 + 15 + cell, cell);
        int minCz = Math.floorDiv(k.z0 - cell, cell);
        int maxCz = Math.floorDiv(k.z0 + 15 + cell, cell);
        for (int gx = minCx; gx <= maxCx; gx++) {
            for (int gz = minCz; gz <= maxCz; gz++) {
                int s = salt + k.realm * 101;
                if (RealmKit.rnd(gx, gz, s) >= p) continue;
                int wx = gx * cell + (int) (RealmKit.rnd(gx, gz, s + 1) * (cell - 1));
                int wz = gz * cell + (int) (RealmKit.rnd(gx, gz, s + 2) * (cell - 1));
                if (k.isKey() && Math.abs(wx - k.x0 - 8) <= 8 && Math.abs(wz - k.z0 - 8) <= 8) continue;
                prop.draw(k, wx - k.x0, wz - k.z0, RealmKit.rnd(gx, gz, s + 3));
            }
        }
    }

    private RC() {}
}
