package com.obsidian.core.error;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ErrorHandlerConfigTest
{
    @Test
    void onlyDevelopmentNamesEnableDebug()
    {
        assertTrue(ErrorHandlerConfig.isDevelopment("dev"));
        assertTrue(ErrorHandlerConfig.isDevelopment("DEV"));
        assertTrue(ErrorHandlerConfig.isDevelopment("development"));
        assertTrue(ErrorHandlerConfig.isDevelopment("local"));
        assertFalse(ErrorHandlerConfig.isDevelopment("PROD"));
        assertFalse(ErrorHandlerConfig.isDevelopment("production"));
        assertFalse(ErrorHandlerConfig.isDevelopment("staging"));
        assertFalse(ErrorHandlerConfig.isDevelopment(null));
    }
}
