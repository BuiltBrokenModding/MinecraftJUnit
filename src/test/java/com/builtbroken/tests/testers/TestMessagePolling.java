package com.builtbroken.tests.testers;

import com.builtbroken.mc.testing.junit.TestManager;
import com.builtbroken.mc.testing.junit.testers.DummyCommandSender;
import com.builtbroken.mc.testing.junit.testers.TestPlayer;
import net.minecraft.util.registry.Bootstrap;
import net.minecraft.util.text.StringTextComponent;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class TestMessagePolling
{
	private static final String OLDER_MESSAGE = "older";
	private static final String NEWER_MESSAGE = "newer";
	@Test
	void testDummySenderPollsNewestMessageAndHandlesEmptyQueue()
	{
		DummyCommandSender sender = new DummyCommandSender();
		Assertions.assertNull(sender.pollLastMessage());
		sender.sendMessage(new StringTextComponent(OLDER_MESSAGE));
		sender.sendMessage(new StringTextComponent(NEWER_MESSAGE));

		Assertions.assertEquals(NEWER_MESSAGE, sender.pollLastMessage());
		Assertions.assertEquals(OLDER_MESSAGE, sender.pollLastMessage());
		Assertions.assertNull(sender.pollLastMessage());
	}

	@Test
	void testPlayerPollsNewestMessageAndHandlesEmptyQueue()
	{
		Bootstrap.register();
		TestManager manager = new TestManager("message-polling", Assertions::fail);
		try
		{
			TestPlayer player = manager.getPlayer();
			Assertions.assertNull(player.pollLastMessage());
			player.sendMessage(new StringTextComponent(OLDER_MESSAGE));
			player.sendMessage(new StringTextComponent(NEWER_MESSAGE));

			Assertions.assertEquals(NEWER_MESSAGE, player.pollLastMessage());
			Assertions.assertEquals(OLDER_MESSAGE, player.pollLastMessage());
			Assertions.assertNull(player.pollLastMessage());
		} finally
		{
			manager.tearDownTest();
		}
	}
}
