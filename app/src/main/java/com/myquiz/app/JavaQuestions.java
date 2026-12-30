package com.myquiz.app;

import java.util.ArrayList;
import java.util.List;

public class JavaQuestions {
    private static Question n(String t, String c, String a, String b, String d, String e) {
        return Q.make("Java", t, c, a, b, d, e);
    }

    public static List<Question> all() {
        List<Question> l = new ArrayList<>();
        l.add(n("Who developed Java?", "James Gosling", "Dennis Ritchie", "Guido van Rossum", "Bjarne Stroustrup", "Java was created at Sun Microsystems."));
        l.add(n("JVM stands for", "Java Virtual Machine", "Java Variable Method", "Joint Virtual Memory", "Java Verified Module", "It executes Java bytecode."));
        l.add(n("Java source files have the extension", ".java", ".class", ".jar", ".js", "Compiled files have the .class extension."));
        l.add(n("The Java compiler is", "javac", "java", "javadoc", "jar", "javac converts source code to bytecode."));
        l.add(n("Java bytecode is executed by", "JVM", "Compiler", "Linker", "Assembler", "Bytecode makes Java platform independent."));
        l.add(n("JRE provides", "Runtime environment to run Java programs", "Only a compiler", "Only an editor", "Only a debugger", "JDK includes JRE plus development tools."));
        l.add(n("Which is the correct main method signature?", "public static void main(String[] args)", "public void main(String args)", "static main(String[] args)", "public static int main()", "main must be public static void."));
        l.add(n("The size of the int data type in Java is", "32 bits", "16 bits", "64 bits", "8 bits", "It is fixed on all platforms."));
        l.add(n("The size of the byte data type in Java is", "8 bits", "16 bits", "32 bits", "4 bits", "Range is -128 to 127."));
        l.add(n("Which is NOT a primitive type in Java?", "String", "int", "boolean", "char", "String is a class."));
        l.add(n("String objects in Java are", "Immutable", "Mutable", "Primitive", "Always null", "A modified string creates a new object."));
        l.add(n("Which class is mutable for strings?", "StringBuilder", "String", "Integer", "Character", "StringBuffer is the thread-safe version."));
        l.add(n("The equals() method compares", "Contents of objects", "Memory addresses only", "Class names", "Hash tables", "The == operator compares references."));
        l.add(n("The final keyword on a class means", "It cannot be inherited", "It cannot be created", "It is abstract", "It is static", "String is a final class."));
        l.add(n("The final keyword on a variable means", "Its value cannot change", "It is static", "It is private", "It is null", "It acts as a constant."));
        l.add(n("The static keyword means the member belongs to", "The class", "Each object", "The JVM only", "The package only", "No object is needed to access it."));
        l.add(n("The super keyword refers to", "The parent class", "The current class", "A static field", "An interface", "It can call the parent constructor."));
        l.add(n("Which keyword is used for inheritance of a class?", "extends", "implements", "inherits", "super", "Interfaces are implemented using implements."));
        l.add(n("Which keyword is used to implement an interface?", "implements", "extends", "uses", "inherits", "A class may implement many interfaces."));
        l.add(n("Java supports multiple inheritance through", "Interfaces", "Classes", "Packages", "Constructors", "Classes can extend only one class."));
        l.add(n("An abstract class", "Can have both abstract and concrete methods", "Can be instantiated", "Cannot have constructors", "Must be final", "Subclasses implement the abstract methods."));
        l.add(n("Method overloading means", "Same name, different parameters", "Same name and same parameters in a subclass", "Different names", "Hiding fields", "It is compile-time polymorphism."));
        l.add(n("Method overriding means", "A subclass redefines a parent method", "Same name, different parameters", "Two classes with same name", "Deleting a method", "It is run-time polymorphism."));
        l.add(n("Which block always executes in exception handling?", "finally", "catch", "try", "throw", "It runs whether or not an exception occurs."));
        l.add(n("Which keyword is used to manually throw an exception?", "throw", "throws", "catch", "try", "throws declares exceptions in a method signature."));
        l.add(n("Which is a checked exception?", "IOException", "NullPointerException", "ArithmeticException", "ArrayIndexOutOfBoundsException", "Checked exceptions must be handled at compile time."));
        l.add(n("Dividing an int by zero throws", "ArithmeticException", "NullPointerException", "IOException", "NumberFormatException", "Integer division by zero is an error."));
        l.add(n("Accessing an array index outside its size throws", "ArrayIndexOutOfBoundsException", "ArithmeticException", "ClassCastException", "IOException", "Valid indexes are 0 to length - 1."));
        l.add(n("Calling a method on a null reference throws", "NullPointerException", "ArithmeticException", "IOException", "StackOverflowError", "The reference does not point to an object."));
        l.add(n("Which collection does not allow duplicates?", "HashSet", "ArrayList", "LinkedList", "Vector", "A set stores unique elements."));
        l.add(n("HashMap stores data as", "Key-value pairs", "Only values", "Only keys in order", "Only primitives", "Keys are unique."));
        l.add(n("Which collection keeps insertion order and allows duplicates?", "ArrayList", "HashSet", "TreeSet", "HashMap", "ArrayList is a resizable array."));
        l.add(n("The length of an array arr is obtained by", "arr.length", "arr.length()", "arr.size()", "length(arr)", "length is a field, not a method, for arrays."));
        l.add(n("The length of a String s is obtained by", "s.length()", "s.length", "s.size()", "len(s)", "For strings, length() is a method."));
        l.add(n("Which interface is used to create a thread?", "Runnable", "Comparable", "Serializable", "Cloneable", "Or extend the Thread class."));
        l.add(n("The method that starts a thread is", "start()", "run()", "begin()", "execute()", "start() creates a new thread and calls run()."));
        l.add(n("The synchronized keyword is used to", "Control access to shared resources by threads", "Speed up loops", "Create objects", "Declare constants", "Only one thread can run the synchronized code at a time."));
        l.add(n("Garbage collection in Java", "Automatically frees unused memory", "Deletes files", "Removes packages", "Closes the network", "Unreferenced objects are reclaimed."));
        l.add(n("The root class of all Java classes is", "Object", "Class", "System", "Main", "Every class extends Object implicitly."));
        l.add(n("The instanceof operator checks", "Whether an object is of a given type", "Memory size", "Variable name", "Package name", "It returns true or false."));
        l.add(n("A package in Java is used to", "Group related classes", "Store images", "Create threads", "Define constants", "It also avoids naming conflicts."));
        l.add(n("Which access modifier gives widest access?", "public", "private", "protected", "default", "Public members are visible everywhere."));
        l.add(n("Which access modifier restricts access to the same class only?", "private", "public", "protected", "default", "Private members are hidden from other classes."));
        l.add(n("Which class is used to read user input from the keyboard?", "Scanner", "Printer", "Reader2", "Console2", "It is in java.util."));
        l.add(n("Autoboxing is", "Automatic conversion of primitive to wrapper object", "Creating arrays", "Converting string to int only", "Deleting objects", "For example int to Integer."));
        l.add(n("Which feature was introduced in Java 8?", "Lambda expressions", "Generics", "Applets", "Servlets", "Lambdas enable functional style code."));
        l.add(n("JDBC is used for", "Database connectivity", "Graphics", "Networking sockets only", "Threads", "Java Database Connectivity."));
        l.add(n("What is the default value of an int instance variable?", "0", "null", "1", "undefined", "Numeric fields default to zero."));
        l.add(n("What is the default value of a boolean variable?", "false", "true", "null", "0", "Boolean fields default to false."));
        l.add(n("A constructor in Java", "Has the same name as the class and no return type", "Must return int", "Is always static", "Is always private", "It initializes new objects."));
        return l;
    }
}
