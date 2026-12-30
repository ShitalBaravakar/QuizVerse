package com.myquiz.app;

import java.util.ArrayList;
import java.util.List;

public class PyQuestions {
    private static Question n(String t, String c, String a, String b, String d, String e) {
        return Q.make("Python", t, c, a, b, d, e);
    }

    public static List<Question> all() {
        List<Question> l = new ArrayList<>();
        l.add(n("Who created Python?", "Guido van Rossum", "James Gosling", "Dennis Ritchie", "Bjarne Stroustrup", "Python was first released in 1991."));
        l.add(n("Python is", "An interpreted, high-level language", "Only a compiled language", "A markup language", "A database", "Code runs line by line through the interpreter."));
        l.add(n("Which symbol starts a single-line comment in Python?", "#", "//", "/*", "--", "Everything after # is ignored."));
        l.add(n("Python uses what to define code blocks?", "Indentation", "Curly braces", "Semicolons", "Parentheses", "Consistent indentation is mandatory."));
        l.add(n("Which function prints output in Python 3?", "print()", "echo()", "printf only", "cout", "print(\"Hi\") shows Hi."));
        l.add(n("What does input() return?", "A string", "An integer", "A float", "A boolean", "Convert it with int() or float() when needed."));
        l.add(n("What is the output of print(2 ** 3)?", "8", "6", "5", "9", "** is the exponent operator."));
        l.add(n("What is the output of print(10 // 3)?", "3", "3.33", "4", "1", "// is floor division."));
        l.add(n("What is the output of print(7 % 3)?", "1", "2", "0", "3", "% gives the remainder."));
        l.add(n("What is the type of 5 / 2 in Python 3?", "float", "int", "str", "bool", "True division always returns a float."));
        l.add(n("Which data type is immutable?", "tuple", "list", "dict", "set", "Tuple elements cannot be changed after creation."));
        l.add(n("Which data type is mutable?", "list", "tuple", "str", "int", "You can append, remove or change list items."));
        l.add(n("Lists are written with", "Square brackets []", "Round brackets ()", "Curly braces {}", "Angle brackets <>", "Example: [1, 2, 3]."));
        l.add(n("Tuples are written with", "Round brackets ()", "Square brackets []", "Curly braces {}", "Quotes only", "Example: (1, 2, 3)."));
        l.add(n("A dictionary stores", "Key-value pairs", "Only values", "Only keys", "Only numbers", "Example: {\"a\": 1}."));
        l.add(n("A set", "Stores unique unordered elements", "Allows duplicates", "Is always sorted", "Is immutable", "set([1, 1, 2]) becomes {1, 2}."));
        l.add(n("What does len([1, 2, 3]) return?", "3", "2", "4", "1", "len counts the items."));
        l.add(n("What does print(list(range(3))) show?", "[0, 1, 2]", "[1, 2, 3]", "[0, 1, 2, 3]", "[1, 2]", "range(3) generates 0, 1 and 2."));
        l.add(n("What does \"hello\"[1] return?", "e", "h", "l", "o", "Indexing starts from 0."));
        l.add(n("What does [10, 20, 30][-1] return?", "30", "10", "20", "Error", "Index -1 is the last element."));
        l.add(n("What does print(\"Hi\" * 2) show?", "HiHi", "Hi 2", "Error", "Hi2", "String repetition with *."));
        l.add(n("Which method adds an item at the end of a list?", "append()", "add()", "insert_end()", "push()", "append adds one element at the end."));
        l.add(n("Which method removes and returns the last list item?", "pop()", "remove()", "delete()", "discard()", "pop(i) removes the item at index i."));
        l.add(n("Which keyword defines a function?", "def", "function", "fun", "define", "Example: def add(a, b):"));
        l.add(n("Which keyword returns a value from a function?", "return", "give", "yield only", "output", "return ends the function and sends back a value."));
        l.add(n("A lambda function is", "An anonymous one-line function", "A loop", "A class", "A module", "Example: lambda x: x * 2."));
        l.add(n("Which of these is a list comprehension?", "[x * 2 for x in range(5)]", "(x * 2 in range(5))", "{x: 2 for range}", "for x in [x * 2]", "It builds a list in a single expression."));
        l.add(n("What does bool(0) return?", "False", "True", "None", "0", "Zero, empty strings and empty lists are falsy."));
        l.add(n("The keyword for no value in Python is", "None", "null", "NULL", "nil", "None is of type NoneType."));
        l.add(n("The difference between == and is is that", "== compares values, is compares identity", "They are identical", "is compares values", "== compares memory only", "is checks whether both names refer to the same object."));
        l.add(n("Which loop is used to iterate over a sequence?", "for", "repeat", "loop", "foreach", "for x in sequence: runs for every item."));
        l.add(n("Which statement skips the rest of the current loop iteration?", "continue", "break", "pass", "skip", "break exits the loop completely."));
        l.add(n("The pass statement", "Does nothing and acts as a placeholder", "Exits the program", "Skips a loop", "Raises an error", "It is used where syntax needs a statement."));
        l.add(n("Which keyword is used to handle exceptions?", "try / except", "catch / throw", "handle / error", "begin / rescue", "Code that may fail is placed in try."));
        l.add(n("Which keyword raises an exception manually?", "raise", "throw", "error", "except", "Example: raise ValueError(\"bad\")."));
        l.add(n("Which block runs whether or not an exception occurs?", "finally", "else", "except", "try", "It is used for cleanup actions."));
        l.add(n("Which function opens a file?", "open()", "file()", "read()", "load()", "open(name, mode) returns a file object."));
        l.add(n("Which file mode is used to append data?", "a", "r", "w", "x", "r is read, w is write (overwrite), a is append."));
        l.add(n("The with statement is used for file handling because it", "Closes the file automatically", "Makes the file faster", "Encrypts the file", "Deletes the file", "It is a context manager."));
        l.add(n("Which keyword is used to import a module?", "import", "include", "using", "require", "Example: import math."));
        l.add(n("pip is used to", "Install Python packages", "Run programs", "Compile code", "Create files", "Example: pip install requests."));
        l.add(n("Which method is the constructor in a Python class?", "__init__", "__new_object__", "constructor", "init", "It runs when an object is created."));
        l.add(n("In a class method the first parameter is conventionally", "self", "this", "me", "cls always", "self refers to the current instance."));
        l.add(n("Which symbol is used for inheritance in class B(A)?", "Parentheses with the parent class", "extends keyword", "Colon only", "inherits keyword", "B inherits from A."));
        l.add(n("The __str__ method is used to", "Return a readable string for an object", "Delete an object", "Compare objects", "Create a list", "print(obj) calls it."));
        l.add(n("The yield keyword is used in", "Generators", "Classes", "Decorators", "Exceptions", "It produces values one at a time lazily."));
        l.add(n("A decorator in Python starts with", "@", "#", "$", "&", "It modifies the behaviour of a function."));
        l.add(n("What do *args allow?", "Any number of positional arguments", "Only keyword arguments", "Only two arguments", "No arguments", "They are collected into a tuple."));
        l.add(n("What do **kwargs allow?", "Any number of keyword arguments", "Positional arguments only", "No arguments", "Only strings", "They are collected into a dictionary."));
        l.add(n("The Python style guide is called", "PEP 8", "PEP 1", "PEP 20", "ISO 9001", "PEP 8 covers naming and formatting."));
        return l;
    }
}
