package stancempire.lavender.api.common;

import stancempire.lavender.api.event.LavenderEventManager;
import stancempire.lavender.api.mod.ModLoader;

public class LavenderCommon
{
    public static final ModLoader COMMON_MOD_LOADER = new ModLoader(LavenderCommon.COMMON_CLASS_LOADER);
    public static final LavenderEventManager COMMON_EVENT_MANAGER = new LavenderEventManager();
    public static final LavenderClassLoader COMMON_CLASS_LOADER = new LavenderClassLoader(
            ClassLoader.getPlatformClassLoader()
    );
}
