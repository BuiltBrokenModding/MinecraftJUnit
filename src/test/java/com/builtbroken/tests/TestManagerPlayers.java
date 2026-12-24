package com.builtbroken.tests;

import com.builtbroken.mc.testing.junit.TestManager;
import com.builtbroken.mc.testing.junit.testers.TestPlayer;
import com.mojang.authlib.GameProfile;
import net.minecraft.util.registry.Bootstrap;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.UUID;

public class TestManagerPlayers
{
    @Test
    public void testPlayerCacheIncludesWorld()
    {
        Bootstrap.register();
        TestManager manager = new TestManager("player-cache", Assertions::fail);
        try
        {
            GameProfile profile = new GameProfile(UUID.randomUUID(), "world-cache-test");
            TestPlayer overworldPlayer = manager.getPlayer(0, profile);
            TestPlayer endPlayer = manager.getPlayer(1, profile);

            Assertions.assertSame(overworldPlayer, manager.getPlayer(0, profile));
            Assertions.assertNotSame(overworldPlayer, endPlayer);
            Assertions.assertSame(manager.getWorld(0), overworldPlayer.getEntityWorld());
            Assertions.assertSame(manager.getWorld(1), endPlayer.getEntityWorld());
        }
        finally
        {
            manager.tearDownTest();
        }
    }

    @Test
    public void testNullProfileCacheIncludesWorld()
    {
        Bootstrap.register();
        TestManager manager = new TestManager("null-player-cache", Assertions::fail);
        try
        {
            TestPlayer overworldPlayer = manager.getPlayer(0, null);
            TestPlayer endPlayer = manager.getPlayer(1, null);

            Assertions.assertNotSame(overworldPlayer, endPlayer);
        }
        finally
        {
            manager.tearDownTest();
        }
    }
}