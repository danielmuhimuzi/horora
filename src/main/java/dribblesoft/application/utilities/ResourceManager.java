/*
 * Decompiled with CFR 0.152.
 */
package dribblesoft.application.utilities;

import java.net.URL;

public class ResourceManager {
    public static URL getResourceURL(String resourcePath) {
        URL url = ResourceManager.class.getClassLoader().getResource(resourcePath);
        if (url == null) {
            throw new IllegalArgumentException("Resource not found: " + resourcePath);
        }
        return url;
    }

    public static String getResourceURLStr(String resourcePath) {
        return ResourceManager.getResourceURL(resourcePath).toString();
    }
}
