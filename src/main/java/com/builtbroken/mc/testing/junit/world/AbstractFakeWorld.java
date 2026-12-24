package com.builtbroken.mc.testing.junit.world;

import net.minecraft.block.BlockState;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.profiler.Profiler;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.fluid.Fluid;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.item.crafting.RecipeManager;
import net.minecraft.tags.NetworkTagManager;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.storage.MapData;
import net.minecraft.world.storage.WorldInfo;
import net.minecraft.world.ITickList;
import net.minecraft.world.NextTickListEntry;
import net.minecraft.world.TickPriority;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;
import java.util.Collections;
import java.util.List;

/**
 * Created by Cow Pi on 8/24/2015.
 */
public class AbstractFakeWorld extends World
{
    public boolean debugInfo = true;
    public Logger logger;
    private final Map<Integer, Entity> entitiesById = new HashMap<>();
    private final RecipeManager recipeManager = new RecipeManager();
    private final Scoreboard scoreboard = new Scoreboard();
    private final NetworkTagManager tags = new NetworkTagManager();
    private final ITickList<Block> pendingBlockTicks = new EmptyTickList<>();
    private final ITickList<Fluid> pendingFluidTicks = new EmptyTickList<>();

    public AbstractFakeWorld(WorldInfo worldInfo, DimensionType dimensionType, Profiler profiler, boolean client)
    {
        super(worldInfo, dimensionType, (world, dimension) -> new ChunkProviderServer(world, dimension.createChunkGenerator()), profiler, client);
        logger = LogManager.getLogger("FW-" + worldInfo);
    }

    @Override
    @ParametersAreNonnullByDefault
    public boolean setBlockState(BlockPos pos, BlockState block, int flags)
    {
        debug("setBlockState(" + pos + ", " + block + ")");
        return super.setBlockState(pos, block, flags);
    }

    @Override
    public boolean addEntity(Entity entity)
    {
        if (entity == null)
        {
            return false;
        }

        entitiesById.put(entity.getEntityId(), entity);
        return true;
    }

    @Override
    public Entity getEntityByID(int entityId)
    {
        Entity entity = entitiesById.get(entityId);
        if (entity != null && !entity.isAlive())
        {
            entitiesById.remove(entityId);
            return null;
        }
        return entity;
    }

    protected void debug(String msg)
    {
        if (debugInfo)
            logger.info(msg);
    }

    @Override
    public MapData getMapData(String name) { return null; }

    @Override
    public void registerMapData(MapData mapData) { }

    @Override
    public int getNextMapId() { return 0; }

    @Override
    public void sendBlockBreakProgress(int breakerId, BlockPos pos, int progress) { }

    @Override
    public Scoreboard getScoreboard() { return scoreboard; }

    @Override
    public RecipeManager getRecipeManager() { return recipeManager; }

    @Override
    public NetworkTagManager getTags() { return tags; }

    @Override
    public void playMovingSound(PlayerEntity player, Entity entity, SoundEvent sound, SoundCategory category, float volume, float pitch) { }

    @Override
    public void playSound(PlayerEntity player, double x, double y, double z, SoundEvent sound, SoundCategory category, float volume, float pitch) { }

    @Override
    public void notifyBlockUpdate(BlockPos pos, BlockState oldState, BlockState newState, int flags) { }

    @Override
    public void playEvent(PlayerEntity player, int type, BlockPos pos, int data) { }

    @Override
    public ITickList<Block> getPendingBlockTicks() { return pendingBlockTicks; }

    @Override
    public ITickList<Fluid> getPendingFluidTicks() { return pendingFluidTicks; }

    @Override
    public List<? extends PlayerEntity> getPlayers() { return Collections.emptyList(); }

    private static class EmptyTickList<T> implements ITickList<T>
    {
        @Override
        public boolean isTickScheduled(BlockPos pos, T object) { return false; }

        @Override
        public void scheduleTick(BlockPos pos, T object, int delay, TickPriority priority) { }

        @Override
        public boolean isTickPending(BlockPos pos, T object) { return false; }

        @Override
        public void addAll(Stream<NextTickListEntry<T>> entries) { }
    }
}
