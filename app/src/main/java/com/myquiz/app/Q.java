package com.myquiz.app;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Helper for the subject question banks: write the correct answer first, options are shuffled automatically. */
public class Q {
    public static Question make(String topic, String text, String correct, String w1, String w2, String w3, String expl) {
        List<String> opts = new ArrayList<>();
        opts.add(correct); opts.add(w1); opts.add(w2); opts.add(w3);
        Collections.shuffle(opts);
        return new Question(text, opts.toArray(new String[0]), opts.indexOf(correct), "", expl, topic);
    }
}
