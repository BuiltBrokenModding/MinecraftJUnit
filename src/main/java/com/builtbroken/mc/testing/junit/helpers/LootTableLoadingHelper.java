package com.builtbroken.mc.testing.junit.helpers;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minecraft.profiler.Profiler;
import net.minecraft.resources.FolderPack;
import net.minecraft.resources.IFutureReloadListener;
import net.minecraft.resources.ResourcePackType;
import net.minecraft.resources.SimpleReloadableResourceManager;
import net.minecraft.resources.VanillaPack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.storage.loot.LootTableManager;
import net.minecraft.world.storage.loot.LootTables;

/**
 * Loads vanilla or datapack loot table JSON files into a server for tests.
 *
 * <p>
 * Argument validation uses Java {@code assert} statements, so invalid arguments
 * raise {@link AssertionError} only when assertions are enabled ({@code -ea});
 * Gradle's {@code test} task enables them by default. With assertions disabled,
 * a {@code null} argument fails later with a {@link NullPointerException}
 * instead.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class LootTableLoadingHelper
{
	private static final IFutureReloadListener.IStage RELOAD_STAGE = new IFutureReloadListener.IStage()
	{
		@Override
		public <T> CompletableFuture<T> markCompleteAwaitingOthers(T backgroundResult)
		{
			return CompletableFuture.completedFuture(backgroundResult);
		}
	};

	/**
	 * Loads all vanilla loot tables into the server.
	 *
	 * @param server
	 *            the server whose loot table manager is reloaded
	 * @return the number of loaded loot tables, excluding the built-in empty table
	 */
	public static int loadVanillaLootTables(MinecraftServer server)
	{
		assert server != null : "server";

		SimpleReloadableResourceManager resourceManager = new SimpleReloadableResourceManager(
				ResourcePackType.SERVER_DATA, Thread.currentThread());
		resourceManager.addResourcePack(new VanillaPack("minecraft"));
		return reloadLootTables(server.getLootTableManager(), resourceManager);
	}

	/**
	 * Loads all loot tables below {@code data/<namespace>/loot_tables} in the
	 * supplied resource-pack root directory, without loading vanilla loot tables.
	 *
	 * @param server
	 *            the server whose loot table manager is reloaded
	 * @param resourcePackRoot
	 *            the root directory of the resource pack
	 * @return the number of loaded loot tables, excluding the built-in empty table
	 * @throws IOException
	 *             if the resource pack cannot be opened or read
	 */
	public static int loadLootTables(MinecraftServer server, Path resourcePackRoot) throws IOException
	{
		assert server != null : "server";
		assert resourcePackRoot != null : "resourcePackRoot";
		assert Files.isDirectory(resourcePackRoot) : "Resource-pack path is not a directory: " + resourcePackRoot;

		SimpleReloadableResourceManager resourceManager = new SimpleReloadableResourceManager(
				ResourcePackType.SERVER_DATA, Thread.currentThread());
		try (FolderPack resourcePack = new FolderPack(resourcePackRoot.toFile()))
		{
			resourceManager.addResourcePack(resourcePack);
			return reloadLootTables(server.getLootTableManager(), resourceManager);
		}
	}

	private static int reloadLootTables(LootTableManager lootTableManager,
			SimpleReloadableResourceManager resourceManager)
	{
		Profiler profiler = new Profiler(0L, () -> 0);
		lootTableManager.reload(RELOAD_STAGE, resourceManager, profiler, profiler, Runnable::run, Runnable::run).join();
		return (int) lootTableManager.getLootTableKeys().stream().filter(id -> !LootTables.EMPTY.equals(id)).count();
	}
}
