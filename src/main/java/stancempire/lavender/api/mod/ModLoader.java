package stancempire.lavender.api.mod;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import stancempire.lavender.api.common.LavenderClassLoader;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.InvocationTargetException;
import java.net.URL;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.stream.Stream;

public class ModLoader
{
    private final ModList modList;
    private final LavenderClassLoader classLoader;

    public ModLoader(LavenderClassLoader classLoader)
    {
        this.modList = new ModList();
        this.classLoader = classLoader;
    }

    public void loadMods(File modDirectory)
    {
        if(modList.isInitialised())
        {
            throw new RuntimeException("Cannot load mods more than once!");
        }
        File[] files = modDirectory.listFiles();
        if(files == null)
        {
            return;
        }
        for(File file : files)
        {
            if(!file.toPath().endsWith(".jar"))
            {
                continue;
            }
            // Grab internal JSON, create LavenderMod instance, add to list
            try(JarFile modJar = new JarFile(file))
            {
                // Find Mod Info
                JarEntry modInfoJsonJarEntry = modJar.getJarEntry("META-INF/lavenderMod.json");
                if(modInfoJsonJarEntry == null)
                {
                    // throw invalid mod exception
                }
                InputStream modInfoJsonInputStream = modJar.getInputStream(modInfoJsonJarEntry);
                // Read Mod Info
                InputStreamReader modInfoJsonInputStreamReader = new InputStreamReader(modInfoJsonInputStream);
                Gson gson = new Gson();
                JsonObject modInfo = gson.fromJson(modInfoJsonInputStreamReader, JsonObject.class);
                // Construct Mod Object
                JsonElement modIdElement = modInfo.get("mod_id");
                JsonElement modInterfaceElement = modInfo.get("mod_interface");

                if(modIdElement == null || modInterfaceElement == null)
                {
                    // throw invalid mod exception
                }
                String modId = modIdElement.getAsString();
                String modInterface = modInterfaceElement.getAsString();
                try
                {
                    Class<?> modInterfaceClass = this.getClass().getClassLoader().loadClass(modInterface);
                    if (!LavenderModInterface.class.isAssignableFrom(modInterfaceClass))
                    {
                        // throw
                    }
                    LavenderModInterface modInterfaceObject = (LavenderModInterface)modInterfaceClass.getConstructor((Class<?>)null).newInstance();

                    LavenderMod mod = new LavenderMod(
                        modId,
                        modInterfaceObject
                    );
                    try
                    {
                        modList.addMod(mod);
                        URL jarUrl = file.toPath().toUri().toURL();
                        classLoader.addUrl(jarUrl);
                    }
                    catch(ModAlreadyExistsException exception)
                    {

                    }
                }
                catch(ClassNotFoundException | NoSuchMethodException | InstantiationException | IllegalAccessException |
                      InvocationTargetException exception)
                {

                }
            }
            catch(IOException e)
            {

            }
        }
    }

    public Stream<LavenderMod> streamMods()
    {
        return modList.streamModList();
    }
}
