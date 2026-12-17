package stancempire.lavender.api.common;

import java.net.URL;
import java.net.URLClassLoader;

public class LavenderClassLoader extends URLClassLoader
{

    public LavenderClassLoader(ClassLoader parent)
    {
        URL[] urls = {};
        super(urls, parent);
    }

    // Little hack to make this public
    public void addUrl(URL url)
    {
        super.addURL(url);
    }

}
