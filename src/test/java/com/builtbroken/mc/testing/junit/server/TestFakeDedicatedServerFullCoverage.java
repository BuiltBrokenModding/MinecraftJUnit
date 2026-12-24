package com.builtbroken.mc.testing.junit.server;

import net.minecraft.command.ICommandSource;
import net.minecraft.crash.CrashReport;
import net.minecraft.profiler.Snooper;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.listener.IChunkStatusListener;
import net.minecraft.world.chunk.listener.IChunkStatusListenerFactory;
import net.minecraft.util.registry.Bootstrap;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.function.Consumer;

public class TestFakeDedicatedServerFullCoverage
{
    @Test
    public void testFakePropertiesTypeChecksAndMutation()
    {
        FakeDedicatedServer.FakeProperties properties = new FakeDedicatedServer.FakeProperties();
        Assertions.assertEquals(7, properties.getIntProperty("number", 7));
        Assertions.assertEquals("default", properties.getStringProperty("text", "default"));
        Assertions.assertTrue(properties.getBooleanProperty("flag", true));

        properties.setProperty("number", Integer.valueOf(4));
        properties.setProperty("text", "value");
        properties.setProperty("flag", Boolean.FALSE);
        Assertions.assertEquals(4, properties.getIntProperty("number", 7));
        Assertions.assertEquals("value", properties.getStringProperty("text", "default"));
        Assertions.assertFalse(properties.getBooleanProperty("flag", true));
        Assertions.assertTrue(properties.hasProperty("number"));
        properties.removeProperty("number");
        Assertions.assertFalse(properties.hasProperty("number"));

        properties.setProperty("number", "wrong type");
        properties.setProperty("text", Integer.valueOf(4));
        properties.setProperty("flag", "wrong type");
        Assertions.assertEquals(7, properties.getIntProperty("number", 7));
        Assertions.assertEquals("default", properties.getStringProperty("text", "default"));
        Assertions.assertTrue(properties.getBooleanProperty("flag", true));
        properties.saveProperties();
        Assertions.assertTrue(properties.tryConvert());
    }

    @Test
    public void testInitUsesConfiguredValuesAndClampsSettings()
    {
        Bootstrap.register();
        FakeDedicatedServer.FakeProperties lowSettings = new FakeDedicatedServer.FakeProperties();
        lowSettings.setProperty("difficulty", Integer.valueOf(-4));
        lowSettings.setProperty("max-build-height", Integer.valueOf(300));
        lowSettings.setProperty("server-ip", "localhost");
        lowSettings.setProperty("level-seed", "123");
        lowSettings.setProperty("enable-query", Boolean.TRUE);
        lowSettings.setProperty("enable-rcon", Boolean.TRUE);
        ConfiguredFakeServer lowServer = new ConfiguredFakeServer("server-low-settings", lowSettings, -1);
        Assertions.assertTrue(lowServer.init());
        Assertions.assertEquals(0, lowSettings.getIntProperty("difficulty", -1));
        Assertions.assertEquals(256, lowServer.getBuildLimit());

        FakeDedicatedServer.FakeProperties highSettings = new FakeDedicatedServer.FakeProperties();
        highSettings.setProperty("difficulty", Integer.valueOf(8));
        highSettings.setProperty("max-build-height", Integer.valueOf(32));
        highSettings.setProperty("level-seed", "not-a-number");
        ConfiguredFakeServer highServer = new ConfiguredFakeServer("server-high-settings", highSettings, 25565);
        Assertions.assertTrue(highServer.init());
        Assertions.assertEquals(3, highSettings.getIntProperty("difficulty", -1));
        Assertions.assertEquals(64, highServer.getBuildLimit());

        FakeDedicatedServer.FakeProperties zeroSeedSettings = new FakeDedicatedServer.FakeProperties();
        zeroSeedSettings.setProperty("difficulty", Integer.valueOf(3));
        zeroSeedSettings.setProperty("level-seed", "0");
        ConfiguredFakeServer zeroSeedServer = new ConfiguredFakeServer("server-zero-seed", zeroSeedSettings, 25565);
        Assertions.assertTrue(zeroSeedServer.init());

        FakeDedicatedServer.FakeProperties failedConversion = new FakeDedicatedServer.FakeProperties()
        {
            @Override
            public boolean tryConvert()
            {
                return false;
            }
        };
        ConfiguredFakeServer failedServer = new ConfiguredFakeServer("server-conversion-failure", failedConversion, 25565);
        Assertions.assertFalse(failedServer.init());

        lowServer.dispose();
        highServer.dispose();
        zeroSeedServer.dispose();
        failedServer.dispose();
    }

    @Test
    public void testDefaultExceptionHandlerAndServerNoOpMethods()
    {
        Bootstrap.register();
        Consumer<String> previousHandler = FakeDedicatedServer.exceptionHandler;
        FakeDedicatedServer.exceptionHandler = FakeDedicatedServer.DEFAULT_EXCEPTION_HANDLER;
        ExposedFakeServer server = new ExposedFakeServer(new File("out/test/server-no-op-coverage"));
        try
        {
            Assertions.assertThrows(RuntimeException.class, () -> new ExplodingFakeServer().init());
            Assertions.assertEquals(12, server.getIntProperty("ignored", 12));
            Assertions.assertEquals("fallback", server.getStringProperty("ignored", "fallback"));
            Assertions.assertTrue(server.getBooleanProperty("ignored", true));
            server.setProperty("ignored", "value");
            Assertions.assertFalse(server.convertFilesForTesting());
            server.setPlayerIdleTimeout(20);
            server.fillSnooper((Snooper) null);
            server.addPendingCommand("ignored", (ICommandSource) null);
            server.executePendingCommands();
            server.saveProperties();
            Assertions.assertNull(server.addServerInfoToCrashReport((CrashReport) null));

            IChunkStatusListenerFactory factory = FakeDedicatedServer.createListenerFactory();
            IChunkStatusListener listener = factory.create(0);
            listener.start(new ChunkPos(0, 0));
            listener.statusChanged(new ChunkPos(0, 0), ChunkStatus.FULL);
            listener.stop();
        }
        finally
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