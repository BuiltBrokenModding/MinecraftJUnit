package com.builtbroken.tests.server;

import com.builtbroken.mc.testing.junit.server.FakeDedicatedServer;
import net.minecraft.util.registry.Bootstrap;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.concurrent.CountDownLatch;
import java.util.function.Consumer;

public class TestFakeDedicatedServerFailure
{
    @Test
    public void testInitializationFailureIsNotReportedAsSuccess()
    {
        Bootstrap.register();
        Consumer<String> previousHandler = FakeDedicatedServer.exceptionHandler;
        FakeDedicatedServer.exceptionHandler = message -> { };
        try
        {
            FakeDedicatedServer server = new FailingFakeDedicatedServer();

            Assertions.assertFalse(server.init());
        }
        finally
        {
            FakeDedicatedServer.exceptionHandler = previousHandler;
        }
    }

    @Test
    public void testConstructorDoesNotStopUnrelatedServerNamedThread() throws InterruptedException
    {
        CountDownLatch releaseThread = new CountDownLatch(1);
        Thread unrelatedThread = new Thread(() ->
        {
            try
            {
                releaseThread.await();
            }
            catch (InterruptedException e)
            {
                Thread.currentThread().interrupt();
            }
        }, "Server Infinisleeper");
        unrelatedThread.setDaemon(true);
        unrelatedThread.start();

        try
        {
            new FakeDedicatedServer(new File("out/test/thread-isolation"));

            Assertions.assertTrue(unrelatedThread.isAlive());
        }
        finally
        {
            releaseThread.countDown();
            unrelatedThread.join(1000);
        }
    }

    private static class FailingFakeDedicatedServer extends FakeDedicatedServer
    {
        private FailingFakeDedicatedServer()
        {
            super(new File("out/test/server-init-failure"));
        }

        @Override
        public boolean isSinglePlayer()
        {
            throw new IllegalStateException("Expected initialization failure");
        }
    }
}