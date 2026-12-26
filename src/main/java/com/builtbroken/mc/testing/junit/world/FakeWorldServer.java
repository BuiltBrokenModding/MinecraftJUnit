package com.builtbroken.mc.testing.junit.world;

import com.builtbroken.mc.testing.junit.server.FakeDedicatedServer;
import java.io.File;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.block.BlockState;
import net.minecraft.profiler.Profiler;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameType;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.listener.IChunkStatusListener;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.storage.WorldInfo;

/**
 * Version of {@link ServerWorld} for unit testing.
 *
 * <p>
 * Worlds are normally created through
 * {@link com.builtbroken.mc.testing.junit.TestManager#getWorld(int)}, or
 * through the {@code newWorld} factory methods. A world is backed by a
 * {@link FakeDedicatedServer} and a {@link FakeWorldSaveHandler}, uses a flat
 * world type, and runs scheduled tasks on the calling thread.
 */
public class FakeWorldServer extends ServerWorld
{

	/**
	 * Folder used as the root for fake servers and worlds, relative to the working
	 * directory ({@code run_tests} for Gradle test runs). Change it before creating
	 * servers or worlds to redirect their files.
	 */
	public static File baseFolder = new File(new File("."), "out/test/FakeWorldWithServer/");
	/**
	 * Optional hook called with the position and new state at the start of every
	 * {@link #setBlockState(BlockPos, BlockState, int)} call, before the block is
	 * changed. Tests can use it to record or reject block placements; see
	 * {@link com.builtbroken.mc.testing.junit.TestManager#lockToCenterChunk(java.util.function.Consumer)}.
	 */
	public BiConsumer<BlockPos, BlockState> setBlockCallback;

	/**
	 * Creates a world. Prefer the {@code newWorld} factory methods, which also
	 * register the world with the server.
	 *
	 * @param info
	 *            the world info used by the world
	 * @param server
	 *            the server that owns the world
	 * @param file
	 *            ignored; kept for source compatibility
	 * @param handler
	 *            the save handler for the world
	 * @param dimID
	 *            the id of a registered dimension type
	 * @param settings
	 *            ignored; the settings are expected to already be part of
	 *            {@code info}
	 * @throws IllegalArgumentException
	 *             if no dimension type is registered for {@code dimID}
	 */
	@SuppressWarnings("PMD.UnusedFormalParameter")
	public FakeWorldServer(WorldInfo info, MinecraftServer server, File file, FakeWorldSaveHandler handler, int dimID,
			WorldSettings settings)
	{
		super(server, Runnable::run, handler, info, getDimensionType(dimID), new Profiler(0L, () -> 0),
				createStatusListener());
	}

	/**
	 * Creates and initializes a fake dedicated server that stores its files in a
	 * folder named {@code name} below {@link #baseFolder}.
	 *
	 * @param name
	 *            the server folder name
	 * @return the initialized server
	 * @throws IllegalStateException
	 *             if the server fails to initialize
	 */
	public static FakeDedicatedServer createServer(String name)
	{
		return createServer(name, FakeDedicatedServer::new);
	}

	static FakeDedicatedServer createServer(String name, Function<File, FakeDedicatedServer> serverFactory)
	{
		FakeDedicatedServer server = serverFactory.apply(new File(baseFolder, name));
		if (!server.init())
		{
			throw new IllegalStateException("Failed to initialize fake server " + name);
		}
		return server;
	}

	static IChunkStatusListener createStatusListener()
	{
		return new IChunkStatusListener()
		{
			@Override
			public void start(net.minecraft.util.math.ChunkPos chunkPos)
			{
			}

			@Override
			public void statusChanged(net.minecraft.util.math.ChunkPos chunkPos, ChunkStatus status)
			{
			}

			@Override
			public void stop()
			{
			}
		};
	}

	/**
	 * Creates a new server named {@code TestServer} and an overworld (dimension 0)
	 * on it.
	 *
	 * @return the new world
	 */
	public static FakeWorldServer newWorld()
	{
		return newWorld(createServer("TestServer"), 0, "OVERWORLD");
	}

	/**
	 * Creates a new server and an overworld (dimension 0) on it, both named
	 * {@code name}.
	 *
	 * @param name
	 *            the name for the server folder and world
	 * @return the new world
	 */
	public static FakeWorldServer newWorld(String name)
	{
		return newWorld(createServer(name), 0, name);
	}

	/**
	 * Creates a flat survival world on an existing server and registers it in the
	 * server's world map.
	 *
	 * @param server
	 *            the server that will own the world
	 * @param dim
	 *            the id of a registered dimension type
	 * @param name
	 *            the world name
	 * @return the new world
	 * @throws IllegalArgumentException
	 *             if no dimension type is registered for {@code dim}
	 */
	public static FakeWorldServer newWorld(MinecraftServer server, int dim, String name)
	{
		WorldSettings settings = new WorldSettings(0, GameType.SURVIVAL, false, false, WorldType.FLAT);
		WorldInfo worldInfo = new WorldInfo(settings, name);
		FakeWorldSaveHandler handler = new FakeWorldSaveHandler(baseFolder, name, server, worldInfo);

		// Create world
		FakeWorldServer world = new FakeWorldServer(worldInfo, server, new File(baseFolder, name), handler, dim,
				settings);
		server.forgeGetWorldMap().put(world.dimension.getType(), world);
		server.markWorldsDirty();

		// Return
		return world;
	}

	private static DimensionType getDimensionType(int id)
	{
		DimensionType dimensionType = DimensionType.getById(id);
		if (dimensionType == null)
		{
			throw new IllegalArgumentException("No dimension type registered for id " + id);
		}
		return dimensionType;
	}

	/**
	 * Notifies {@link #setBlockCallback}, if set, and then places the block as
	 * normal.
	 *
	 * @param pos
	 *            the position to change
	 * @param newState
	 *            the new block state
	 * @param flags
	 *            the block update flags
	 * @return whether the block state changed
	 */
	@Override
	public boolean setBlockState(BlockPos pos, BlockState newState, int flags)
	{
		if (setBlockCallback != null)
		{
			setBlockCallback.accept(pos, newState);
		}
		return super.setBlockState(pos, newState, flags);
	}
}
