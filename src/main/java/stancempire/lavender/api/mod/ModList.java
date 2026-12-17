package stancempire.lavender.api.mod;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

public class ModList
{
    private final Map<String, LavenderMod> lavenderModList;

    public ModList()
    {
        this.lavenderModList = new HashMap<>();
    }

    public boolean hasMod(String modId)
    {
        return lavenderModList.containsKey(modId);
    }

    public LavenderMod getMod(String modId) throws NoSuchModException {
        if(!hasMod(modId))
        {
            throw new NoSuchModException(modId);
        }
        return lavenderModList.get(modId);
    }

    public void addMod(LavenderMod mod) throws ModAlreadyExistsException {
        String modId = mod.modId();
        if(hasMod(modId))
        {
            throw new ModAlreadyExistsException(modId);
        }
        lavenderModList.put(modId, mod);
    }

    public boolean isInitialised()
    {
        // Cheap way to see if any mods have been added yet
        return !lavenderModList.isEmpty();
    }

    public Stream<LavenderMod> streamModList()
    {
        return lavenderModList.values().stream();
    }
}
