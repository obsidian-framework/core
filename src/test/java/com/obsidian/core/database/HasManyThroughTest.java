package com.obsidian.core.database;

import com.obsidian.core.database.orm.model.Model;
import com.obsidian.core.database.orm.model.Table;
import com.obsidian.core.database.orm.model.relation.HasManyThrough;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HasManyThroughTest
{
    @Table("t_countries")
    public static class Country extends Model
    {
        public HasManyThrough<Article> articles() {
            return hasManyThrough(Article.class, Author.class, "country_id", "author_id", "id", "id");
        }
    }

    @Table("t_authors")
    public static class Author extends Model {}

    @Table("t_articles")
    public static class Article extends Model {}

    @BeforeEach
    void setUp()
    {
        TestHelper.setup();
        DB.exec("CREATE TABLE t_countries (id INTEGER PRIMARY KEY, name TEXT)");
        DB.exec("CREATE TABLE t_authors (id INTEGER PRIMARY KEY, country_id INTEGER, name TEXT)");
        DB.exec("CREATE TABLE t_articles (id INTEGER PRIMARY KEY, author_id INTEGER, name TEXT)");
        DB.exec("INSERT INTO t_countries VALUES (1, 'France')");
        DB.exec("INSERT INTO t_authors VALUES (7, 1, 'author')");
        DB.exec("INSERT INTO t_articles VALUES (20, 7, 'first'), (21, 7, 'second')");
    }

    @AfterEach
    void tearDown()
    {
        DB.exec("DROP TABLE t_articles");
        DB.exec("DROP TABLE t_authors");
        DB.exec("DROP TABLE t_countries");
        TestHelper.teardown();
    }

    @Test
    void getKeepsTheColumnsOfTheRelatedModel()
    {
        List<Article> articles = Model.find(Country.class, 1).articles().get();

        assertEquals(List.of(20, 21), articles.stream().map(Model::getId).toList());
        assertEquals("first", articles.get(0).getString("name"));
    }
}
