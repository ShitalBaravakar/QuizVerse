QUIZVERSE
=========
An Android quiz and exam app for college students and teachers.
Package name: com.myquiz.app
Language: Java   |   Min SDK 29 (Android 10)   |   Target SDK 34
Backend: Firebase Authentication + Cloud Firestore


1. FEATURES
-----------
Student
  - Practice quizzes on built-in subjects (OS, Software Engineering, Management,
    Networking, OOP, Data Structure, Java, Python, DBMS, Aptitude) and on subjects
    added by the teacher.
  - Hints in practice quizzes (not in exams).
  - Exams given or scheduled by the teacher, with a timer.
  - Results, review of answers with explanations, certificates (with score, percentage and
    PASS / FAIL; pass mark = 40% of all questions, change Grade.PASS_PERCENT).
  - Mistake Notebook and Revision Quiz, Weak Topics, Leaderboard, Notes, AI Coach.
  - AI Doubt Solver: type a doubt -> "Ask AI" (Claude, needs internet + API key once via "AI key") or
    "Offline search" (best matching questions / answers / explanations from the built-in bank). Answers are
    saved on the phone, can be re-read offline and read aloud.
  - Audio Learning Mode: the phone reads a subject aloud (question, answer, explanation) with the built-in
    text-to-speech voice. Play / Pause, Previous / Next, speed, options on / off.
  - Offline Study Mode: flashcards for every subject (Show answer, Save, Got it, Listen). Works without internet;
    progress is kept on the phone.

Teacher
  - Teacher dashboard with all student results.
  - Add subject: just a name and "questions per quiz" (no description). A subject whose name
    already exists (built-in or added earlier, any capital / small letters) cannot be added again.
  - Create exam form: Subject drop-down, exam title, number of questions, duration, start / end.
  - Add, edit and delete subjects and their questions (each question has its own Delete button).
  - Generate 50 questions for a subject automatically from the internet.
  - Give or schedule exams (title, number of questions, duration, time window).
    Only subjects that exist in the app and have questions can be chosen; the number of
    questions cannot be more than the subject has.
  - Reports and export (Excel).
  - "Exam results" screen: only scheduled exams. For each exam: who scheduled it, date,
    opens / closes time, duration, total marks, how many joined / submitted, and every
    student's marks. Also lists students who joined but did not submit, and who did not join.

Exam e-mails and notifications
  - When a teacher creates an exam, every registered student gets an e-mail: teacher name,
    subject, start and end time, duration, total marks and a "Join exam" link.
    (Total marks = number of questions, 1 mark each.)
  - After a student submits an exam, the certificate is e-mailed to him/her automatically.
    Certificates of normal practice quizzes are NOT e-mailed; they are downloaded in the app.
  - After login a student sees a banner on the Home screen for every exam that is live or
    coming up and not yet taken. The banner can be closed with the "Close" button.
  - Teacher notification: every time a student submits an exam the teacher gets
      * a pop-up message while the app is open ("Ravi submitted Unit Test 1: 8 / 10"),
      * a banner on the Home screen listing the new submissions (View results / Close),
      * an e-mail (student, exam, marks). Switch this off with MAIL_TEACHER_ON_SUBMIT = false
        in SheetSync.java if the daily e-mail limit is a problem.
    The teacher's e-mail is saved in the exam when it is created, so exams created before this
    update send no e-mail (the pop-up and banner still work).
  - The e-mails are sent by a free Google Apps Script: see SHEET_SETUP.txt (one-time setup).

Exam security (scheduled exams only)
  - Screenshots and screen recording are blocked ONLY during a scheduled exam (and on its result / review page).
    Practice quizzes, results, Mistake Notebook, AI Coach etc. can be screenshotted normally.
  - Leaving the app 3 times submits the exam. (Practice quizzes do not count leaving.)
  - There is NO screen pinning any more (no "App is pinned" message, and the phone does not lock when the quiz ends).
  - Exit button in every quiz: leave without submitting (e.g. wrong subject chosen). In an exam a student can exit at most
    2 times; after that the exam cannot be started again.

Class exam (teacher)
  - In "Create exam" switch on "Class exam (only students in the class)". A 4-digit class code is shown to the teacher
    (write it on the board). Students must type it to start, so students at home cannot take the exam.
  - Only a hash of the code is stored, so students cannot read it from the database. Lost the code? Open the exam in the
    teacher's Exams list and choose "New class code" (the old code stops working for new starts).
  - No e-mail is sent for a class exam. The Home banner / exam list tell students "Class exam - ask your teacher for the code".
  - 5 wrong codes in a row lock the code box for 1 minute.

Quiz screen
  - Back / Skip / Next. Skip leaves a question unanswered (counted under "Skipped" on the result page).
  - The grid button (top right) shows all question numbers (filled = answered) and jumps to any question.
  - Submitting with unanswered questions asks for confirmation; an exam always asks "Submit exam?".

Look and feel
  - All pop-ups use one standard style (rounded card, real buttons). All buttons are rounded; Delete links are real buttons.
  - Logout button is at the top of the Home screen (and at the bottom); it asks before logging out.
  - Smooth animations: lists slide in one by one, buttons / cards squeeze when pressed, questions slide, dialogs pop in.


