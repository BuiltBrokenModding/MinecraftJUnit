package com.builtbroken.mc.testing.junit.helpers;

import com.builtbroken.mc.testing.junit.TestManager;
import com.builtbroken.mc.testing.junit.testers.TestPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.registry.Bootstrap;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class TestCraftingContainerCoverage
{
    @Test
    public void testContainerInteractionAndEmptyTransfer()
    {
        Bootstrap.register();
        TestManager manager = new TestManager("crafting-container", Assertions::fail);
        try
        {
            TestPlayer player = manager.getPlayer();
            TestCraftingContainer container = new TestCraftingContainer(player);

            Assertions.assertTrue(container.canInteractWith(player));
            Assertions.assertFalse(container.canInteractWith(null));
            Assertions.assertSame(ItemStack.EMPTY, container.transferStackInSlot(player, 0));
        }
        finally
        {
            manager.tearDownTest();
        }
    }
}