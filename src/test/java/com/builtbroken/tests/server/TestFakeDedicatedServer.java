package com.builtbroken.tests.server;

import com.builtbroken.mc.testing.junit.server.FakeDedicatedPlayerList;
import com.builtbroken.mc.testing.junit.server.FakeDedicatedServer;
import java.io.File;
import net.minecraft.util.registry.Bootstrap;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class TestFakeDedicatedServer
{
	@Test
	// FakeDedicatedServer.dispose() is intentionally a no-op; close() invokes real
	// server shutdown.
	@SuppressWarnings("PMD.CloseResource")
	void testInitializationConfiguresFakeServerWithoutLoadingWorlds()
	{
		Bootstrap.register();
		FakeDedicatedServer server = new FakeDedicatedServer(new File("out/test/server-initialization"));
		try
		{
			Assertions.assertTrue(server.init());
			Assertions.assertTrue(server.getPlayerList() instanceof FakeDedicatedPlayerList);
			Assertions.assertEquals(256, server.getBuildLimit());
			Assertions.assertTrue(server.forgeGetWorldMap().isEmpty());
		} finally
		{
			server.dispose();
		}
	}

	@Test
	@SuppressWarnings(
	{"PMD.AvoidUsingHardCodedIP", "PMD.CloseResource"})
	void testSinglePlayerInitializationUsesLoopbackHostname()
	{
		Bootstrap.register();
		FakeDedicatedServer server = new SinglePlayerFakeDedicatedServer();
		try
		{
			Assertions.assertTrue(server.init());
			Assertions.assertEquals("127.0.0.1", server.getServerHostname());
		} finally
		{
			server.dispose();
		}
	}

	@Test
	@SuppressWarnings("PMD.CloseResource")
	void testFakeServerDisablesGameplayServices()
	{
		FakeDedicatedServer server = new FakeDedicatedServer(new File("out/test/server-defaults"));
		try
		{
			Assertions.assertFalse(server.canStructuresSpawn());
			Assertions.assertFalse(server.isCommandBlockEnabled());
			Assertions.assertEquals(0, server.getSpawnProtectionSize());
			Assertions.assertFalse(server.getAllowNether());
			Assertions.assertFalse(server.allowSpawnMonsters());
			Assertions.assertFalse(server.isSnooperEnabled());
			Assertions.assertEquals(4, server.getOpPermissionLevel());
		} finally
		{
			server.dispose();
		}
	}

	private static class SinglePlayerFakeDedicatedServer extends FakeDedicatedServer
	{
		private SinglePlayerFakeDedicatedServer()
		{
			super(new File("out/test/single-player-server-initialization"));
		}

		@Override
		public boolean isSinglePlayer()
		{
			return true;
		}
	}
}
