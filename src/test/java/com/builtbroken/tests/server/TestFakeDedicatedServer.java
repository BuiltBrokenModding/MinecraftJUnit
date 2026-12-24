package com.builtbroken.tests.server;

import com.builtbroken.mc.testing.junit.server.FakeDedicatedPlayerList;
import com.builtbroken.mc.testing.junit.server.FakeDedicatedServer;
import net.minecraft.util.registry.Bootstrap;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.File;

public class TestFakeDedicatedServer
{
    @Test
    public void testInitializationConfiguresFakeServerWithoutLoadingWorlds()
    {
        Bootstrap.register();
        FakeDedicatedServer server = new FakeDedicatedServer(new File("out/test/server-initialization"));
        try
        {
            Assertions.assertTrue(server.init());
            Assertions.assertTrue(server.getPlayerList() instanceof FakeDedicatedPlayerList);
            Assertions.assertEquals(256, server.getBuildLimit());
            Assertions.assertTrue(server.forgeGetWorldMap().isEmpty());
        }
        finally
        {
            server.dispose();
        }
    }

    @Test
    public void testSinglePlayerInitializationUsesLoopbackHostname()
    {
        Bootstrap.register();
        FakeDedicatedServer server = new SinglePlayerFakeDedicatedServer();
        try
        {
            Assertions.assertTrue(server.init());
            Assertions.assertEquals("127.0.0.1", server.getServerHostname());
        }
        finally
        {
            server.dispose();
        }
    }

    @Test
    public void testFakeServerDisablesGameplayServices()
    {
        FakeDedicatedServer server = new FakeDedicatedServer(new File("out/test/server-defaults"));

        Assertions.assertFalse(server.canStructuresSpawn());
        Assertions.assertFalse(server.isCommandBlockEnabled());
        Assertions.assertEquals(0, server.getSpawnProtectionSize());
        Assertions.assertFalse(server.getAllowNether());
        Assertions.assertFalse(server.allowSpawnMonsters());
        Assertions.assertFalse(server.isSnooperEnabled());
        Assertions.assertEquals(4, server.getOpPermissionLevel());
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