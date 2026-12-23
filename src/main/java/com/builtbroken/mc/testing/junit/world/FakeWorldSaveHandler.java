package com.builtbroken.mc.testing.junit.world;

import net.minecraft.nbt.CompoundNBT;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.datafix.DataFixesManager;
import net.minecraft.world.storage.SaveHandler;
import net.minecraft.world.storage.SessionLockException;
import net.minecraft.world.storage.WorldInfo;

import java.io.File;

/**
 * Created by Dark on 8/23/2015.
 */
public class FakeWorldSaveHandler extends SaveHandler
{
    private final WorldInfo info;

    public FakeWorldSaveHandler(WorldInfo info)
    {
        this(new File("."), "data", null, info);
    }

    public FakeWorldSaveHandler(File saveDirectory, String name, MinecraftServer server, WorldInfo info)
    {
        super(saveDirectory, name, server, DataFixesManager.getDataFixer());
        this.info = info;
    }

    @Override
    public WorldInfo loadWorldInfo()
    {
        return info;
    }

    @Override
    public void checkSessionLock() throws SessionLockException
    {

    }

    @Override
    public void saveWorldInfoWithPlayer(WorldInfo worldInfo, CompoundNBT playerData)
    {

    }

    @Override
    public void saveWorldInfo(WorldInfo p_75761_1_)
    {

    }
}
