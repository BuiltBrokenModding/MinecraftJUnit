package com.builtbroken.mc.testing.junit;

import com.builtbroken.mc.testing.junit.server.FakeDedicatedServer;
import com.builtbroken.mc.testing.junit.testers.TestPlayer;
import com.builtbroken.mc.testing.junit.world.FakeWorldServer;
import com.mojang.authlib.GameProfile;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Bootstrap;

/**
 * Entry point for tests: lazily creates and caches a
 * {@link FakeDedicatedServer}, {@link FakeWorldServer worlds} and
 * {@link TestPlayer players}, and cleans them up again.
 *
 * <p>
 * A typical test class keeps one manager in a static field, calls
 * {@link #cleanupBetweenTests()} after each test, and calls
 * {@link #tearDownTest()} once after all tests. Nothing is created until it is
 * first requested; the server is created (and Minecraft's {@code Bootstrap}
 * registered) on the first call to {@link #getServer()}, and each world on the
 * first call to {@link #getWorld(int)} or {@link #initWorld(int)}.
 *
 * <p>
 * This class is not thread-safe; use a separate manager per test thread.
 * Managers created with different names use different server folders below
 * {@link FakeWorldServer#baseFolder}.
 */
@SuppressWarnings("PMD.TestClassWithoutTestCases")
public class TestManager
{
	private final Map<Integer, FakeWorldServer> worlds = new HashMap<>();
	private final Map<Integer, Map<GameProfile, TestPlayer>> players = new HashMap<>();
	private FakeDedicatedServer server;

	private final String name;
	private final Consumer<String> errorHandler;

	/** Used to wrap worlds, useful for setting up mockito spies */
	private Function<FakeWorldServer, FakeWorldServer> worldWrapper;
	/** Used to wrap worlds, useful for setting up mockito spies */
	private Function<TestPlayer, TestPlayer> playerWrapper;

	/**
	 * Creates a manager. No server or world is created until requested.
	 *
	 * @param name
	 *            the name used for the server folder and for every world created by
	 *            this manager
	 * @param errorHandler
	 *            receives error messages reported by the fake server. It is stored
	 *            in the global {@link FakeDedicatedServer#exceptionHandler} when
	 *            the server is first created, replacing any previous handler;
	 *            passing {@code Assertions::fail} makes server errors fail the test
	 */
	public TestManager(String name, Consumer<String> errorHandler)
	{
		this.name = name;
		this.errorHandler = errorHandler;
	}

	/**
	 * Sets a function applied to every world this manager creates after this call,
	 * for example to wrap it in a Mockito spy. Worlds that already exist are not
	 * wrapped. The wrapped instance is what {@link #getWorld(int)} returns.
	 *
	 * @param worldWrapper
	 *            the function that receives a new world and returns the instance to
	 *            use; {@code null} disables wrapping
	 * @return this manager
	 */
	public TestManager withWorldWrapper(Function<FakeWorldServer, FakeWorldServer> worldWrapper)
	{
		this.worldWrapper = worldWrapper;
		return this;
	}

	/**
	 * Sets a function applied to every player this manager creates after this call,
	 * for example to wrap it in a Mockito spy. Players that already exist are not
	 * wrapped. The wrapped instance is what {@link #getPlayer(int, GameProfile)}
	 * returns.
	 *
	 * @param wrapper
	 *            the function that receives a new player and returns the instance
	 *            to use; {@code null} disables wrapping
	 * @return this manager
	 */
	public TestManager withPlayerWrapper(Function<TestPlayer, TestPlayer> wrapper)
	{
		this.playerWrapper = wrapper;
		return this;
	}

	/**
	 * Gets the fake server, creating it on first use. Creating the server registers
	 * Minecraft's bootstrap data and installs this manager's error handler.
	 *
	 * @return the shared server for this manager
	 * @throws IllegalStateException
	 *             if the server fails to initialize
	 */
	public FakeDedicatedServer getServer()
	{
		if (server == null)
		{
			Bootstrap.register();
			FakeDedicatedServer.exceptionHandler = errorHandler;

			server = FakeWorldServer.createServer(name);
		}
		return server;
	}

	/**
	 * Gets the world with id 0 (the overworld).
	 *
	 * @return the overworld, created if needed
	 * @deprecated use {@link #getWorld(int)} with an explicit id
	 */
	@Deprecated
	public FakeWorldServer getWorld()
	{
		return getWorld(0);
	}

	/**
	 * Gets the world for a dimension id, creating and registering it on first use.
	 *
	 * @param id
	 *            the id of a registered dimension type
	 * @return the world, wrapped by the world wrapper if one was set when it was
	 *         created
	 * @throws IllegalArgumentException
	 *             if no dimension type is registered for the id
	 */
	public FakeWorldServer getWorld(int id)
	{
		initWorld(id);
		return worlds.get(id);
	}

