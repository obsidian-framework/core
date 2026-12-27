package com.obsidian.core.http;

import com.obsidian.core.core.EnvKeys;
import com.obsidian.core.core.EnvLoader;
import spark.Request;
import spark.Response;
import spark.staticfiles.StaticFilesConfiguration;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

public class StaticFileHandler
{
    private static final Set<String> DEFAULT_PATHS = Set.of(
            "assets", "public", ".well-known", "index.html", "robots.txt", "sitemap.xml",
            "favicon.ico", "favicon.svg", "favicon.png", "apple-touch-icon.png", "site.webmanifest", "manifest.json"
    );

    private static volatile long maxAge = 0;

    private final Set<String> allowedPaths;
    private final StaticFilesConfiguration files = StaticFilesConfiguration.create();

    /**
     * Creates a handler serving the default paths and those listed in STATIC_PATHS.
     */
    public StaticFileHandler() {
        this(EnvLoader.getInstance().get(EnvKeys.STATIC_PATHS, ""));
    }

    /**
     * Creates a handler serving the default paths and the given ones.
     *
     * @param extraPaths Comma-separated top-level folders or files of the classpath
     */
    public StaticFileHandler(String extraPaths)
    {
        allowedPaths = new HashSet<>(DEFAULT_PATHS);

        for (String path : extraPaths.split(",")) {
            String name = path.trim().replaceAll("^/+|/+$", "");
            if (!name.isEmpty()) allowedPaths.add(name);
        }

        files.configure("/");
    }

    /**
     * Sets how long browsers keep the static files. Off by default.
     *
     * @param seconds Lifetime in seconds, 0 to send no Cache-Control header
     */
    public static void setMaxAge(long seconds) {
        maxAge = seconds;
    }

    /**
     * Serves the requested file when its path is public.
     *
     * @param req HTTP request
     * @param res HTTP response
     * @return true if a file was sent
     * @throws IOException if the file cannot be read
     */
    public boolean serve(Request req, Response res) throws IOException
    {
        String method = req.requestMethod();

        if (!"GET".equals(method) && !"HEAD".equals(method)) return false;
        if (!isPublic(req.raw().getPathInfo())) return false;

        if (maxAge > 0) res.header("Cache-Control", "public, max-age=" + maxAge);
        if (files.consume(req.raw(), res.raw())) return true;

        if (maxAge > 0) res.raw().setHeader("Cache-Control", null);
        return false;
    }

    /**
     * Checks that a path targets one of the allowed top-level folders or files.
     *
     * @param path Decoded request path
     * @return true if the path can be served
     */
    public boolean isPublic(String path)
    {
        if (path == null || !path.startsWith("/")) return false;
        if (path.contains("..") || path.contains("//") || path.contains("\\")) return false;
        if (path.equals("/")) return true;

        String topLevel = path.substring(1).split("/", 2)[0];
        return allowedPaths.contains(topLevel);
    }
}
