package com.myquiz.app;

import java.util.ArrayList;
import java.util.List;

public class DbmsQuestions {
    private static Question n(String t, String c, String a, String b, String d, String e) {
        return Q.make("DBMS", t, c, a, b, d, e);
    }

    public static List<Question> all() {
        List<Question> l = new ArrayList<>();
        l.add(n("DBMS stands for", "Database Management System", "Data Backup Management Service", "Digital Base Memory System", "Data Block Mapping System", "Software that creates and manages databases."));
        l.add(n("Which of these is a relational database?", "MySQL", "MongoDB", "Redis", "Neo4j", "Relational databases store data in tables."));
        l.add(n("A row in a table is also called", "Tuple", "Attribute", "Domain", "Schema", "A column is called an attribute."));
        l.add(n("A column in a table is also called", "Attribute", "Tuple", "Record", "Relation", "It describes a property of the entity."));
        l.add(n("A primary key", "Uniquely identifies each record and cannot be NULL", "Can have duplicates", "Can be NULL", "Links two databases", "Each table has at most one primary key."));
        l.add(n("A foreign key", "Refers to the primary key of another table", "Is always unique", "Cannot be NULL ever", "Is the same as a super key", "It maintains referential integrity."));
        l.add(n("A candidate key is", "A minimal set of attributes that can be a primary key", "Any set of columns", "A key with NULL values", "A foreign key", "One candidate key is chosen as the primary key."));
        l.add(n("A composite key", "Consists of two or more attributes", "Is always a foreign key", "Has only one column", "Allows NULL", "Together they identify a row uniquely."));
        l.add(n("In an ER diagram, entities are shown as", "Rectangles", "Ellipses", "Diamonds", "Circles", "Attributes are ellipses and relationships are diamonds."));
        l.add(n("In an ER diagram, relationships are shown as", "Diamonds", "Rectangles", "Ellipses", "Lines only", "They connect entities."));
        l.add(n("Cardinality in ER models describes", "Number of entity instances in a relationship", "Number of columns", "Size of the database", "Index speed", "For example, one-to-many."));
        l.add(n("First Normal Form (1NF) requires", "Atomic values in each column", "No partial dependency", "No transitive dependency", "Only one table", "No repeating groups or multi-valued attributes."));
        l.add(n("Second Normal Form (2NF) removes", "Partial dependency", "Transitive dependency", "Multivalued attributes", "Primary keys", "Non-key attributes must depend on the full key."));
        l.add(n("Third Normal Form (3NF) removes", "Transitive dependency", "Partial dependency", "Foreign keys", "Indexes", "Non-key attributes must not depend on other non-key attributes."));
        l.add(n("Normalization is done to", "Reduce redundancy", "Increase redundancy", "Increase table size", "Remove primary keys", "It avoids update, insert and delete anomalies."));
        l.add(n("Which of these is a DDL command?", "CREATE", "INSERT", "SELECT", "COMMIT", "DDL defines structure: CREATE, ALTER, DROP."));
        l.add(n("Which of these is a DML command?", "INSERT", "CREATE", "GRANT", "ALTER", "DML manipulates data: INSERT, UPDATE, DELETE."));
        l.add(n("Which of these is a DCL command?", "GRANT", "SELECT", "CREATE", "UPDATE", "GRANT and REVOKE control access."));
        l.add(n("Which of these is a TCL command?", "COMMIT", "GRANT", "ALTER", "INSERT", "COMMIT, ROLLBACK and SAVEPOINT manage transactions."));
        l.add(n("Which SQL command retrieves data?", "SELECT", "INSERT", "UPDATE", "DROP", "SELECT reads rows from tables."));
        l.add(n("Which clause filters rows?", "WHERE", "GROUP BY", "ORDER BY", "HAVING", "WHERE is applied before grouping."));
        l.add(n("Which clause filters groups?", "HAVING", "WHERE", "FROM", "LIMIT", "HAVING works with aggregate functions."));
        l.add(n("Which clause sorts the result?", "ORDER BY", "GROUP BY", "WHERE", "UNION", "Default order is ascending (ASC)."));
        l.add(n("Which clause groups rows with the same values?", "GROUP BY", "ORDER BY", "WHERE", "DISTINCT", "It is used with COUNT, SUM, AVG and so on."));
        l.add(n("The DISTINCT keyword", "Removes duplicate rows from the result", "Sorts rows", "Deletes a table", "Joins tables", "SELECT DISTINCT city FROM students;"));
        l.add(n("The LIKE operator is used for", "Pattern matching", "Sorting", "Joining", "Deleting", "% matches any characters, _ matches one character."));
        l.add(n("Which function counts rows?", "COUNT()", "SUM()", "MAX()", "ROUND()", "COUNT(*) counts all rows."));
        l.add(n("Which function returns the largest value?", "MAX()", "MIN()", "AVG()", "COUNT()", "MIN returns the smallest value."));
        l.add(n("Which join returns only matching rows from both tables?", "INNER JOIN", "LEFT JOIN", "FULL JOIN", "CROSS JOIN", "Rows without a match are left out."));
        l.add(n("LEFT JOIN returns", "All rows from the left table and matches from the right", "Only matching rows", "All rows from the right table only", "No rows", "Unmatched right-side columns are NULL."));
        l.add(n("CROSS JOIN produces", "Cartesian product", "Only common rows", "Only unmatched rows", "A sorted table", "Every row of one table pairs with every row of the other."));
        l.add(n("A subquery is", "A query inside another query", "A deleted query", "A stored table", "A type of index", "It is written in parentheses."));
        l.add(n("A view is", "A virtual table based on a query", "A physical copy of a table", "A backup file", "A user account", "It does not store data itself."));
        l.add(n("An index is used to", "Speed up data retrieval", "Delete data", "Encrypt data", "Back up data", "It works like a book's index."));
        l.add(n("A trigger is", "Code that runs automatically on an event", "A type of key", "A backup tool", "A join type", "For example, after INSERT on a table."));
        l.add(n("A stored procedure is", "A saved set of SQL statements", "A table type", "A constraint", "A database user", "It can be called by name."));
        l.add(n("ACID stands for", "Atomicity, Consistency, Isolation, Durability", "Accuracy, Control, Integrity, Data", "Access, Commit, Insert, Delete", "Atomic, Complete, Indexed, Distributed", "These are properties of a transaction."));
        l.add(n("Atomicity means", "All or nothing execution of a transaction", "Data is encrypted", "Data is sorted", "Transactions run in parallel always", "A partial transaction is rolled back."));
        l.add(n("Durability means", "Committed changes survive failures", "Data is deleted automatically", "Queries are fast", "Users are authenticated", "Committed data is stored permanently."));
        l.add(n("ROLLBACK is used to", "Undo uncommitted changes", "Save changes permanently", "Create a table", "Grant permission", "It returns the database to the last commit."));
        l.add(n("Which command removes a table completely?", "DROP TABLE", "DELETE", "TRUNCATE only", "REMOVE", "DROP removes the structure and data."));
        l.add(n("Which command removes all rows but keeps the table structure?", "TRUNCATE", "DROP", "ALTER", "RENAME", "DELETE without WHERE also removes all rows but can be rolled back."));
        l.add(n("Which command adds a column to an existing table?", "ALTER TABLE", "UPDATE", "CREATE INDEX", "MODIFY DATA", "ALTER TABLE ... ADD column."));
        l.add(n("The NOT NULL constraint ensures", "A column cannot have NULL values", "A column is unique", "A column is a key", "A column is numeric", "A value must always be supplied."));
        l.add(n("The UNIQUE constraint ensures", "No duplicate values in a column", "No NULL values", "A foreign key exists", "A default value", "Unlike a primary key, it can allow one NULL in many systems."));
        l.add(n("The DEFAULT constraint", "Gives a value when none is supplied", "Deletes a row", "Creates an index", "Joins tables", "It fills a default value on insert."));
        l.add(n("Data independence means", "Changing the schema without changing applications", "Data has no owner", "Data is not stored", "Databases need no users", "Physical and logical independence are two types."));
        l.add(n("A schema is", "The logical structure of a database", "A single row", "A user password", "A backup copy", "It defines tables, columns and relations."));
        l.add(n("The relational algebra symbol for selection is", "σ (sigma)", "π (pi)", "⋈ (join)", "∪ (union)", "π is projection."));
        l.add(n("Relational algebra projection (π) selects", "Specific columns", "Specific rows", "All tables", "Keys only", "Selection (σ) picks rows."));
        return l;
    }
}
