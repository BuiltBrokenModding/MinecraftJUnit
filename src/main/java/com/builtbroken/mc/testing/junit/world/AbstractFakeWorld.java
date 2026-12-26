package com.builtbroken.mc.testing.junit.world;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.Fluid;
import net.minecraft.item.crafting.RecipeManager;
import net.minecraft.profiler.Profiler;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.tags.NetworkTagManager;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ITickList;
import net.minecraft.world.NextTickListEntry;
import net.minecraft.world.TickPriority;
import net.minecraft.world.World;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.storage.MapData;
import net.minecraft.world.storage.WorldInfo;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Base class for fake worlds used in tests. It extends {@link World} and
 * replaces the parts that need a real client, network or save data with simple
 * in-memory or no-op behavior.
 *
 * <p>
 * Stubbed behavior:
 * <ul>
 * <li>{@link #addEntity(Entity)} only records the entity so that
 * {@link #getEntityByID(int)} can find it; the entity is not added to chunks or
 * ticked.</li>
 * <li>{@link #getPlayers()} always returns an empty list.</li>
 * <li>Map data is not stored: {@link #getMapData(String)} returns {@code null},
 * {@link #registerMapData(MapData)} does nothing and {@link #getNextMapId()}
 * returns 0.</li>
 * <li>Sounds, world events, block break progress and block update notifications
 * are ignored.</li>
 * <li>Scheduled block and fluid ticks are never stored; every tick list reports
 * nothing scheduled.</li>
 * <li>The recipe manager, tag manager and scoreboard are empty instances owned
 * by the world.</li>
 * </ul>
 */
public class AbstractFakeWorld extends World
{
	/** Whether {@link #debug(String)} and block placements are logged. */
	public boolean debugInfo = true;
	/** Logger used for debug output, named after the world info. */
	@SuppressWarnings("PMD.LoggerIsNotStaticFinal")
	public Logger logger;
	private final Map<Integer, Entity> entitiesById = new HashMap<>();
	private final RecipeManager recipeManager = new RecipeManager();
	private final Scoreboard scoreboard = new Scoreboard();
	private final NetworkTagManager tags = new NetworkTagManager();
	private final ITickList<Block> pendingBlockTicks = new EmptyTickList<>();
	private final ITickList<Fluid> pendingFluidTicks = new EmptyTickList<>();

	/**
	 * Creates a fake world.
	 *
	 * @param worldInfo
	 *            the world info to use
	 * @param dimensionType
	 *            the dimension of the world
	 * @param profiler
	 *            the profiler used by the world
	 * @param client
	 *            whether the world is a client-side world
	 */
	public AbstractFakeWorld(WorldInfo worldInfo, DimensionType dimensionType, Profiler profiler, boolean client)
	{
		super(worldInfo, dimensionType,
				(world, dimension) -> new ChunkProviderServer(world, dimension.createChunkGenerator()), profiler,
				client);
		logger = LogManager.getLogger("FW-" + worldInfo);
	}

	/**
	 * Logs the placement when {@link #debugInfo} is enabled and then places the
	 * block as normal.
	 *
	 * @param pos
	 *            the position to change
	 * @param block
	 *            the new block state
	 * @param flags
	 *            the block update flags
	 * @return whether the block state changed
	 */
	@Override
	@ParametersAreNonnullByDefault
	@SuppressWarnings("PMD.GuardLogStatement")
	public boolean setBlockState(BlockPos pos, BlockState block, int flags)
	{
		if (debugInfo && logger.isInfoEnabled())
		{
			debug("setBlockState(" + pos + ", " + block + ")");
		}
		return super.setBlockState(pos, block, flags);
	}

	/**
	 * Records the entity by id without spawning it into the world.
	 *
	 * @param entity
	 *            the entity to record
	 * @return {@code true} if the entity was recorded, {@code false} if it is
	 *         {@code null}
	 */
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

	/**
	 * Looks up an entity recorded by {@link #addEntity(Entity)}. Entities that are
	 * no longer alive are forgotten and not returned.
	 *
	 * @param entityId
	 *            the entity id
	 * @return the entity, or {@code null} if it is unknown or dead
	 */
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

	/**
	 * Logs a message at info level when {@link #debugInfo} is enabled.
	 *
	 * @param msg
	 *            the message to log
	 */
	protected void debug(String msg)
	{
		if (debugInfo && logger.isInfoEnabled())
			logger.info(msg);
	}

	@Override
	public MapData getMapData(String name)
	{
		return null;
	}

	@Override
	public void registerMapData(MapData mapData)
	{
	}

	@Override
	public int getNextMapId()
	{
		return 0;
	}

	@Override
	public void sendBlockBreakProgress(int breakerId, BlockPos pos, int progress)
	{
	}

	@Override
	public Scoreboard getScoreboard()
	{
		return scoreboard;
	}

	@Override
	public RecipeManager getRecipeManager()
	{
		return recipeManager;
	}

	@Override
	public NetworkTagManager getTags()
	{
		return tags;
	}

	@Override
	public void playMovingSound(PlayerEntity player, Entity entity, SoundEvent sound, SoundCategory category,
			float volume, float pitch)
	{
	}

	@Override
	public void playSound(PlayerEntity player, double x, double y, double z, SoundEvent sound, SoundCategory category,
			float volume, float pitch)
	{
	}

	@Override
	public void notifyBlockUpdate(BlockPos pos, BlockState oldState, BlockState newState, int flags)
	{
	}

	@Override
	public void playEvent(PlayerEntity player, int type, BlockPos pos, int data)
	{
	}

	@Override
	public ITickList<Block> getPendingBlockTicks()
	{
		return pendingBlockTicks;
	}

	@Override
	public ITickList<Fluid> getPendingFluidTicks()
	{
		return pendingFluidTicks;
	}

	@Override
	public List<? extends PlayerEntity> getPlayers()
	{
		return Collections.emptyList();
	}

	private static class EmptyTickList<T> implements ITickList<T>
	{
		@Override
		public boolean isTickScheduled(BlockPos pos, T object)
		{
			return false;
		}

		@Override
		public void scheduleTick(BlockPos pos, T object, int delay, TickPriority priority)
		{
		}

		@Override
		public boolean isTickPending(BlockPos pos, T object)
		{
			return false;
		}

		@Override
		public void addAll(Stream<NextTickListEntry<T>> entries)
		{
		}
	}
}
