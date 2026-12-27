package com.obsidian.core.template;

import com.obsidian.core.http.RequestContext;
import spark.Request;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Template manager for global template access and variables.
 * Provides singleton template engine and global variable storage.
 */
public class TemplateManager
{
    /** Singleton template engine instance */
    private static final PebbleTemplateEngine engine = new PebbleTemplateEngine();

    /** Request attribute holding the variables of the current request */
    private static final String REQUEST_GLOBALS_ATTR = "_template_globals";

    /** Application-wide template variables */
    private static final Map<String, Object> globals = new ConcurrentHashMap<>();

    /**
     * Gets template engine instance.
     *
     * @return Pebble template engine
     */
    public static PebbleTemplateEngine get() {
        return engine;
    }

    /**
     * Gets template variables visible to the current request.
     * Application-wide variables are merged with those of the request, which take precedence.
     *
     * @return Copy of the visible variables
     */
    public static Map<String, Object> getGlobals()
    {
        Map<String, Object> merged = new HashMap<>(globals);
        Request request = RequestContext.get();

        if (request != null) {
            merged.putAll(requestGlobals(request));
        }

        return merged;
    }

    /**
     * Sets a template variable.
     * During a request the variable is only visible to that request, otherwise it is application-wide.
     *
     * @param key Variable name
     * @param value Variable value
     */
    public static void setGlobal(String key, Object value)
    {
        Request request = RequestContext.get();

        if (request != null) {
            requestGlobals(request).put(key, value);
        } else if (value == null) {
            globals.remove(key);
        } else {
            globals.put(key, value);
        }
    }

    /**
     * Gets the variables stored on a request, creating them on first access.
     *
     * @param request HTTP request
     * @return Mutable map of the request variables
     */
    private static Map<String, Object> requestGlobals(Request request)
    {
        Map<String, Object> variables = request.attribute(REQUEST_GLOBALS_ATTR);

        if (variables == null) {
            variables = new HashMap<>();
            request.attribute(REQUEST_GLOBALS_ATTR, variables);
        }

        return variables;
    }
}