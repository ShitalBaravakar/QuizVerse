package com.myquiz.app;

import java.util.ArrayList;
import java.util.List;

public class SteQuestions {
    private static Question n(String t, String c, String a, String b, String d, String e) {
        return Q.make("Software Engineering", t, c, a, b, d, e);
    }

    public static List<Question> all() {
        List<Question> l = new ArrayList<>();
        l.add(n("SDLC stands for", "Software Development Life Cycle", "System Design Logic Code", "Software Data Link Control", "Standard Development Language Cycle", "It describes the phases used to build software."));
        l.add(n("Which model follows strictly sequential phases?", "Waterfall model", "Spiral model", "Agile model", "Prototype model", "Each phase must finish before the next begins."));
        l.add(n("Which model is best when requirements change often?", "Agile", "Waterfall", "V-model", "Big bang only", "Agile welcomes change through short iterations."));
        l.add(n("The Spiral model mainly emphasizes", "Risk analysis", "Documentation only", "Coding speed", "Hardware design", "Every spiral loop includes risk assessment."));
        l.add(n("The Prototype model builds", "A quick working sample of the system", "Only the final product", "Only documents", "Only test cases", "Customers give feedback on the prototype."));
        l.add(n("SRS stands for", "Software Requirements Specification", "System Resource Schedule", "Software Release Summary", "Standard Review Sheet", "SRS documents what the software must do."));
        l.add(n("Which of these is a non-functional requirement?", "Performance", "User login", "Generate report", "Add a record", "Performance, security and usability are non-functional."));
        l.add(n("Black box testing focuses on", "Inputs and outputs without looking at code", "Internal code structure", "Compiler errors", "Hardware faults", "The tester does not need to know the code."));
        l.add(n("White box testing examines", "Internal logic and code structure", "Only the user interface", "Only requirements", "Only installation", "It is also called glass box or structural testing."));
        l.add(n("Unit testing is done on", "Individual modules", "The whole system", "The user's site", "Hardware only", "It checks the smallest testable parts."));
        l.add(n("Integration testing checks", "Interfaces between modules", "Only one function", "User satisfaction", "Network speed", "Modules are combined and tested together."));
        l.add(n("Acceptance testing is performed by", "The customer or end user", "The compiler", "Only developers", "The database", "It decides whether the system is accepted."));
        l.add(n("Regression testing is done to", "Check that changes did not break existing features", "Test only new features", "Design the database", "Write requirements", "Old tests are repeated after a change."));
        l.add(n("Alpha testing is carried out", "At the developer's site", "At the customer's site", "On the internet only", "After release", "Beta testing is done by real users outside."));
        l.add(n("Boundary value analysis tests", "Values at the edges of input ranges", "Only middle values", "Random values only", "Only invalid data types", "Errors often occur at boundaries."));
        l.add(n("High cohesion within a module is", "Desirable", "Undesirable", "Impossible", "Only for hardware", "A module should do one well-defined job."));
        l.add(n("Which coupling level is desirable?", "Low coupling", "High coupling", "Content coupling", "Total coupling", "Low coupling keeps modules independent."));
        l.add(n("Cyclomatic complexity V(G) is calculated as", "E - N + 2", "E + N + 2", "N - E", "E x N", "E is edges and N is nodes of the flow graph."));
        l.add(n("Fixing bugs found after delivery is called", "Corrective maintenance", "Adaptive maintenance", "Perfective maintenance", "Preventive maintenance", "Corrective maintenance repairs defects."));
        l.add(n("Adapting software to a new operating system is", "Adaptive maintenance", "Corrective maintenance", "Perfective maintenance", "Reverse engineering", "It handles changes in the environment."));
        l.add(n("COCOMO is a model for", "Cost estimation", "Software testing", "Code compression", "Network design", "COnstructive COst MOdel estimates effort and cost."));
        l.add(n("Function points measure", "Software size from functionality", "Number of bugs", "Number of programmers", "Hardware speed", "They count inputs, outputs, files and interfaces."));
        l.add(n("In Scrum, a sprint is", "A time-boxed iteration", "A bug report", "A type of test", "A document template", "Sprints usually last one to four weeks."));
        l.add(n("Which is a Scrum role?", "Product Owner", "System Analyst only", "Tester General", "Project Auditor", "Scrum roles: Product Owner, Scrum Master, Development Team."));
        l.add(n("The product backlog is", "An ordered list of required features", "A list of bugs only", "A hardware list", "A test report", "The Product Owner maintains it."));
        l.add(n("Kanban uses", "A visual board of work items", "Only Gantt charts", "Only UML", "Binary trees", "Cards move through columns like To Do, Doing, Done."));
        l.add(n("UML stands for", "Unified Modeling Language", "Universal Machine Logic", "Unique Model Layout", "Unified Memory Library", "UML is a standard for visual modeling."));
        l.add(n("A use case diagram shows", "Actors and their interactions with the system", "Database tables", "Memory layout", "Network cables", "It describes system functionality from the user's view."));
        l.add(n("A class diagram shows", "Static structure of classes and relationships", "Order of messages over time", "System deployment", "Data flow", "It lists attributes, methods and associations."));
        l.add(n("A sequence diagram shows", "Order of messages between objects over time", "Class attributes", "Database schema", "Project schedule", "Time flows from top to bottom."));
        l.add(n("A DFD represents", "Flow of data through a system", "Class hierarchy", "Hardware connections", "Test results", "Data Flow Diagram shows processes, stores and flows."));
        l.add(n("Verification asks", "Are we building the product right?", "Are we building the right product?", "Is the customer happy?", "Is the price right?", "Verification checks conformance to specification."));
        l.add(n("Validation asks", "Are we building the right product?", "Are we building the product right?", "Is the code short?", "Is the team large?", "Validation checks that the product meets user needs."));
        l.add(n("Which CMMI level is called Initial?", "Level 1", "Level 3", "Level 5", "Level 0", "At Level 1 processes are ad hoc and chaotic."));
        l.add(n("Which tool is used for version control?", "Git", "Photoshop", "Excel", "Notepad", "Git tracks changes in source code."));
        l.add(n("Software configuration management controls", "Changes to software items", "Only hardware", "Electricity", "Employee salaries", "It tracks versions and change requests."));
        l.add(n("Feasibility study checks", "Whether the project is practical to build", "Only the code quality", "Only the test results", "Only the user manual", "Technical, economic and operational feasibility are checked."));
        l.add(n("Which is a requirement elicitation technique?", "Interviews", "Compilation", "Debugging", "Linking", "Interviews, surveys and observation gather requirements."));
        l.add(n("Debugging is the process of", "Finding and fixing errors", "Writing requirements", "Drawing diagrams", "Installing software", "Testing detects failures, debugging removes their cause."));
        l.add(n("A walkthrough or code review is", "A static review of code by peers", "A type of compiler", "A runtime test", "A database query", "It finds defects without executing the code."));
        l.add(n("The software crisis refers to", "Problems like late, costly and low-quality software", "A shortage of computers", "A power cut", "A virus outbreak", "It led to the birth of software engineering."));
        l.add(n("Reverse engineering means", "Recovering design from existing code", "Writing code backward", "Deleting old code", "Testing in reverse order", "It analyzes a system to understand its design."));
        l.add(n("Pair programming is a practice of", "Extreme Programming (XP)", "Waterfall", "COCOMO", "RAD only", "Two programmers work together at one computer."));
        l.add(n("CI/CD in DevOps stands for", "Continuous Integration / Continuous Delivery", "Code Inspection / Code Deployment", "Central Index / Central Database", "Compile Input / Compile Debug", "It automates building, testing and releasing."));
        l.add(n("A Gantt chart is used for", "Project scheduling", "Database design", "Code testing", "Memory management", "It shows tasks against a timeline."));
        l.add(n("The Incremental model delivers software", "In small working parts", "All at the end only", "Without requirements", "Only as documents", "Each increment adds functionality."));
        l.add(n("The V-model links each development phase with", "A testing phase", "A marketing phase", "A hardware phase", "A billing phase", "Verification and validation run in parallel."));
        l.add(n("Software reuse helps to", "Reduce cost and development time", "Increase bugs", "Remove testing", "Avoid documentation", "Existing tested components are used again."));
        l.add(n("Which risk management step comes first?", "Risk identification", "Risk monitoring", "Risk mitigation", "Risk closure", "You must find the risks before analyzing them."));
        l.add(n("Which testing checks the system against the whole requirement set?", "System testing", "Unit testing", "Code review", "Walkthrough", "System testing validates the complete integrated system."));
        return l;
    }
}
