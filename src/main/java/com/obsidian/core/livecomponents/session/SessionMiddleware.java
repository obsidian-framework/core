package com.obsidian.core.livecomponents.session;

import com.obsidian.core.http.middleware.Middleware;
import com.obsidian.core.http.RequestContext;
import com.obsidian.core.http.ResponseContext;
import spark.Request;
import spark.Response;
import spark.Session;

/**
 * Middleware that sets the session and request in their respective thread-local contexts.
 * Enables LiveComponents to access the session via {@link SessionContext} and
 * the request via {@link RequestContext} without passing them through the call chain.
 */
public class SessionMiddleware implements Middleware
{
    /** Lifetime in seconds of a session nobody signed in with */
    private static final int ANONYMOUS_LIFETIME = 30 * 60;

    /**
     * Handles the request by storing the session and request in thread-local contexts.
     * A session opened here ends when idle, or robots and API clients without cookies would pile them up forever.
     *
     * @param req HTTP request
     * @param res HTTP response
     * @throws Exception if processing fails
     */
    @Override
    public void handle(Request req, Response res) throws Exception
    {
        try {
            Session session = req.session(true);
            if (session.isNew() && session.maxInactiveInterval() <= 0) session.maxInactiveInterval(ANONYMOUS_LIFETIME);
            SessionContext.set(session);
            RequestContext.set(req);
            ResponseContext.set(res);
        } catch (Exception e) {
            clear();
        }
    }

    /**
     * Clears thread-local contexts after request processing.
     * Must be called (or wired as an after-filter) to prevent memory leaks
     * on thread-pooled servers.
     */
    public static void clear()
    {
        SessionContext.clear();
        RequestContext.clear();
        ResponseContext.clear();
    }
}