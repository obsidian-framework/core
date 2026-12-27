package com.obsidian.core.database.query;

import com.obsidian.core.database.orm.query.grammar.PostgresGrammar;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class PostgresInsertTest
{
    @Test
    void insertWorksOnTablesWithoutIdAndFoldsCase()
    {
        String sql = new PostgresGrammar().compileInsert("role_user", Map.of("userId", 1)).getSql();

        assertEquals("INSERT INTO \"role_user\" (\"userid\") VALUES (?)", sql);
    }
}
