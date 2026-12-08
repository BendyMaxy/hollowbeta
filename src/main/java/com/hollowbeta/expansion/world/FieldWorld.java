package com.hollowbeta.expansion.world;

import com.hollowbeta.HollowBeta;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/** Identidad y seis hitos del segundo espacio liminal: El Campo. */
public final class FieldWorld {
    public static final ResourceLocation FIELD_ID = new ResourceLocation(HollowBeta.MODID, "the_field");
    public static final ResourceKey<Level> FIELD_LEVEL = ResourceKey.create(Registries.DIMENSION, FIELD_ID);
    private static final BlockPos MARKER = new BlockPos(0, -63, 0);

    public static void ensureSpawnLandmarks(ServerLevel level) {
        if (level.getBlockState(MARKER).is(Blocks.LODESTONE)) return;
        level.setBlock(MARKER, Blocks.LODESTONE.defaultBlockState(), 3);
        buildChapel(level, -38, -24);
        buildOrchard(level, 36, -28);
        buildMonolithRing(level, -36, 38);
        buildStation(level, 38, 38);
        buildArchive(level, 0, 62);
        buildEmptyHouse(level, 64, 0);
    }

    private static int ground(ServerLevel level, int x, int z) {
        return Math.max(level.getMinBuildHeight() + 4, level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z));
    }

    private static void put(ServerLevel level, int x, int y, int z, BlockState state) {
        BlockPos pos = new BlockPos(x, y, z);
        if (!level.isOutsideBuildHeight(pos)) level.setBlock(pos, state, 3);
    }

    private static void fill(ServerLevel level, int x1, int y1, int z1, int x2, int y2, int z2, BlockState state) {
        for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); x++)
            for (int y = Math.min(y1, y2); y <= Math.max(y1, y2); y++)
                for (int z = Math.min(z1, z2); z <= Math.max(z1, z2); z++)
                    put(level, x, y, z, state);
    }

    private static void buildChapel(ServerLevel level, int x, int z) {
        int y = ground(level, x, z);
        fill(level, x - 6, y, z - 5, x + 6, y, z + 5, Blocks.POLISHED_DEEPSLATE.defaultBlockState());
        fill(level, x - 6, y + 1, z - 5, x - 5, y + 4, z + 5, Blocks.DEEPSLATE_BRICKS.defaultBlockState());
        fill(level, x + 5, y + 1, z - 5, x + 6, y + 4, z + 5, Blocks.DEEPSLATE_BRICKS.defaultBlockState());
        fill(level, x - 5, y + 1, z - 5, x + 5, y + 4, z - 4, Blocks.DEEPSLATE_BRICKS.defaultBlockState());
        fill(level, x - 5, y + 1, z + 4, x + 5, y + 4, z + 5, Blocks.DEEPSLATE_BRICKS.defaultBlockState());
        fill(level, x - 1, y + 1, z - 1, x + 1, y + 2, z + 1, Blocks.CRYING_OBSIDIAN.defaultBlockState());
        put(level, x, y + 3, z, Blocks.SOUL_LANTERN.defaultBlockState());
        put(level, x, y + 1, z + 5, Blocks.AIR.defaultBlockState());
        put(level, x, y + 2, z + 5, Blocks.AIR.defaultBlockState());
        put(level, x - 4, y + 1, z - 3, Blocks.COBWEB.defaultBlockState());
        put(level, x + 4, y + 1, z + 3, Blocks.COBWEB.defaultBlockState());
    }

    private static void buildOrchard(ServerLevel level, int x, int z) {
        int y = ground(level, x, z);
        fill(level, x - 7, y, z - 7, x + 7, y, z + 7, Blocks.COARSE_DIRT.defaultBlockState());
        for (int i = 0; i < 9; i++) {
            int dx = (i % 3 - 1) * 4;
            int dz = (i / 3 - 1) * 4;
            int height = 4 + (i % 4);
            fill(level, x + dx, y + 1, z + dz, x + dx, y + height, z + dz,
                    Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState());
            put(level, x + dx + 1, y + height - 1, z + dz, Blocks.DARK_OAK_LEAVES.defaultBlockState());
            put(level, x + dx - 1, y + height - 2, z + dz, Blocks.DARK_OAK_LEAVES.defaultBlockState());
            put(level, x + dx, y + height - 1, z + dz + 1, Blocks.DARK_OAK_LEAVES.defaultBlockState());
            put(level, x + dx, y + height - 2, z + dz - 1, Blocks.DARK_OAK_LEAVES.defaultBlockState());
        }
        for (int i = -6; i <= 6; i += 3)
            put(level, x + i, y + 1, z + 6, Blocks.DEAD_BUSH.defaultBlockState());
    }

    private static void buildMonolithRing(ServerLevel level, int x, int z) {
        int y = ground(level, x, z);
        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
                double distance = Math.sqrt(dx * dx + dz * dz);
                if (distance > 4.4D && distance < 6.2D)
                    put(level, x + dx, y, z + dz, Blocks.BLACKSTONE.defaultBlockState());
            }
        }
        int[][] pillars = {{-5,0},{5,0},{0,-5},{0,5},{-3,-3},{3,3}};
        for (int i = 0; i < pillars.length; i++) {
            int height = 4 + (i % 3) * 2;
            fill(level, x + pillars[i][0], y + 1, z + pillars[i][1],
                    x + pillars[i][0], y + height, z + pillars[i][1],
                    Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
            if (i % 2 == 0)
                put(level, x + pillars[i][0], y + height + 1, z + pillars[i][1], Blocks.SOUL_LANTERN.defaultBlockState());
        }
        fill(level, x - 1, y + 1, z - 1, x + 1, y + 1, z + 1,
                Blocks.CRYING_OBSIDIAN.defaultBlockState());
    }

    private static void buildStation(ServerLevel level, int x, int z) {
        int y = ground(level, x, z);
        fill(level, x - 7, y, z - 4, x + 7, y, z + 4, Blocks.CRACKED_STONE_BRICKS.defaultBlockState());
        fill(level, x - 6, y + 1, z - 1, x + 6, y + 1, z - 1, Blocks.RAIL.defaultBlockState());
        fill(level, x - 6, y + 1, z + 1, x + 6, y + 1, z + 1, Blocks.RAIL.defaultBlockState());
        fill(level, x - 7, y + 1, z - 4, x - 7, y + 3, z + 4, Blocks.DEEPSLATE_BRICKS.defaultBlockState());
        fill(level, x + 7, y + 1, z - 4, x + 7, y + 3, z + 4, Blocks.DEEPSLATE_BRICKS.defaultBlockState());
        put(level, x - 5, y + 4, z, Blocks.REDSTONE_LAMP.defaultBlockState());
        put(level, x + 5, y + 4, z, Blocks.REDSTONE_LAMP.defaultBlockState());
        put(level, x, y + 1, z - 3, Blocks.COBWEB.defaultBlockState());
        put(level, x, y + 1, z + 3, Blocks.COBWEB.defaultBlockState());
    }

    private static void buildArchive(ServerLevel level, int x, int z) {
        int y = ground(level, x, z);
        fill(level, x - 6, y, z - 5, x + 6, y, z + 5, Blocks.MOSSY_STONE_BRICKS.defaultBlockState());
        fill(level, x - 6, y + 1, z - 5, x - 6, y + 3, z + 5, Blocks.STONE_BRICKS.defaultBlockState());
        fill(level, x + 6, y + 1, z - 5, x + 6, y + 3, z + 5, Blocks.STONE_BRICKS.defaultBlockState());
        fill(level, x - 5, y + 1, z - 5, x + 5, y + 3, z - 5, Blocks.STONE_BRICKS.defaultBlockState());
        fill(level, x - 5, y + 1, z + 5, x + 5, y + 3, z + 5, Blocks.STONE_BRICKS.defaultBlockState());
        fill(level, x - 4, y + 1, z - 3, x - 4, y + 2, z + 3, Blocks.BOOKSHELF.defaultBlockState());
        fill(level, x + 4, y + 1, z - 3, x + 4, y + 2, z + 3, Blocks.BOOKSHELF.defaultBlockState());
        fill(level, x - 1, y + 1, z - 4, x + 1, y + 1, z + 4, Blocks.WATER.defaultBlockState());
        put(level, x, y + 3, z, Blocks.SOUL_LANTERN.defaultBlockState());
    }

    private static void buildEmptyHouse(ServerLevel level, int x, int z) {
        int y = ground(level, x, z);
        fill(level, x - 5, y, z - 5, x + 5, y, z + 5, Blocks.SPRUCE_PLANKS.defaultBlockState());
        fill(level, x - 5, y + 1, z - 5, x - 5, y + 4, z + 5, Blocks.DARK_OAK_PLANKS.defaultBlockState());
        fill(level, x + 5, y + 1, z - 5, x + 5, y + 4, z + 5, Blocks.DARK_OAK_PLANKS.defaultBlockState());
        fill(level, x - 4, y + 1, z - 5, x + 4, y + 4, z - 5, Blocks.DARK_OAK_PLANKS.defaultBlockState());
        fill(level, x - 4, y + 1, z + 5, x + 4, y + 4, z + 5, Blocks.DARK_OAK_PLANKS.defaultBlockState());
        fill(level, x - 6, y + 5, z - 6, x + 6, y + 5, z + 6, Blocks.SPRUCE_SLAB.defaultBlockState());
        put(level, x, y + 1, z + 5, Blocks.AIR.defaultBlockState());
        put(level, x, y + 2, z + 5, Blocks.AIR.defaultBlockState());
        put(level, x - 3, y + 1, z, Blocks.BOOKSHELF.defaultBlockState());
        put(level, x + 3, y + 1, z, Blocks.CANDLE.defaultBlockState());
        put(level, x, y + 1, z - 2, Blocks.CRYING_OBSIDIAN.defaultBlockState());
    }

    private FieldWorld() {}
}