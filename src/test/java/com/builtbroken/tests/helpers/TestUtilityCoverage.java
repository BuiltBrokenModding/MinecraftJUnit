package com.builtbroken.tests.helpers;

import com.builtbroken.mc.testing.junit.TestManager;
import com.builtbroken.mc.testing.junit.capability.CapabilityUtils;
import com.builtbroken.mc.testing.junit.helpers.ReflectionHelpers;
import com.builtbroken.mc.testing.junit.testers.DummyCommandSender;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.registry.Bootstrap;
import net.minecraft.util.text.StringTextComponent;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

public class TestUtilityCoverage
{
    @Test
    public void testReflectionHelpersSetFieldsAndReportFailures() throws Exception
    {
        Assertions.assertNotNull(new ReflectionHelpers());
        ReflectionTarget target = new ReflectionTarget();
        Field finalField = ReflectionTarget.class.getDeclaredField("finalValue");

        Assertions.assertSame(finalField, ReflectionHelpers.removeFinal(finalField));
        Assertions.assertFalse(Modifier.isFinal(finalField.getModifiers()));

        ReflectionHelpers.setPrivateField(ReflectionTarget.class, "value", target, "updated");
        Assertions.assertEquals("updated", target.value);
        ReflectionHelpers.setStaticField(ReflectionTarget.class, "staticValue", "updated-static");
        Assertions.assertEquals("updated-static", ReflectionTarget.staticValue);

        RuntimeException staticFailure = Assertions.assertThrows(RuntimeException.class,
                () -> ReflectionHelpers.setStaticField(ReflectionTarget.class, "missing", "value"));
        Assertions.assertTrue(staticFailure.getMessage().contains("missing"));
        Assertions.assertThrows(RuntimeException.class,
                () -> ReflectionHelpers.setPrivateField(ReflectionTarget.class, "missing", target, "value"));
    }

    @Test
    public void testCapabilityLookupAndSetupCallbacks()
    {
        Assertions.assertNull(CapabilityUtils.getCapabilityForClass(UnregisteredCapability.class));

        AtomicBoolean registered = new AtomicBoolean();
        AtomicReference<Object> capability = new AtomicReference<>(new Object());
        CapabilityUtils.setupCapability(UnregisteredCapability.class,
                ignored -> registered.set(true), capability::set);

        Assertions.assertTrue(registered.get());
        Assertions.assertNull(capability.get());
    }

    @Test
    public void testDummyCommandSenderAccessorsAndDefaults()
    {
        DummyCommandSender sender = new DummyCommandSender();
        sender.position = new Vec3d(1.0, 2.0, 3.0);

        Assertions.assertEquals("dummy", sender.getName());
        Assertions.assertTrue(sender.canUseCommand(0, "anything"));
        Assertions.assertNull(sender.getEntityWorld());
        Assertions.assertNull(sender.getServer());
        Assertions.assertEquals(new BlockPos(1, 2, 3), sender.getPosition());
        Assertions.assertSame(sender.position, sender.getPositionVector());
        Assertions.assertTrue(sender.shouldReceiveFeedback());
        Assertions.assertTrue(sender.shouldReceiveErrors());
        Assertions.assertFalse(sender.allowLogging());

        sender.sendMessage(new StringTextComponent("message"));
        Assertions.assertEquals("message", sender.pollLastMessage());
    }

    @Test
    public void testDummyCommandSenderCanUseTestManager()
    {
        Bootstrap.register();
        TestManager manager = new TestManager("dummy-command-sender", Assertions::fail);
        try
        {
            DummyCommandSender sender = new DummyCommandSender(manager);
            Assertions.assertSame(manager.getWorld(), sender.getEntityWorld());
            Assertions.assertSame(manager.getServer(), sender.getServer());
        }
        finally
        {
            manager.tearDownTest();
        }
    }

    private static class ReflectionTarget
    {
        private String value = "initial";
        private final String finalValue = "constant";
        private static String staticValue = "static";
    }

    private static class UnregisteredCapability
    {
    }
}