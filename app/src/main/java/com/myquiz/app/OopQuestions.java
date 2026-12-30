package com.myquiz.app;

import java.util.ArrayList;
import java.util.List;

public class OopQuestions {
    private static Question n(String t, String c, String a, String b, String d, String e) {
        return Q.make("OOP", t, c, a, b, d, e);
    }

    public static List<Question> all() {
        List<Question> l = new ArrayList<>();
        l.add(n("Which of these is NOT a pillar of OOP?", "Compilation", "Encapsulation", "Inheritance", "Polymorphism", "The pillars are encapsulation, inheritance, polymorphism and abstraction."));
        l.add(n("A class is", "A blueprint for creating objects", "An instance of an object", "A function only", "A variable only", "Objects are instances of classes."));
        l.add(n("An object is", "An instance of a class", "A blueprint", "A header file", "A keyword", "It has state and behaviour."));
        l.add(n("Encapsulation means", "Wrapping data and methods into a single unit", "Creating many objects", "Converting types", "Hiding the compiler", "Access specifiers control visibility."));
        l.add(n("Data hiding is achieved using", "Private access specifier", "Public access specifier", "Friend keyword only", "Static keyword only", "Private members are not accessible outside the class."));
        l.add(n("Inheritance allows a class to", "Acquire properties of another class", "Delete another class", "Run faster", "Avoid objects", "It promotes code reuse."));
        l.add(n("Polymorphism means", "One name, many forms", "Many names, one form", "No names", "Hiding data", "It includes overloading and overriding."));
        l.add(n("Function overloading is an example of", "Compile-time polymorphism", "Run-time polymorphism", "Inheritance", "Encapsulation", "The compiler picks the function by its parameters."));
        l.add(n("Function overriding is an example of", "Run-time polymorphism", "Compile-time polymorphism", "Encapsulation", "Abstraction", "A derived class redefines a base class function."));
        l.add(n("A constructor is", "A special method called when an object is created", "A method called at program end", "A type of loop", "A header file", "It initializes the object."));
        l.add(n("A constructor has", "The same name as the class", "Any name", "A return type of int", "A return type of void", "Constructors have no return type."));
        l.add(n("Can constructors be overloaded?", "Yes", "No", "Only in Java", "Only if private", "Different parameter lists make different constructors."));
        l.add(n("A destructor in C++ is written with the prefix", "~", "#", "&", "@", "~ClassName() cleans up the object."));
        l.add(n("A copy constructor creates an object by", "Copying another object of the same class", "Deleting an object", "Allocating a file", "Compiling code", "Its parameter is a reference to the same class."));
        l.add(n("Abstraction means", "Showing essential features and hiding details", "Showing all details", "Copying code", "Deleting data", "A car's driver uses the pedal without knowing the engine."));
        l.add(n("An abstract class", "Cannot be instantiated", "Cannot have methods", "Must have no data", "Is always final", "It has at least one pure virtual function in C++."));
        l.add(n("A pure virtual function is declared with", "= 0", "= 1", "static", "const only", "Example: virtual void f() = 0;"));
        l.add(n("The virtual keyword in C++ is used to achieve", "Run-time polymorphism", "Compile-time polymorphism", "Memory allocation", "Data hiding", "Virtual functions are resolved at run time."));
        l.add(n("Which access specifier allows access in derived classes but not outside?", "protected", "private", "public", "static", "Protected members are visible to subclasses."));
        l.add(n("The default access specifier for class members in C++ is", "private", "public", "protected", "static", "For a struct the default is public."));
        l.add(n("Inheriting from two base classes is called", "Multiple inheritance", "Single inheritance", "Multilevel inheritance", "Hierarchical inheritance", "C++ supports multiple inheritance directly."));
        l.add(n("Class A to B to C (chain) is", "Multilevel inheritance", "Multiple inheritance", "Hierarchical inheritance", "Hybrid inheritance", "Each class derives from the previous one."));
        l.add(n("One base class with many derived classes is", "Hierarchical inheritance", "Single inheritance", "Multilevel inheritance", "Multiple inheritance", "For example, Shape with Circle, Square and Triangle."));
        l.add(n("The diamond problem occurs in", "Multiple inheritance", "Single inheritance", "Function overloading", "Encapsulation", "A class inherits the same base through two paths."));
        l.add(n("In C++ the diamond problem is solved using", "Virtual base classes", "Friend classes", "Static classes", "Inline functions", "Virtual inheritance keeps one copy of the base."));
        l.add(n("The this pointer refers to", "The current object", "The parent class", "The next object", "A static member", "It is available in non-static member functions."));
        l.add(n("A static data member is", "Shared by all objects of the class", "Created per object", "Always private", "Not allowed in classes", "Only one copy exists."));
        l.add(n("A friend function", "Can access private members of a class", "Is a member function", "Cannot access any member", "Must be static", "It is declared with the friend keyword."));
        l.add(n("Which operator is the scope resolution operator in C++?", "::", ":", "->", "..", "It accesses a class member defined outside the class."));
        l.add(n("Operator overloading", "Gives special meaning to operators for user types", "Deletes operators", "Creates new operators", "Is not allowed in C++", "For example, + can add two Complex objects."));
        l.add(n("Which operator cannot be overloaded in C++?", "::", "+", "[]", "()", "Scope resolution, ., .* and ?: cannot be overloaded."));
        l.add(n("An inline function", "Is expanded at the call point", "Cannot take parameters", "Is always recursive", "Is deleted after use", "It can reduce function call overhead."));
        l.add(n("Default arguments in C++ are", "Values used when arguments are not passed", "Always required", "Only for constructors", "Only for main", "They must be given from right to left."));
        l.add(n("Which is used to handle exceptions in C++?", "try, catch, throw", "if, else, switch", "for, while, do", "goto, break, continue", "Code that may fail is placed in a try block."));
        l.add(n("The new operator is used to", "Allocate memory dynamically", "Delete memory", "Define a class", "Print output", "delete releases memory allocated by new."));
        l.add(n("A template in C++ is used for", "Generic programming", "Memory deletion", "File handling only", "Operator removal", "One function works with many data types."));
        l.add(n("Which of these is NOT an object-oriented language?", "C", "C++", "Java", "Python", "C is a procedural language."));
        l.add(n("Which was the first object-oriented language?", "Simula", "C++", "Java", "Python", "Simula introduced classes and objects."));
        l.add(n("Early binding is also called", "Static binding", "Dynamic binding", "Late binding", "Run-time binding", "The function call is resolved at compile time."));
        l.add(n("Late binding is also called", "Dynamic binding", "Static binding", "Compile-time binding", "Early binding", "It is resolved at run time using virtual functions."));
        l.add(n("The relationship 'has-a' is called", "Composition or aggregation", "Inheritance", "Overloading", "Polymorphism", "'Is-a' represents inheritance."));
        l.add(n("The relationship 'is-a' is represented by", "Inheritance", "Composition", "Aggregation", "Friendship", "A Dog is an Animal."));
        l.add(n("Message passing in OOP means", "Objects communicate by calling methods", "Sending email", "Printing messages", "Using files", "Objects send requests to other objects."));
        l.add(n("In C++, which operator is used to take input from the keyboard?", ">> with cin", "<< with cout", "= with cin", "// with cin", "cin >> x; reads a value."));
        l.add(n("In C++, which operator is used to print output?", "<< with cout", ">> with cin", "+ with cin", "% with cout", "cout << x; prints x."));
        l.add(n("A reference variable in C++ is", "An alias for another variable", "A pointer to a pointer", "A copy of a variable", "A constant only", "It is declared using &."));
        l.add(n("A vtable is used to", "Support virtual function calls", "Store static variables", "Store constants", "Handle exceptions", "It holds pointers to the virtual functions."));
        l.add(n("Which is an advantage of OOP?", "Code reusability", "Slower execution always", "No need for design", "More global variables", "Inheritance and modularity enable reuse."));
        l.add(n("A namespace is used to", "Avoid name conflicts", "Create objects", "Delete memory", "Declare friends", "std is the standard namespace in C++."));
        l.add(n("Which keyword is used for inheritance in C++ syntax class B : public A?", "The colon (:)", "extends", "implements", "inherits", "C++ uses a colon, Java uses extends."));
        return l;
    }
}
