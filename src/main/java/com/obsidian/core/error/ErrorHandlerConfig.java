package com.obsidian.core.error;

import java.util.Set;

/**
 * Configuration helper for error handler.
 * Sets debug mode based on environment.
 */
public class ErrorHandlerConfig
{
    /**
     * Checks whether an environment name is a development one.
     * Unknown or missing values are not, so that error details never leak by default.
     *
     * @param environment Environment name, may be null
     * @return true for dev, development or local
     */
    public static boolean isDevelopment(String environment) {
        return environment != null && Set.of("dev", "development", "local").contains(environment.trim().toLowerCase());
    }

    /**
     * Configures error handler based on environment flag.
     *
     * @param isProduction true for production mode, false for debug mode
     */
    public static void configure(boolean isProduction) {
        ErrorHandler.setDebugMode(!isProduction);
    }

    /**
     * Configures error handler from APP_ENV environment variable.
     * Sets debug mode only if APP_ENV is dev, development or local.
     */
    public static void configureFromEnv() {
        ErrorHandler.setDebugMode(isDevelopment(System.getenv("APP_ENV")));
    }
}