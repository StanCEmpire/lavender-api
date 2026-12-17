package stancempire.lavender.api.common;

import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import org.slf4j.Logger;
import stancempire.lavender.api.client.LavenderClient;
import stancempire.lavender.api.mod.LavenderModInterface;
import stancempire.lavender.api.mod.ModLoader;

import java.io.File;

public class CommonLifecycleHooks
{
    private static final Logger logger = LogUtils.getLogger();

    public static void onGameStart(GameDistribution distribution, File gameDirectory)
    {
        switch(distribution)
        {
            // Keep these separate for now
            // so that client/server specific
            // logic can be considered in
            // future
            case SERVER_DEDICATED ->
            {
                File modDirectory = new File("");
                LavenderCommon.COMMON_MOD_LOADER.loadMods(modDirectory);
                LavenderCommon.COMMON_MOD_LOADER.streamMods().forEach(
                    mod -> {
                        mod.modInterface().initialiseCommon();
                    }
                );
            }
            case CLIENT ->
            {
                File modDirectory = Minecraft.getInstance().gameDirectory.toPath().resolve("mods").toFile();
                LavenderCommon.COMMON_MOD_LOADER.loadMods(modDirectory);
                LavenderCommon.COMMON_MOD_LOADER.streamMods().forEach(
                        mod -> {
                            mod.modInterface().initialiseCommon();
                        }
                );
                LavenderClient.CLIENT_MOD_LOADER.loadMods(modDirectory);
                LavenderClient.CLIENT_MOD_LOADER.streamMods().forEach(
                        mod -> {
                            mod.modInterface().initialiseCommon();
                            mod.modInterface().initialiseClient();
                        }
                );
            }
            // Nothing to do here, client and integrated
            // server need not both load mods. Integrated
            // server needs no special handling.
            default ->
            {

            }
        }
    }
}