2. SETUP (first time on a new PC)
---------------------------------
1. Install Android Studio and open the QuizVerse folder.
2. Add the Firebase config file:
   a. Open https://console.firebase.google.com and open your project.
   b. Project settings > Your apps > the Android app "com.myquiz.app".
      (If there is none, add an Android app with exactly this package name.)
   c. Download google-services.json.
   d. Copy it to:  QuizVerse\app\google-services.json
      (directly inside the "app" folder, NOT inside app\src)
3. In Firebase enable:
   - Authentication > Sign-in method (the providers the app uses, e.g. Email/Password)
   - Firestore Database (test mode while developing; tighten the rules before release)
4. (Optional, for e-mails) Do the one-time setup in SHEET_SETUP.txt, and publish
   firestore.rules in Firebase Console (Firestore Database > Rules > Publish).
5. In Android Studio: File > Sync Project with Gradle Files, then Run.

Error "File google-services.json is missing" means step 2 was not done, or the file
is in the wrong folder or has the wrong name (it must be exactly google-services.json).

Do not share google-services.json publicly if the repository is public; add
app/google-services.json to .gitignore.


3. HOW QUIZZES WORK
-------------------
Practice quiz (started from the Home screen by choosing a subject)
  - A "Show hint" button is available under every question.
  - Only ONE option is selected at a time. The selected option turns green (right) or red (wrong).
  - The answer can be changed any time: tap another option, or go Back / Next and change it.
    The final selection is what is marked. Wrong final answers go to the Mistake Notebook.

Exam (started from the Exams screen)
  - No hint.
  - Only one tap is allowed per question. The first tap is final; it cannot be changed,
    even after going Back.
  - Timer runs for the whole exam; time up submits automatically.

Hints
  - If the teacher has written a hint for a question it is shown.
  - Otherwise one is made from the right answer, for example:
    The answer starts with "P" and has 8 characters.


4. GENERATING QUESTIONS (no API key needed)
-------------------------------------------
Teacher > Subjects > open a subject > "Generate 50 questions & answers".
Questions are downloaded from the free Open Trivia DB (https://opentdb.com).
  - Needs internet only. No account, no key.
  - Questions are in English. The category is chosen from the subject name;
    General Knowledge is used when nothing matches.
  - Questions already in the subject are skipped.
  - Each question has 4 options and the right answer. Explanation is
    "Correct answer: ...". Teachers can edit or delete any question afterwards.
  - The server allows about 1 request every 5 seconds. If it is busy the app waits
    and tries again.


5. PROJECT STRUCTURE (app/src/main/java/com/myquiz/app)
-------------------------------------------------------
  AuthActivity, SplashActivity     Login and registration
  MainActivity                     Student home (subject list)
  QuizActivity                     Quiz / exam screen (hints, locking, timer, security)
  ResultActivity                   Result and answer review
  ExamsActivity                    List, start and create exams
  SubjectsActivity                 Teacher: manage subjects
  SubjectQuestionsActivity         Teacher: manage questions, generate questions
  QuestionFetcher                  Downloads questions from Open Trivia DB
  QuestionBank, CustomSubjects     Built-in and teacher-added question sources
  *Questions.java                  Built-in question banks
  StudentDashboardActivity,
  TeacherDashboardActivity         Dashboards
  MistakeNotebookActivity, WeakTopicsActivity, LeaderboardActivity,
  CertificateActivity, NotesActivity, ReportActivity, AiCoachActivity
  ExportHelper, XlsxWriter, SheetSync   Export / sync helpers


6. RECENT CHANGES
-----------------
  - Removed the "AI key" button. Question generation now needs no key.
  - Added "Show hint" in practice quizzes; hidden during exams.
  - Practice: one option at a time, can be changed any time (also after Back).
    Exam: the first tap is final.
  - Changed files: QuestionFetcher.java (new), QuizActivity.java,
    SubjectQuestionsActivity.java, res/layout/activity_quiz.xml.
  - Each question in the teacher screen now has a visible "Delete this question" button.
  - Exam e-mails (announcement + certificate), "Join exam" link (quizverse://exam/<id>),
    exam banner on Home, separate Exam results screen, examJoins collection in firestore.rules.
    New files: ExamMail.java, ExamResultsActivity.java. Changed: ExamsActivity, ResultActivity,
    MainActivity, SplashActivity, SheetSync, AndroidManifest, activity_main.xml, firestore.rules.
  - New neat forms (Form.java): Add subject without description; Create exam with a Subject
    drop-down list.
  - AiGenerator.java is no longer used by the app and can be deleted.


7. TROUBLESHOOTING
------------------
  - Build fails on processDebugGoogleServices: see section 2.
  - "Could not reach the internet" while generating: check the phone's connection.
  - Exam e-mails not arriving: SCRIPT_URL / SECRET not set in SheetSync.java, the script was
    not re-deployed as a NEW VERSION, or the daily Gmail limit is used up. Check spam folder too.
  - Exam results screen empty / "permission denied": publish the new firestore.rules.
  - Firestore PERMISSION_DENIED: check Firestore rules and that the user is signed in.
  - Changes not visible: Build > Clean Project, then Build > Rebuild Project.
