package stancempire.lavender.api;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;
import stancempire.lavender.api.common.LavenderClassLoader;
import stancempire.lavender.api.common.LavenderCommon;

import java.io.*;
import java.lang.reflect.Method;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.file.Path;
import java.util.ArrayList;

public class LavenderApi
{
    public static void main(String[] args)
    {

        Logger logger = LogUtils.getLogger();
        // TODO 2026-10-05: Find a better way to do this
        // Get game directory pre-launch
        Path gameDirectory = null;
        for(int i = 0; i < args.length; i++)
        {
            String arg = args[i];
            if(arg.equals("--gameDir"))
            {
                gameDirectory = Path.of(args[i + 1]);
            }
        }
        if(gameDirectory == null)
        {
            throw new RuntimeException("Unable to locate gameDirectory on start-up args!");
        }

        LavenderClassLoader lavenderClassLoader = LavenderCommon.COMMON_CLASS_LOADER;

        // (1) Move patched vanilla jar to the
        // start of the class path.
        // (1.1) Get existing class path
        String classPathProperty = System.getProperty("java.class.path");
        String[] classPaths = classPathProperty.split(File.pathSeparator);
        // (1.2) Filter class path and re-order as needed
        ArrayList<URL> classPathUrlList = new ArrayList<>();
        String vanillaPatchedPath = null;
        // (1.2.1) Look for vanilla patched jar and move to the start
        for(String path : classPaths)
        {
            URL pathUrl;
            try
            {
                Path pathObject = Path.of(path);
                pathUrl = pathObject.toUri().toURL();
            }
            catch(MalformedURLException e)
            {
                throw new RuntimeException();
            }
            if(path.contains("vanillaPatched") || path.contains("binApi"))
            {
                if(vanillaPatchedPath == null)
                {
                    vanillaPatchedPath = path;
                    classPathUrlList.addFirst(pathUrl);
                }
                continue;
            }
            classPathUrlList.add(pathUrl);
        }
        if(vanillaPatchedPath == null)
        {
            throw new RuntimeException("Could not find patched vanilla jar!");
        }
        // (1.3) Add class path URLs in order
        classPathUrlList.forEach(lavenderClassLoader::addUrl);
        // (3) Start game
        try
        {
            // (3.3) Get Vanilla main class
            // TODO 2026-10-03: Move this entrypoint class reference to a constant or config
            // TODO 2026-10-03: Handle the case of server main as well
            Class<?> minecraftMain = lavenderClassLoader.loadClass("net.minecraft.client.main.Main");
            Method minecraftMainMethod = minecraftMain.getMethod("main", String[].class);
            // (3.4) Run Minecraft
            try
            {
                minecraftMainMethod.invoke(null, (Object)args);
            }
            catch(Exception e)
            {
                logger.error(e.getMessage());
                throw new RuntimeException("An unhandled error occurred during Minecraft Runtime!");
            }
        }
        catch(ClassNotFoundException | NoSuchMethodException e)
        {
            logger.error("Could not find Minecraft main class or method, aborting!");
            return;
        }
    }
}
