package com.hollowbeta.world;

import com.hollowbeta.dread.Logs;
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
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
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
 * Generador de las 15 capas nuevas. El JSON de cada dimension indica su numero ("realm": 2..16).
 * Cada capa se construye por chunks con RealmsA (capas 2..9) y RealmsB (capas 10..16),
 * y despues este generador anade lo comun: el altar del ARCHIVO y la PUERTA de salida.
 */
public class RealmGenerator extends ChunkGenerator {

    public static final Codec<RealmGenerator> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            BiomeSource.CODEC.fieldOf("biome_source").forGetter(ChunkGenerator::getBiomeSource),
            Codec.INT.fieldOf("realm").forGetter(g -> g.realm)
    ).apply(inst, RealmGenerator::new));

    private final int realm;

    public RealmGenerator(BiomeSource source, int realm) {
        super(source);
        this.realm = realm;
    }

    private void buildChunk(ChunkAccess chunk) {
        chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG);
        chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG);
        RealmKit k = new RealmKit(chunk, realm);
        if (realm <= 9) RealmsA.build(k);
        else RealmsB.build(k);
        if (k.isLogChunk()) logShrine(k);
        if (k.isDoorChunk()) doorShrine(k);
    }

    /** Un claro de 7x7 con un altar de obsidiana: encima ira el cofre con el archivo (se coloca al decorar). */
    private static void logShrine(RealmKit k) {
        k.air(5, RealmKit.FLOOR + 1, 5, 11, RealmKit.FLOOR + 5, 11);
        k.fill(5, RealmKit.FLOOR, 5, 11, RealmKit.FLOOR, 11, RealmKit.st(Blocks.POLISHED_BLACKSTONE));
        k.fill(7, RealmKit.FLOOR + 1, 7, 9, RealmKit.FLOOR + 1, 9, RealmKit.st(Blocks.OBSIDIAN));
        k.set(7, RealmKit.FLOOR + 2, 7, RealmKit.st(Blocks.REDSTONE_TORCH));
        k.set(9, RealmKit.FLOOR + 2, 9, RealmKit.st(Blocks.REDSTONE_TORCH));
        k.set(7, RealmKit.FLOOR + 2, 9, RealmKit.candle(3, true));
        k.set(9, RealmKit.FLOOR + 2, 7, RealmKit.candle(3, true));
        // (8, FLOOR+2, 8) queda libre para el cofre
    }

    /** Un marco de obsidiana con la puerta de hierro de siempre y dos lamparas encendidas a los lados. */
    private static void doorShrine(RealmKit k) {
        k.air(5, RealmKit.FLOOR + 1, 5, 11, RealmKit.FLOOR + 6, 11);
        k.fill(5, RealmKit.FLOOR, 5, 11, RealmKit.FLOOR, 11, RealmKit.st(Blocks.POLISHED_BLACKSTONE_BRICKS));
        k.fill(7, RealmKit.FLOOR + 1, 8, 7, RealmKit.FLOOR + 4, 8, RealmKit.st(Blocks.OBSIDIAN));
        k.fill(9, RealmKit.FLOOR + 1, 8, 9, RealmKit.FLOOR + 4, 8, RealmKit.st(Blocks.OBSIDIAN));
        k.fill(8, RealmKit.FLOOR + 3, 8, 8, RealmKit.FLOOR + 4, 8, RealmKit.st(Blocks.OBSIDIAN));
        k.ironDoor(8, RealmKit.FLOOR + 1, 8);
        k.set(6, RealmKit.FLOOR + 3, 8, RealmKit.lamp(true));
        k.set(10, RealmKit.FLOOR + 3, 8, RealmKit.lamp(true));
        k.set(6, RealmKit.FLOOR + 1, 8, RealmKit.st(Blocks.OBSIDIAN));
        k.set(10, RealmKit.FLOOR + 1, 8, RealmKit.st(Blocks.OBSIDIAN));
        k.set(6, RealmKit.FLOOR + 2, 8, RealmKit.st(Blocks.OBSIDIAN));
        k.set(10, RealmKit.FLOOR + 2, 8, RealmKit.st(Blocks.OBSIDIAN));
    }

    // El cofre lleva BlockEntity, asi que se coloca al decorar.
    @Override
    public void applyBiomeDecoration(WorldGenLevel level, ChunkAccess chunk, StructureManager structureManager) {
        ChunkPos cp = chunk.getPos();
        Realms.Realm def = Realms.get(realm);
        if (cp.x == def.logCx() && cp.z == def.logCz()) {
            BlockPos pos = new BlockPos(cp.getMinBlockX() + 8, RealmKit.FLOOR + 2, cp.getMinBlockZ() + 8);
            level.setBlock(pos, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH), 2);
            if (level.getBlockEntity(pos) instanceof ChestBlockEntity chest) {
                chest.setItem(13, Logs.make(realm));
            }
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
        return RealmKit.FLOOR + 1;
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level, RandomState random) {
        return new NoiseColumn(level.getMinBuildHeight(), new BlockState[0]);
    }

    @Override
    public void addDebugScreenInfo(List<String> info, RandomState random, BlockPos pos) {
    }
}
