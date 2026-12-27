package com.obsidian.core.http;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StaticFileHandlerTest
{
    private final StaticFileHandler handler = new StaticFileHandler("css, /img/");

    @Test
    void allowsDefaultAndConfiguredPaths()
    {
        assertTrue(handler.isPublic("/assets/style.css"));
        assertTrue(handler.isPublic("/robots.txt"));
        assertTrue(handler.isPublic("/css/app.css"));
        assertTrue(handler.isPublic("/img/logo.png"));
    }

    @Test
    void rejectsClasspathInternals()
    {
        assertFalse(handler.isPublic("/com/app/Main.class"));
        assertFalse(handler.isPublic("/view/home.html"));
        assertFalse(handler.isPublic("/logback.xml"));
        assertFalse(handler.isPublic("/env.template"));
        assertFalse(handler.isPublic("/META-INF/MANIFEST.MF"));
    }

    @Test
    void rejectsPathsEscapingAnAllowedFolder()
    {
        assertFalse(handler.isPublic("/assets/../logback.xml"));
        assertFalse(handler.isPublic("/assets/..\\logback.xml"));
        assertFalse(handler.isPublic("//logback.xml"));
        assertFalse(handler.isPublic(null));
    }
}
