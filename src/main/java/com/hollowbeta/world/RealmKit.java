package com.hollowbeta.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.ChunkAccess;

/**
 * Caja de herramientas para construir UN chunk de una capa. Coordenadas locales 0..15 en X y Z
 * (lx, lz) y absolutas en Y. Todo lo que cae fuera del chunk se ignora (se puede "pasar" de largo).
 * Convenciones comunes a todas las capas: el suelo es el bloque y=60 (se pisa en y=61),
 * el cimiento va de y=48 (bedrock) a y=59 (piedra), el espacio util llega hasta y=79.
 */
public final class RealmKit {
    public static final int BASE = 48;
    public static final int FLOOR = 60;
    public static final int TOP = 79;

    public final ChunkAccess chunk;
    public final Realms.Realm def;
    public final int realm;
    public final int cx;
    public final int cz;
    public final int x0;
    public final int z0;
    private final BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();

    public RealmKit(ChunkAccess chunk, int realm) {
        this.chunk = chunk;
        this.realm = realm;
        this.def = Realms.get(realm);
        ChunkPos cp = chunk.getPos();
        this.cx = cp.x;
        this.cz = cp.z;
        this.x0 = cp.getMinBlockX();
        this.z0 = cp.getMinBlockZ();
    }

    // ------------------------------------------------------------------ que chunk es

    public boolean isArrival() {
        return cx == 0 && cz == 0;
    }

    public boolean isLogChunk() {
        return cx == def.logCx() && cz == def.logCz();
    }

    public boolean isDoorChunk() {
        return cx == def.doorCx() && cz == def.doorCz();
    }

    /** true si es el chunk de llegada, del archivo o de la puerta (zonas que NO se pueden bloquear). */
    public boolean isKey() {
        return isArrival() || isLogChunk() || isDoorChunk();
    }

    // ------------------------------------------------------------------ aleatoriedad determinista

    public static long hash(int x, int z, int salt) {
        long h = x * 341873128712L + z * 132897987541L + salt * 0x9E3779B97F4A7C15L + 0x5DEECE66DL;
        h += 0x9E3779B97F4A7C15L;
        h = (h ^ (h >>> 30)) * 0xBF58476D1CE4E5B9L;
        h = (h ^ (h >>> 27)) * 0x94D049BB133111EBL;
        return h ^ (h >>> 31);
    }

    public static double rnd(int x, int z, int salt) {
        return (hash(x, z, salt) >>> 11) * (1.0D / (1L << 53));
    }

    /** Numero [0,1) fijo para este chunk y esta "sal" (distinta sal = distinto numero). */
    public double r(int salt) {
        return rnd(cx, cz, salt + realm * 101);
    }

    /** Entero [0,n) fijo para este chunk y esta "sal". */
    public int ri(int salt, int n) {
        return (int) ((hash(cx, cz, salt + realm * 101) >>> 1) % n);
    }

    /** Numero [0,1) fijo para una columna local (lx,lz) y una "sal". Coherente entre chunks. */
    public double rc(int lx, int lz, int salt) {
        return rnd(x0 + lx, z0 + lz, salt + realm * 101);
    }

    /** Numero [0,1) fijo para una celda de rejilla de tamano 'cell' (coordenadas del mundo). */
    public double rg(int lx, int lz, int cell, int salt) {
        return rnd(Math.floorDiv(x0 + lx, cell), Math.floorDiv(z0 + lz, cell), salt + realm * 101);
    }

    // ------------------------------------------------------------------ colocar bloques

    public void set(int lx, int y, int lz, BlockState s) {
        if (lx < 0 || lx > 15 || lz < 0 || lz > 15 || y < 0 || y > 127) return;
        chunk.setBlockState(m.set(x0 + lx, y, z0 + lz), s, false);
    }

    public BlockState get(int lx, int y, int lz) {
        if (lx < 0 || lx > 15 || lz < 0 || lz > 15 || y < 0 || y > 127) return Blocks.AIR.defaultBlockState();
        return chunk.getBlockState(m.set(x0 + lx, y, z0 + lz));
    }

    /** Rellena una caja (extremos incluidos). Los limites se recortan al chunk. */
    public void fill(int lx1, int y1, int lz1, int lx2, int y2, int lz2, BlockState s) {
        int ax = Math.max(0, Math.min(lx1, lx2));
        int bx = Math.min(15, Math.max(lx1, lx2));
        int az = Math.max(0, Math.min(lz1, lz2));
        int bz = Math.min(15, Math.max(lz1, lz2));
        int ay = Math.max(0, Math.min(y1, y2));
        int by = Math.min(127, Math.max(y1, y2));
        for (int x = ax; x <= bx; x++) {
            for (int z = az; z <= bz; z++) {
                for (int y = ay; y <= by; y++) {
                    chunk.setBlockState(m.set(x0 + x, y, z0 + z), s, false);
                }
            }
        }
    }

