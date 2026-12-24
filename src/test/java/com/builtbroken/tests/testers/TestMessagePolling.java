package com.builtbroken.tests.testers;

import com.builtbroken.mc.testing.junit.TestManager;
import com.builtbroken.mc.testing.junit.testers.DummyCommandSender;
import com.builtbroken.mc.testing.junit.testers.TestPlayer;
import net.minecraft.util.registry.Bootstrap;
import net.minecraft.util.text.StringTextComponent;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class TestMessagePolling
{
    @Test
    public void testDummySenderPollsNewestMessageAndHandlesEmptyQueue()
    {
        DummyCommandSender sender = new DummyCommandSender();
        Assertions.assertNull(sender.pollLastMessage());
        sender.sendMessage(new StringTextComponent("older"));
        sender.sendMessage(new StringTextComponent("newer"));

        Assertions.assertEquals("newer", sender.pollLastMessage());
        Assertions.assertEquals("older", sender.pollLastMessage());
        Assertions.assertNull(sender.pollLastMessage());
    }

    @Test
    public void testPlayerPollsNewestMessageAndHandlesEmptyQueue()
    {
        Bootstrap.register();
        TestManager manager = new TestManager("message-polling", Assertions::fail);
        try
        {
            TestPlayer player = manager.getPlayer();
            Assertions.assertNull(player.pollLastMessage());
            player.sendMessage(new StringTextComponent("older"));
            player.sendMessage(new StringTextComponent("newer"));

            Assertions.assertEquals("newer", player.pollLastMessage());
            Assertions.assertEquals("older", player.pollLastMessage());
            Assertions.assertNull(player.pollLastMessage());
        }
        finally
        {
            manager.tearDownTest();
        }
    }
}