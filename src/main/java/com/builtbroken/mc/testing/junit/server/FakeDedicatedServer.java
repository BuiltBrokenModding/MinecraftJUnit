package com.builtbroken.mc.testing.junit.server;

import com.mojang.authlib.GameProfileRepository;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import java.io.File;
import java.net.Proxy;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.advancements.Advancement;
import net.minecraft.command.ICommandSource;
import net.minecraft.crash.CrashReport;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.Items;
import net.minecraft.profiler.Snooper;
import net.minecraft.server.ServerPropertiesProvider;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.management.PlayerProfileCache;
import net.minecraft.util.NonNullList;
import net.minecraft.util.datafix.DataFixesManager;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.listener.IChunkStatusListener;
import net.minecraft.world.chunk.listener.IChunkStatusListenerFactory;
import net.minecraftforge.common.AdvancementLoadFix;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Dedicated server used by tests. It is initialized with {@link #init()} but
 * never starts a network listener or runs a server loop, so nothing loads or
 * ticks on its own; worlds are created and registered by
 * {@link com.builtbroken.mc.testing.junit.world.FakeWorldServer}.
 *
 * <p>
 * Most settings are fixed: the server reports operator level 4, disables
 * command blocks, the Nether, monster spawning and structure generation, and
 * ignores attempts to change or save properties. Use
 * {@link com.builtbroken.mc.testing.junit.TestManager#getServer()} instead of
 * constructing the server directly.
 */
public class FakeDedicatedServer extends DedicatedServer
{
	private static final String DIFFICULTY_PROPERTY = "difficulty";
	private static final int DEFAULT_DIFFICULTY = 1;
	private static final int MIN_DIFFICULTY = 0;
	private static final int MAX_DIFFICULTY = 3;
	static final Consumer<String> DEFAULT_EXCEPTION_HANDLER = message ->
	{
		throw new RuntimeException(message);
	};
	/**
	 * Receives the message when server initialization fails. This is a global,
	 * JVM-wide handler: {@link com.builtbroken.mc.testing.junit.TestManager}
	 * overwrites it with its own error handler when it creates a server. The
	 * default throws a {@link RuntimeException} with the message.
	 */
	public static Consumer<String> exceptionHandler = DEFAULT_EXCEPTION_HANDLER;

	private static final Logger logger = LogManager.getLogger();

	private static YggdrasilAuthenticationService service = new YggdrasilAuthenticationService(Proxy.NO_PROXY,
			UUID.randomUUID().toString());
	private static MinecraftSessionService sessionService = service.createMinecraftSessionService();
	private static GameProfileRepository profileRepository = service.createProfileRepository();

	private static final File CACHE = new File("usercache.json");

	/**
	 * Creates a server that stores its files in the given folder. Call
	 * {@link #init()} before using it;
	 * {@link com.builtbroken.mc.testing.junit.world.FakeWorldServer#createServer(String)}
	 * does both.
	 *
	 * @param file
	 *            the server folder; its name is used as the server name
	 */
	@SuppressWarnings(
	{"PMD.AvoidUsingHardCodedIP", "PMD.ConstructorCallsOverridableMethod"})
	public FakeDedicatedServer(File file)
	{
		super(file, new ServerPropertiesProvider(new File(file, "server.properties").toPath()),
				DataFixesManager.getDataFixer(), service, sessionService, profileRepository,
				new PlayerProfileCache(profileRepository, new File(file, CACHE.getName())), createListenerFactory(),
				file.getName());
		logger.info("Starting fake server, Nothing will load or tick");

		this.setHostname("127.0.0.1");
		this.setServerPort(25565);
		// Keep the legacy virtual getter calls made during fake-server initialization.
		this.isCommandBlockEnabled();
		this.getOpPermissionLevel();
		this.isSnooperEnabled();
		this.setBuildLimit(256);
	}

	/**
	 * Applies default settings and installs a {@link FakeDedicatedPlayerList}
	 * without starting any listener. If setup throws, the error is logged and
	 * passed to {@link #exceptionHandler}.
	 *
	 * @return {@code true} if the server is ready, {@code false} if setup failed
	 */
	@Override
	@SuppressWarnings("PMD.AvoidUsingHardCodedIP")
	public boolean init()
	{
		try
		{
			AdvancementLoadFix.buildSortedTrees(Collections.<Advancement>emptySet());
			final FakeProperties settings = createProperties();

			// Override player list
			this.setPlayerList(new FakeDedicatedPlayerList(this));

			if (this.isSinglePlayer())
			{
				this.setHostname("127.0.0.1");
			} else
			{
				this.setOnlineMode(settings.getBooleanProperty("online-mode", true));
				this.setPreventProxyConnections(settings.getBooleanProperty("prevent-proxy-connections", false));
				this.setHostname(settings.getStringProperty("server-ip", ""));
			}

			this.setCanSpawnAnimals(settings.getBooleanProperty("spawn-animals", true));
			this.setCanSpawnNPCs(settings.getBooleanProperty("spawn-npcs", true));
			this.setAllowPvp(settings.getBooleanProperty("pvp", true));
			this.setAllowFlight(settings.getBooleanProperty("allow-flight", false));
			this.setResourcePack(settings.getStringProperty("resource-pack", ""), this.loadResourcePackSHA());
			this.setMOTD(settings.getStringProperty("motd", "A Minecraft Server"));
			this.setForceGamemode(settings.getBooleanProperty("force-gamemode", false));
			this.setPlayerIdleTimeout(settings.getIntProperty("player-idle-timeout", 0));

			if (settings.getIntProperty(DIFFICULTY_PROPERTY, DEFAULT_DIFFICULTY) < MIN_DIFFICULTY)
			{
				settings.setProperty(DIFFICULTY_PROPERTY, Integer.valueOf(MIN_DIFFICULTY));
			} else if (settings.getIntProperty(DIFFICULTY_PROPERTY, DEFAULT_DIFFICULTY) > MAX_DIFFICULTY)
			{
				settings.setProperty(DIFFICULTY_PROPERTY, Integer.valueOf(MAX_DIFFICULTY));
			}

			if (!settings.tryConvert())
			{
				return false;
			} else
			{
				this.isCommandBlockEnabled();
				this.getOpPermissionLevel();
				this.isSnooperEnabled();
				this.getNetworkCompressionThreshold();
				// net.minecraftforge.fml.common.FMLCommonHandler.instance().onServerStarted();
				// this.setPlayerList(new FakeDedicatedPlayerList(this));
				this.setBuildLimit(settings.getIntProperty("max-build-height", 256));
				this.setBuildLimit((this.getBuildLimit() + 8) / 16 * 16);
				this.setBuildLimit(MathHelper.clamp(this.getBuildLimit(), 64, 256));
				settings.setProperty("max-build-height", Integer.valueOf(this.getBuildLimit()));
				PlayerProfileCache.setOnlineMode(false);

				Items.AIR.fillItemGroup(ItemGroup.SEARCH, NonNullList.create());
			}
		} catch (Exception e)
		{
			logger.error("Failed to setup fake server", e);
			exceptionHandler.accept("Failed to setup dedicated server due to error: " + e.getMessage());
			return false;
		}
		return true;
	}

	/**
	 * Ignores the property name and returns the default value.
	 *
	 * @param p_71327_1_
	 *            the property name, ignored
	 * @param p_71327_2_
	 *            the default value
	 * @return {@code p_71327_2_}
	 */
	public int getIntProperty(String p_71327_1_, int p_71327_2_)
	{
		return p_71327_2_;
	}

	/**
	 * Ignores the property name and returns the default value.
	 *
	 * @param p_71330_1_
	 *            the property name, ignored
	 * @param p_71330_2_
	 *            the default value
	 * @return {@code p_71330_2_}
	 */
	public String getStringProperty(String p_71330_1_, String p_71330_2_)
	{
		return p_71330_2_;
	}

	/**
	 * Ignores the property name and returns the default value.
	 *
	 * @param p_71332_1_
	 *            the property name, ignored
	 * @param p_71332_2_
	 *            the default value
	 * @return {@code p_71332_2_}
	 */
	public boolean getBooleanProperty(String p_71332_1_, boolean p_71332_2_)
	{
		return p_71332_2_;
	}

	/**
	 * Does nothing; properties are not stored.
	 *
	 * @param p_71328_1_
	 *            the property name, ignored
	 * @param p_71328_2_
	 *            the property value, ignored
	 */
	public void setProperty(String p_71328_1_, Object p_71328_2_)
	{
	}

	/** Does nothing; properties are never written to disk. */
	public void saveProperties()
	{
	}

	@Override
	public int getOpPermissionLevel()
	{
		return 4;
	}

	@Override
	public void setPlayerIdleTimeout(int idleTimeout)
	{
	}

	@Override
	public boolean canStructuresSpawn()
	{
		return false;
	}

	@Override
	protected boolean convertFiles()
	{
		return false;
	}

	@Override
	public boolean isCommandBlockEnabled()
	{
		return false;
	}

	@Override
	public int getSpawnProtectionSize()
	{
		return 0;
	}

	/** Adds the server info, including from theWorldServer, to the crash report. */
	@Override
	public CrashReport addServerInfoToCrashReport(CrashReport p_71230_1_)
	{
		return p_71230_1_;
	}

	@Override
	public boolean getAllowNether()
	{
		return false;
	}

	@Override
	public boolean allowSpawnMonsters()
	{
		return false;
	}

	@Override
	public void fillSnooper(Snooper playerSnooper)
	{
	}

	public boolean isSnooperEnabled()
	{
		return false;
	}

	public void addPendingCommand(String p_71331_1_, ICommandSource p_71331_2_)
	{
		// this.pendingCommandList.add(new ServerCommand(p_71331_1_, p_71331_2_));
	}

	@Override
	public void executePendingCommands()
	{
		/*
		 * while (!this.pendingCommandList.isEmpty()) { ServerCommand servercommand =
		 * (ServerCommand) this.pendingCommandList.remove(0);
		 * this.getCommandManager().executeCommand(servercommand.sender,
		 * servercommand.command); }
		 */
	}

	public void dispose()
	{
	}

	protected FakeProperties createProperties()
	{
		return new FakeProperties();
	}

	static IChunkStatusListenerFactory createListenerFactory()
	{
		return distance -> new IChunkStatusListener()
		{
			@Override
			public void start(ChunkPos chunkPos)
			{
			}

			@Override
			public void statusChanged(ChunkPos chunkPos, ChunkStatus status)
			{
			}

			@Override
			public void stop()
			{
			}
		};
	}

	protected static class FakeProperties
	{
		private final Map<String, Object> properties = new HashMap<>();

		public int getIntProperty(String key, int defaultValue)
		{
			Object value = properties.get(key);
			return value instanceof Number ? ((Number) value).intValue() : defaultValue;
		}

		public String getStringProperty(String key, String defaultValue)
		{
			Object value = properties.get(key);
			return value instanceof String ? (String) value : defaultValue;
		}

		public boolean getBooleanProperty(String key, boolean defaultValue)
		{
			Object value = properties.get(key);
			return value instanceof Boolean ? (Boolean) value : defaultValue;
		}

		public void setProperty(String key, Object value)
		{
			properties.put(key, value);
		}

		public boolean hasProperty(String key)
		{
			return properties.containsKey(key);
		}

		public void removeProperty(String key)
		{
			properties.remove(key);
		}

		public void saveProperties()
		{
		}

		public boolean tryConvert()
		{
			return true;
		}
	}
}
