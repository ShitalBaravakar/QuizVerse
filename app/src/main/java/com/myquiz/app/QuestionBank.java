package com.myquiz.app;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Categories and questions. 9 college subjects + Aptitude & Reasoning = 10 quizzes.
 */
public class QuestionBank {

    public static class Category {
        public final String id, name, description;
        public Category(String id, String name, String description) {
            this.id = id; this.name = name; this.description = description;
        }
    }

    /** Subjects students see: built-in (except the ones the teacher deleted) + subjects added by the teacher. */
    public static List<Category> categories() {
        List<Category> l = new ArrayList<>();
        for (Category c : allCategories()) if (!CustomSubjects.isHidden(c.id)) l.add(c);
        return l;
    }

    /** Every subject including the hidden built-in ones (teacher screens, old results). */
    public static List<Category> allCategories() {
        List<Category> l = new ArrayList<>();
        l.add(new Category("cat_apt", "Aptitude & Reasoning", "Quantitative logic, speed calculations, and puzzles"));
        l.add(new Category("sub_osy", "Operating System (OSY)", "Processes, scheduling, memory, files, Linux"));
        l.add(new Category("sub_ste", "Software Engineering (STE)", "SDLC, testing, UML, Agile, quality"));
        l.add(new Category("sub_mgmt", "Management", "Principles, leadership, HR, marketing, quality"));
        l.add(new Category("sub_acn", "Advance Computer Networking", "OSI, TCP/IP, routing, protocols, security"));
        l.add(new Category("sub_oop", "Object Oriented Programming", "Classes, inheritance, polymorphism, C++ basics"));
        l.add(new Category("sub_ds", "Data Structure", "Stack, queue, trees, graphs, sorting, hashing"));
        l.add(new Category("sub_java", "Java", "Core Java, OOP, collections, threads, exceptions"));
        l.add(new Category("sub_py", "Python", "Syntax, data types, functions, OOP, files"));
        l.add(new Category("sub_dbms", "DBMS", "ER model, normalization, SQL, transactions"));
        l.addAll(CustomSubjects.categories());   // subjects added by the teacher
        return l;
    }

    /** Number of questions shown in one quiz attempt. */
    public static final int QUIZ_SIZE = 20;

    /** Total questions stored for a category (the question bank). */
    public static int bankSize(String categoryId) {
        return getAll(categoryId).size();
    }

    /** One quiz attempt: random QUIZ_SIZE questions out of the bank (or all, if fewer). */
    public static List<Question> get(String categoryId) { return get(categoryId, 0); }

    /** count > 0 = exact number of questions wanted (exam); 0 = the subject's normal quiz size. */
    public static List<Question> get(String categoryId, int count) {
        List<Question> all = new ArrayList<>(getAll(categoryId));
        Collections.shuffle(all);
        int size = count > 0 ? count : CustomSubjects.isCustom(categoryId) ? CustomSubjects.quizSize(categoryId) : QUIZ_SIZE;
        return new ArrayList<>(all.subList(0, Math.min(size, all.size())));
    }

    /** Questions for the "Revision Quiz" built from the Mistake Notebook. */
    public static List<Question> revisionSet = new ArrayList<>();
    public static final String REVISION = "revision";

    public static String nameOf(String id) {
        if (REVISION.equals(id)) return "Revision: Missed Concepts";
        for (Category c : allCategories()) if (c.id.equals(id)) return c.name;
        return id;
    }

    private static Question q(String t, int c, String a, String b, String c2, String d,
                              String hint, String expl, String topic) {
        return new Question(t, new String[]{a, b, c2, d}, c, hint, expl, topic);
    }

    public static List<Question> getAll(String categoryId) {
        if (CustomSubjects.isCustom(categoryId)) return CustomSubjects.questions(categoryId);
        List<Question> l = new ArrayList<>();
        switch (categoryId) {
            case "sub_osy": return OsyQuestions.all();
            case "sub_ste": return SteQuestions.all();
            case "sub_mgmt": return MgmtQuestions.all();
            case "sub_acn": return AcnQuestions.all();
            case "sub_oop": return OopQuestions.all();
            case "sub_ds": return DsQuestions.all();
            case "sub_java": return JavaQuestions.all();
            case "sub_py": return PyQuestions.all();
            case "sub_dbms": return DbmsQuestions.all();
            case "cat_apt":
                l.add(q("A train running at 72 km/h crosses a pole in 15 seconds. What is the length of the train?", 1,
                        "250 meters", "300 meters", "360 meters", "400 meters",
                        "Convert km/h to m/s by multiplying with 5/18.",
                        "72 km/h = 72 x 5/18 = 20 m/s. Distance = Speed x Time = 20 x 15 = 300 meters.",
                        "Speed and Distance"));
                l.add(q("If two unbiased coins are tossed together, what is the probability of getting at least one Head?", 2,
                        "1/4", "1/2", "3/4", "1",
                        "1 minus the probability of getting two tails.",
                        "Sample space: {HH, HT, TH, TT}. Outcomes with at least one head: 3 out of 4.",
                        "Probability"));
                l.addAll(AptQuestions.all());
                break;
        }
        return l;
    }
}