	/**
	 * Creates and registers the world for a dimension id if it does not exist yet.
	 * Does nothing if the world already exists.
	 *
	 * @param id
	 *            the id of a registered dimension type
	 */
	@SuppressWarnings("PMD.CloseResource")
	public void initWorld(int id)
	{
		if (!worlds.containsKey(id))
		{
			final FakeWorldServer world = FakeWorldServer.newWorld(getServer(), id, name);
			worlds.put(id, worldWrapper != null ? worldWrapper.apply(world) : world);
		}
	}

	/**
	 * Gets the default player in world 0.
	 *
	 * @return the player created with the default profile
	 * @deprecated use {@link #getPlayer(int, GameProfile)} with an explicit world
	 *             id
	 */
	@Deprecated
	public TestPlayer getPlayer()
	{
		return getPlayer(0, null);
	}

	/**
	 * Gets the player for a world and profile, creating it on first use. Players
	 * are cached per world and profile until {@link #cleanupBetweenTests()}.
	 *
	 * @param worldId
	 *            the id of the world the player belongs to; the world is created if
	 *            needed
	 * @param profile
	 *            the profile of the player, or {@code null} for the default
	 *            {@code [UNIT_TESTER]} profile
	 * @return the player, wrapped by the player wrapper if one was set when it was
	 *         created
	 */
	public TestPlayer getPlayer(int worldId, GameProfile profile)
	{
		Map<GameProfile, TestPlayer> worldPlayers = players.computeIfAbsent(worldId, key -> new HashMap<>());
		if (!worldPlayers.containsKey(profile))
		{
			final TestPlayer player = new TestPlayer(getServer(), getWorld(worldId), profile);
			worldPlayers.put(profile, playerWrapper != null ? playerWrapper.apply(player) : player);
		}
		return worldPlayers.get(profile);
	}

	/**
	 * Destroys everything at the end of the test: cleans up worlds and players and
	 * then disposes the server. Call it once, typically from an after-all method.
	 * Use {@link #cleanupBetweenTests()} to keep the server for further tests.
	 * Calling this method creates the server if it does not exist yet.
	 */
	public void tearDownTest()
	{
		cleanupBetweenTests();
		getServer().dispose();
		cleanupBetweenTests();
	}

	/**
	 * Cleans up data between tests while keeping the server running. Resets and
	 * forgets every cached player, and unregisters and forgets every cached world,
	 * so the next request creates fresh instances. Calling this method creates the
	 * server if it does not exist yet.
	 */
	public void cleanupBetweenTests()
	{
		players.values().forEach(worldPlayers -> worldPlayers.values().forEach(TestPlayer::reset));
		players.clear();

		worlds.values().forEach(world -> getServer().forgeGetWorldMap().remove(world.dimension.getType()));
		getServer().markWorldsDirty();
		worlds.clear();
	}

	/**
	 * Fills the center chunk (x and z from 0 to 15, y from 0 to 255) of world 0
	 * with air so each test starts from a known state.
	 */
	@SuppressWarnings("PMD.DataflowAnomalyAnalysis")
	public void clearCenterChunk()
	{
		// Clear chunk to make sure each test is valid
		final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(0, 0, 0);
		for (int x = 0; x < 16; x++)
		{
			for (int z = 0; z < 16; z++)
			{
				for (int y = 0; y < 256; y++)
				{
					pos.setPos(x, y, z);
					getWorld().setBlockState(pos, Blocks.AIR.getDefaultState(), 3);
				}
			}
		}
	}

	/**
	 * Makes world 0 report every block placement outside the center chunk (x and z
	 * from 0 to 15) or outside the world height. This replaces the world's
	 * {@link FakeWorldServer#setBlockCallback}, and it applies only to the world
	 * instance that exists now, so call it again after
	 * {@link #cleanupBetweenTests()}.
	 *
	 * @param fail
	 *            receives a description of each out-of-bounds placement, for
	 *            example {@code Assertions::fail}
	 */
	public void lockToCenterChunk(Consumer<String> fail)
	{
		// Limits block placements to inside our clean area so we can ensure each test
		// case is valid
		getWorld().setBlockCallback = (pos, state) ->
		{
			if (pos.getX() < 0 || pos.getX() > 15 || pos.getZ() < 0 || pos.getZ() > 15)
			{
				fail.accept("Placed block outside cleanup area: " + pos);
			} else if (pos.getY() < 0 || pos.getY() >= getWorld().getHeight())
			{
				fail.accept("Placed block outside map area: " + pos);
			}
		};
	}
}
