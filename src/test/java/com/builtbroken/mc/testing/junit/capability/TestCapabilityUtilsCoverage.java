package com.builtbroken.mc.testing.junit.capability;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class TestCapabilityUtilsCoverage
{
    @Test
    public void testCapabilityLookupErrorPaths()
    {
        Assertions.assertNotNull(new CapabilityUtils());
        Assertions.assertThrows(IllegalStateException.class,
                () -> CapabilityUtils.getCapabilityForClass(UnregisteredCapability.class, "missingProvidersField"));
        Assertions.assertThrows(IllegalStateException.class,
                () -> CapabilityUtils.getCapabilityForClass(UnregisteredCapability.class, "INSTANCE"));
    }

    private static class UnregisteredCapability
    {
    }
}