    public void air(int lx1, int y1, int lz1, int lx2, int y2, int lz2) {
        fill(lx1, y1, lz1, lx2, y2, lz2, Blocks.AIR.defaultBlockState());
    }

    /** Solo el contorno de un rectangulo (4 muros) entre dos alturas. */
    public void ring(int lx1, int y1, int lz1, int lx2, int y2, int lz2, BlockState s) {
        fill(lx1, y1, lz1, lx2, y2, lz1, s);
        fill(lx1, y1, lz2, lx2, y2, lz2, s);
        fill(lx1, y1, lz1, lx1, y2, lz2, s);
        fill(lx2, y1, lz1, lx2, y2, lz2, s);
    }

    // ------------------------------------------------------------------ estructura comun

    /** Bedrock en BASE, piedra hasta FLOOR-1 y el suelo 'floor' en FLOOR (todo el chunk). */
    public void foundation(BlockState floor) {
        BlockState bedrock = Blocks.BEDROCK.defaultBlockState();
        BlockState stone = Blocks.STONE.defaultBlockState();
        fill(0, BASE, 0, 15, BASE, 15, bedrock);
        fill(0, BASE + 1, 0, 15, FLOOR - 1, 15, stone);
        fill(0, FLOOR, 0, 15, FLOOR, 15, floor);
    }

    /** Un techo plano completo en la altura y. */
    public void ceiling(int y, BlockState s) {
        fill(0, y, 0, 15, y, 15, s);
    }

    /**
     * Muros compartidos al estilo de las habitaciones del Hollow: este chunk posee el muro
     * oeste (lx=0) y el norte (lz=0). Los huecos de puerta miden 4 de ancho y 3 de alto.
     */
    public void walls(BlockState wall, int topY, boolean doorW, boolean doorN) {
        for (int i = 0; i < 16; i++) {
            boolean gapW = doorW && i >= 6 && i <= 9;
            boolean gapN = doorN && i >= 6 && i <= 9;
            for (int y = FLOOR + 1; y <= topY; y++) {
                if (!(gapW && y <= FLOOR + 3)) set(0, y, i, wall);
                if (!(gapN && y <= FLOOR + 3)) set(i, y, 0, wall);
            }
        }
    }

    /** Puerta de salida/ingreso estandar? No: ver RealmGenerator.shrines(). Puerta de hierro de 2 bloques. */
    public void ironDoor(int lx, int y, int lz) {
        set(lx, y, lz, Blocks.IRON_DOOR.defaultBlockState().setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER));
        set(lx, y + 1, lz, Blocks.IRON_DOOR.defaultBlockState().setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
    }

    // ------------------------------------------------------------------ estados utiles

    public static BlockState st(Block b) {
        return b.defaultBlockState();
    }

    public static BlockState stairs(Block b, Direction facing, boolean top) {
        return b.defaultBlockState().setValue(StairBlock.FACING, facing)
                .setValue(StairBlock.HALF, top ? Half.TOP : Half.BOTTOM);
    }

    public static BlockState slab(Block b, boolean top) {
        return b.defaultBlockState().setValue(SlabBlock.TYPE, top ? SlabType.TOP : SlabType.BOTTOM);
    }

    public static BlockState axis(Block log, Direction.Axis axis) {
        return log.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
    }

    public static BlockState lantern(boolean hanging) {
        return Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, hanging);
    }

    public static BlockState soulLantern(boolean hanging) {
        return Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, hanging);
    }

    public static BlockState chain() {
        return axis(Blocks.CHAIN, Direction.Axis.Y);
    }

    public static BlockState candle(int count, boolean lit) {
        return Blocks.CANDLE.defaultBlockState()
                .setValue(CandleBlock.CANDLES, Math.max(1, Math.min(4, count)))
                .setValue(CandleBlock.LIT, lit);
    }

    public static BlockState lamp(boolean lit) {
        return Blocks.REDSTONE_LAMP.defaultBlockState().setValue(BlockStateProperties.LIT, lit);
    }

    public static BlockState trapdoor(Block b, Direction facing, boolean open, boolean top) {
        return b.defaultBlockState().setValue(TrapDoorBlock.FACING, facing)
                .setValue(TrapDoorBlock.OPEN, open)
                .setValue(TrapDoorBlock.HALF, top ? Half.TOP : Half.BOTTOM);
    }

    /** Paneles de vidrio, barrotes o vallas con las conexiones indicadas (no se actualizan solas al generar). */
    public static BlockState conn(Block b, boolean n, boolean e, boolean s, boolean w) {
        return b.defaultBlockState()
                .setValue(BlockStateProperties.NORTH, n).setValue(BlockStateProperties.EAST, e)
                .setValue(BlockStateProperties.SOUTH, s).setValue(BlockStateProperties.WEST, w);
    }
}
