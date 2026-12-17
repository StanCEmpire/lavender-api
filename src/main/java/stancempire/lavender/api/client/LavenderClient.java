package stancempire.lavender.api.client;

import stancempire.lavender.api.common.LavenderCommon;
import stancempire.lavender.api.event.LavenderEventManager;
import stancempire.lavender.api.mod.ModLoader;

public class LavenderClient
{
    public static final ModLoader CLIENT_MOD_LOADER = new ModLoader(LavenderCommon.COMMON_CLASS_LOADER);
    public static final LavenderEventManager CLIENT_EVENT_MANAGER = new LavenderEventManager();
}
