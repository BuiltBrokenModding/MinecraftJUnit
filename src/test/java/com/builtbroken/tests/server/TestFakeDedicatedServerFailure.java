package com.builtbroken.tests.server;

import com.builtbroken.mc.testing.junit.server.FakeDedicatedServer;
import net.minecraft.util.registry.Bootstrap;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

public class TestFakeDedicatedServerFailure
{
    @Test
    public void testInitializationFailureIsNotReportedAsSuccess()
    {
        Bootstrap.register();
        Consumer<String> previousHandler = FakeDedicatedServer.exceptionHandler;
        AtomicReference<String> reportedError = new AtomicReference<>();
        FakeDedicatedServer.exceptionHandler = reportedError::set;
        try
        {
            FakeDedicatedServer server = new FailingFakeDedicatedServer();

            Assertions.assertFalse(server.init());
            Assertions.assertEquals("Failed to setup dedicated server due to error: Expected initialization failure",
                    reportedError.get());
        }
        finally
        {
            FakeDedicatedServer.exceptionHandler = previousHandler;
        }
    }

    @Test
    public void testInitializationFailurePropagatesErrorHandlerException()
    {
        Bootstrap.register();
        Consumer<String> previousHandler = FakeDedicatedServer.exceptionHandler;
        FakeDedicatedServer.exceptionHandler = message -> { throw new IllegalStateException(message); };
        try
        {
            IllegalStateException exception = Assertions.assertThrows(IllegalStateException.class,
                    () -> new FailingFakeDedicatedServer().init());

            Assertions.assertEquals("Failed to setup dedicated server due to error: Expected initialization failure",
                    exception.getMessage());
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
            FakeDedicatedServer server = new FakeDedicatedServer(new File("out/test/thread-isolation"));
            server.dispose();
            server.dispose();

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