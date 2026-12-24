package com.builtbroken.mc.testing.junit.server;

import java.io.File;
import java.util.function.Consumer;
import net.minecraft.command.ICommandSource;
import net.minecraft.crash.CrashReport;
import net.minecraft.profiler.Snooper;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.registry.Bootstrap;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.listener.IChunkStatusListener;
import net.minecraft.world.chunk.listener.IChunkStatusListenerFactory;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class TestFakeDedicatedServerFullCoverage
{
	private static final String NUMBER_PROPERTY = "number";
	private static final String TEXT_PROPERTY = "text";
	private static final String FLAG_PROPERTY = "flag";
	private static final String DEFAULT_VALUE = "default";
	private static final String DIFFICULTY_PROPERTY = "difficulty";
	private static final String IGNORED_PROPERTY = "ignored";

	@Test
	void testFakePropertiesTypeChecksAndMutation()
	{
		FakeDedicatedServer.FakeProperties properties = new FakeDedicatedServer.FakeProperties();
		Assertions.assertEquals(7, properties.getIntProperty(NUMBER_PROPERTY, 7));
		Assertions.assertEquals(DEFAULT_VALUE, properties.getStringProperty(TEXT_PROPERTY, DEFAULT_VALUE));
		Assertions.assertTrue(properties.getBooleanProperty(FLAG_PROPERTY, true));

		properties.setProperty(NUMBER_PROPERTY, Integer.valueOf(4));
		properties.setProperty(TEXT_PROPERTY, "value");
		properties.setProperty(FLAG_PROPERTY, Boolean.FALSE);
		Assertions.assertEquals(4, properties.getIntProperty(NUMBER_PROPERTY, 7));
		Assertions.assertEquals("value", properties.getStringProperty(TEXT_PROPERTY, DEFAULT_VALUE));
		Assertions.assertFalse(properties.getBooleanProperty(FLAG_PROPERTY, true));
		Assertions.assertTrue(properties.hasProperty(NUMBER_PROPERTY));
		properties.removeProperty(NUMBER_PROPERTY);
		Assertions.assertFalse(properties.hasProperty(NUMBER_PROPERTY));

		properties.setProperty(NUMBER_PROPERTY, "wrong type");
		properties.setProperty(TEXT_PROPERTY, Integer.valueOf(4));
		properties.setProperty(FLAG_PROPERTY, "wrong type");
		Assertions.assertEquals(7, properties.getIntProperty(NUMBER_PROPERTY, 7));
		Assertions.assertEquals(DEFAULT_VALUE, properties.getStringProperty(TEXT_PROPERTY, DEFAULT_VALUE));
		Assertions.assertTrue(properties.getBooleanProperty(FLAG_PROPERTY, true));
		properties.saveProperties();
		Assertions.assertTrue(properties.tryConvert());
	}

	@Test
	@SuppressWarnings(
	{"PMD.CloseResource", "PMD.DataflowAnomalyAnalysis"})
	void testInitUsesConfiguredValuesAndClampsSettings()
	{
		Bootstrap.register();
		FakeDedicatedServer.FakeProperties lowSettings = new FakeDedicatedServer.FakeProperties();
		lowSettings.setProperty(DIFFICULTY_PROPERTY, Integer.valueOf(-4));
		lowSettings.setProperty("max-build-height", Integer.valueOf(300));
		lowSettings.setProperty("server-ip", "localhost");
		lowSettings.setProperty("level-seed", "123");
		lowSettings.setProperty("enable-query", Boolean.TRUE);
		lowSettings.setProperty("enable-rcon", Boolean.TRUE);
		ConfiguredFakeServer lowServer = new ConfiguredFakeServer("server-low-settings", lowSettings, -1);
		Assertions.assertTrue(lowServer.init());
		Assertions.assertEquals(0, lowSettings.getIntProperty(DIFFICULTY_PROPERTY, -1));
		Assertions.assertEquals(256, lowServer.getBuildLimit());

		FakeDedicatedServer.FakeProperties highSettings = new FakeDedicatedServer.FakeProperties();
		highSettings.setProperty(DIFFICULTY_PROPERTY, Integer.valueOf(8));
		highSettings.setProperty("max-build-height", Integer.valueOf(32));
		highSettings.setProperty("level-seed", "not-a-number");
		ConfiguredFakeServer highServer = new ConfiguredFakeServer("server-high-settings", highSettings, 25565);
		Assertions.assertTrue(highServer.init());
		Assertions.assertEquals(3, highSettings.getIntProperty(DIFFICULTY_PROPERTY, -1));
		Assertions.assertEquals(64, highServer.getBuildLimit());

		FakeDedicatedServer.FakeProperties zeroSeedSettings = new FakeDedicatedServer.FakeProperties();
		zeroSeedSettings.setProperty(DIFFICULTY_PROPERTY, Integer.valueOf(3));
		zeroSeedSettings.setProperty("level-seed", "0");
		ConfiguredFakeServer zeroSeedServer = new ConfiguredFakeServer("server-zero-seed", zeroSeedSettings, 25565);
		Assertions.assertTrue(zeroSeedServer.init());

		ConfiguredFakeServer failedServer = new ConfiguredFakeServer("server-conversion-failure",
				new FakeDedicatedServer.FakeProperties()
				{
					@Override
					public boolean tryConvert()
					{
						return false;
					}
				}, 25565);
		Assertions.assertFalse(failedServer.init());

		lowServer.dispose();
		highServer.dispose();
		zeroSeedServer.dispose();
		failedServer.dispose();
	}

	@Test
	@SuppressWarnings("PMD.CloseResource")
	void testDefaultExceptionHandlerAndServerNoOpMethods()
	{
		Bootstrap.register();
		Consumer<String> previousHandler = FakeDedicatedServer.exceptionHandler;
		FakeDedicatedServer.exceptionHandler = FakeDedicatedServer.DEFAULT_EXCEPTION_HANDLER;
		ExposedFakeServer server = new ExposedFakeServer(new File("out/test/server-no-op-coverage"));
		try
		{
			Assertions.assertThrows(RuntimeException.class, () -> new ExplodingFakeServer().init());
			Assertions.assertEquals(12, server.getIntProperty(IGNORED_PROPERTY, 12));
			Assertions.assertEquals("fallback", server.getStringProperty(IGNORED_PROPERTY, "fallback"));
			Assertions.assertTrue(server.getBooleanProperty(IGNORED_PROPERTY, true));
			server.setProperty(IGNORED_PROPERTY, "value");
			Assertions.assertFalse(server.convertFilesForTesting());
			server.setPlayerIdleTimeout(20);
			server.fillSnooper((Snooper) null);
			server.addPendingCommand(IGNORED_PROPERTY, (ICommandSource) null);
			server.executePendingCommands();
			server.saveProperties();
			Assertions.assertNull(server.addServerInfoToCrashReport((CrashReport) null));

			IChunkStatusListenerFactory factory = FakeDedicatedServer.createListenerFactory();
			IChunkStatusListener listener = factory.create(0);
			listener.start(new ChunkPos(0, 0));
			listener.statusChanged(new ChunkPos(0, 0), ChunkStatus.FULL);
			listener.stop();
		} finally
		{
			server.dispose();
			FakeDedicatedServer.exceptionHandler = previousHandler;
		}
	}

	private static class ConfiguredFakeServer extends FakeDedicatedServer
	{
		private final FakeProperties properties;
		private final int port;

		private ConfiguredFakeServer(String name, FakeProperties properties, int port)
		{
			super(new File("out/test", name));
			this.properties = properties;
			this.port = port;
		}

		@Override
		protected FakeProperties createProperties()
		{
			return properties;
		}

		@Override
		public int getServerPort()
		{
			return port;
		}

		@Override
		public boolean isSinglePlayer()
		{
			return false;
		}
	}

	private static class ExposedFakeServer extends FakeDedicatedServer
	{
		private ExposedFakeServer(File file)
		{
			super(file);
		}

		private boolean convertFilesForTesting()
		{
			return convertFiles();
		}
	}

	private static class ExplodingFakeServer extends FakeDedicatedServer
	{
		private ExplodingFakeServer()
		{
			super(new File("out/test/server-exploding-settings"));
		}

		@Override
		protected FakeProperties createProperties()
		{
			return new FakeProperties()
			{
				@Override
				public boolean getBooleanProperty(String key, boolean defaultValue)
				{
					throw new IllegalStateException("expected initialization failure");
				}
			};
		}
	}
}
