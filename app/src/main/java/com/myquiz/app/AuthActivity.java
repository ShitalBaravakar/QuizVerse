package com.myquiz.app;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;

public class AuthActivity extends AppCompatActivity {
    private FirebaseAuth auth;
    private EditText name, email, password;
    private Button submit, forgot;
    private android.view.ViewGroup card;
    private View boxRole;
    private com.google.android.material.textfield.TextInputLayout tlName;
    private com.google.android.material.button.MaterialButtonToggleGroup tgRole;
    private android.widget.TextView tvStatus, tvTitle, tvSubtitle;
    private boolean working = false;
    private boolean registerMode = false;

    /** Password limits (apply when CREATING an account; login accepts any existing password). */
    private static final int PASS_MIN = 6, PASS_MAX = 20;
    private static final int NAME_MIN = 3, NAME_MAX = 40;
    private static final int EMAIL_MAX = 60;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_auth);
        AnimatedBackground.attach(this);
        auth = FirebaseAuth.getInstance();
        card = findViewById(R.id.cardAuth);
        name = findViewById(R.id.etName);
        email = findViewById(R.id.etEmail);
        setupEmailSuggestions();
        password = findViewById(R.id.etPassword);
        tvStatus = findViewById(R.id.tvStatus);
        tvTitle = findViewById(R.id.tvTitle);
        tvSubtitle = findViewById(R.id.tvSubtitle);
        tlName = findViewById(R.id.tlName);
        boxRole = findViewById(R.id.boxRole);
        tgRole = findViewById(R.id.tgRole);
        tgRole.check(R.id.btnRoleStudent);
        submit = findViewById(R.id.btnSubmit);
        forgot = findViewById(R.id.btnForgot);
        Anim.pressEffect(submit);

        // typing limits: nobody can type more than these (login still works for older, longer passwords)
        name.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(NAME_MAX)});
        email.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(EMAIL_MAX)});

        // Login / Create account tabs: the same card changes (name + role appear only when creating an account)
        com.google.android.material.button.MaterialButtonToggleGroup tg = findViewById(R.id.tgMode);
        tg.check(R.id.btnTabLogin);
        tg.addOnButtonCheckedListener((g, id, checked) -> {
            if (checked && !working) setMode(id == R.id.btnTabRegister);
        });

        // Forgot password: type your email, tap this, and Firebase mails a link to set a new password
        forgot.setOnClickListener(v -> {
            if (working) return;
            hideKeyboard();
            clearStatus();
            if (!validEmail()) { toast("Type your registered email above, then tap Forgot password?"); return; }
            final String mail = emailText();
            forgot.setEnabled(false);
            auth.sendPasswordResetEmail(mail)
                    .addOnSuccessListener(x -> {
                        forgot.setEnabled(true);
                        Toast.makeText(this, "Link sent to " + mail + ". Open it (check Spam too) and set a new password.",
                                Toast.LENGTH_LONG).show();
                    })
                    .addOnFailureListener(e -> { forgot.setEnabled(true); toast("Could not send link: " + friendly(e)); });
        });

        submit.setOnClickListener(v -> { if (registerMode) doRegister(); else doLogin(); });
        password.setOnEditorActionListener((tv, action, ev) -> {
            if (action == android.view.inputmethod.EditorInfo.IME_ACTION_DONE) { submit.performClick(); return true; }
            return false;
        });

        // entrance animation: logo pops in, then the card and each of its rows slide up one after another
        Anim.popIn(findViewById(R.id.ivLogo), 0);
        card.setAlpha(0f);
        card.setTranslationY(Ui.dp(this, 40));
        card.animate().alpha(1f).translationY(0f).setStartDelay(250).setDuration(450)
                .setInterpolator(new android.view.animation.DecelerateInterpolator(1.8f)).start();
        for (int i = 0; i < card.getChildCount(); i++) Anim.enter(card.getChildAt(i), i + 3);
        Anim.fadeIn(findViewById(R.id.tvFooter), 900);
        tvTitle.setTranslationX(-Ui.dp(this, 40));
        tvTitle.animate().translationX(0f).setStartDelay(500).setDuration(450)
                .setInterpolator(new android.view.animation.DecelerateInterpolator(1.8f)).start();
    }

    /** Switches the card between "Login" and "Create account" with a smooth animation. */
    private void setMode(boolean reg) {
        if (registerMode == reg) return;
        registerMode = reg;
        clearStatus();
        android.transition.TransitionManager.beginDelayedTransition(card, new android.transition.AutoTransition());
        tlName.setVisibility(reg ? View.VISIBLE : View.GONE);
        boxRole.setVisibility(reg ? View.VISIBLE : View.GONE);
        forgot.setVisibility(reg ? View.GONE : View.VISIBLE);
        tvTitle.setText(reg ? "Create your account" : "Welcome back");
        tvSubtitle.setText(reg ? "Join QuizVerse in a minute" : "Log in to continue learning");
        submit.setText(reg ? "Create account" : "Login");
    }

    private void doLogin() {
        if (working) return;
        hideKeyboard();
        clearStatus();
        if (!validEmail()) return;
        if (password.getText().length() == 0) { toast("Enter your password"); return; }
        busy(true);
        auth.signInWithEmailAndPassword(emailText(), password.getText().toString())
                .addOnSuccessListener(r -> {
                    FirebaseUser lu = r.getUser();
                    rememberUser(emailText(), lu != null ? lu.getDisplayName() : null);
                    goMain();
                })
                .addOnFailureListener(e -> { busy(false); toast("Login failed: " + friendly(e)); });
    }

    private void doRegister() {
        if (working) return;
        hideKeyboard();
        clearStatus();
        String fullName = name.getText().toString().trim().replaceAll("\\s+", " ");
        if (fullName.length() < NAME_MIN) {
            toast("Enter your full name (at least " + NAME_MIN + " letters) - it is printed on your certificate");
            return;
        }
        if (!fullName.matches("[\\p{L} .'-]+")) {
            toast("Name can have only letters, spaces, . ' -");
            return;
        }
        if (!validEmail()) return;
        String pwError = passwordError(password.getText().toString());
        if (pwError != null) { toast(pwError); return; }
        final boolean asTeacher = tgRole.getCheckedButtonId() == R.id.btnRoleTeacher;
        busy(true);
        auth.createUserWithEmailAndPassword(emailText(), password.getText().toString())
                .addOnSuccessListener(r -> {
                    rememberUser(emailText(), fullName);
                    FirebaseUser u = r.getUser();
                    if (u == null) { goMain(); return; }
                    UserProfileChangeRequest req = new UserProfileChangeRequest.Builder().setDisplayName(fullName).build();
                    u.updateProfile(req).addOnCompleteListener(t -> {
                        UserStore.create(u.getUid(), fullName, u.getEmail(), asTeacher ? "teacher" : "student", null, task -> goMain());
                    });
                })
                .addOnFailureListener(e -> { busy(false); toast("Register failed: " + friendly(e)); });
    }

    private String emailText() { return email.getText().toString().trim().toLowerCase(java.util.Locale.ROOT); }

    private boolean validEmail() {
        String e = emailText();
        if (TextUtils.isEmpty(e) || !Patterns.EMAIL_ADDRESS.matcher(e).matches()) {
            toast("Enter a valid email address");
            return false;
        }
        return true;
    }

    /** Returns an error message, or null if the new password is OK. */
    private static String passwordError(String p) {
        if (p.length() < PASS_MIN || p.length() > PASS_MAX)
            return "Password must be " + PASS_MIN + " to " + PASS_MAX + " characters";
        if (p.contains(" ")) return "Password cannot contain spaces";
        boolean letter = false, digit = false;
        for (char c : p.toCharArray()) {
            if (Character.isLetter(c)) letter = true;
            if (Character.isDigit(c)) digit = true;
        }
        if (!letter || !digit) return "Password needs at least one letter and one number";
        return null;
    }

    /** While a request runs: the button is disabled, taps are ignored and it shows what is happening. */
    private void busy(boolean on) {
        working = on;
        submit.setEnabled(!on);
        submit.setText(on ? (registerMode ? "Creating account..." : "Logging in...") : (registerMode ? "Create account" : "Login"));
    }

    private void hideKeyboard() {
        android.view.inputmethod.InputMethodManager imm =
                (android.view.inputmethod.InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        View f = getCurrentFocus();
        if (imm != null && f != null) imm.hideSoftInputFromWindow(f.getWindowToken(), 0);
    }

    private void clearStatus() { tvStatus.setVisibility(View.GONE); }

    private static String friendly(Exception e) {
        if (e instanceof FirebaseAuthException) {
            switch (((FirebaseAuthException) e).getErrorCode()) {
                case "ERROR_EMAIL_ALREADY_IN_USE": return "This email is already registered. Please login.";
                case "ERROR_INVALID_EMAIL": return "Email address is not valid.";
                case "ERROR_WEAK_PASSWORD": return "Password is too weak.";
                case "ERROR_USER_NOT_FOUND": return "No account with this email. Create a new account.";
                case "ERROR_WRONG_PASSWORD":
                case "ERROR_INVALID_CREDENTIAL": return "Wrong email or password.";
                case "ERROR_USER_DISABLED": return "This account is disabled.";
                case "ERROR_TOO_MANY_REQUESTS": return "Too many attempts. Try again later.";
            }
        }
        String m = e.getMessage();
        if (m != null && m.toLowerCase().contains("network")) return "No internet connection.";
        return m == null ? "Something went wrong" : m;
    }

    private void goMain() {
        Intent i = new Intent(this, MainActivity.class);
        i.putExtra("fromLogin", true);
        startActivity(i);
        finish();
    }

    /** Message stays on screen (red text under the form) and also pops up as a toast. */
    private static final String PREFS = "quizverse_login";
    private static final String KEY_EMAILS = "emails";   // older versions: emails only
    private static final String KEY_USERS = "users";     // "email<TAB>name"

    /** email -> name (name may be empty) of everyone who logged in or registered on this phone. */
    private java.util.Map<String, String> savedUsers() {
        java.util.Map<String, String> m = new java.util.TreeMap<>();
        android.content.SharedPreferences sp = getSharedPreferences(PREFS, MODE_PRIVATE);
        for (String e : sp.getStringSet(KEY_EMAILS, new java.util.HashSet<>())) m.put(e, "");
        for (String x : sp.getStringSet(KEY_USERS, new java.util.HashSet<>())) {
            String[] p = x.split("\t", 2);
            if (p[0].isEmpty()) continue;
            m.put(p[0], p.length > 1 ? p[1] : "");
        }
        return m;
    }

    /**
     * Email AND name boxes suggest what was used on this phone before. Tap a suggestion to fill it in;
     * choosing a name or an email also fills the other box.
     */
    private void setupEmailSuggestions() {
        final java.util.Map<String, String> users = savedUsers();
        final java.util.List<String> emails = new java.util.ArrayList<>(users.keySet());
        final java.util.List<String> names = new java.util.ArrayList<>();
        for (String n : users.values()) if (!n.isEmpty() && !names.contains(n)) names.add(n);
        java.util.Collections.sort(names);

        final android.widget.AutoCompleteTextView acEmail = (android.widget.AutoCompleteTextView) email;
        final android.widget.AutoCompleteTextView acName = (android.widget.AutoCompleteTextView) name;
        acEmail.setAdapter(new android.widget.ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, emails));
        acName.setAdapter(new android.widget.ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, names));
        acEmail.setThreshold(1);
        acName.setThreshold(1);

        acEmail.setOnItemClickListener((p, v, pos, id) -> {
            String n = users.get(String.valueOf(p.getItemAtPosition(pos)));
            if (n != null && !n.isEmpty()) acName.setText(n, false);
        });
        acName.setOnItemClickListener((p, v, pos, id) -> {
            String picked = String.valueOf(p.getItemAtPosition(pos));
            for (java.util.Map.Entry<String, String> en : users.entrySet())
                if (en.getValue().equals(picked)) { acEmail.setText(en.getKey(), false); break; }
        });

        // show the saved list as soon as a box is tapped (even when empty)
        acEmail.setOnClickListener(v -> { if (!emails.isEmpty()) acEmail.showDropDown(); });
        acEmail.setOnFocusChangeListener((v, has) -> { if (has && !emails.isEmpty()) acEmail.showDropDown(); });
        acName.setOnClickListener(v -> { if (!names.isEmpty()) acName.showDropDown(); });
        acName.setOnFocusChangeListener((v, has) -> { if (has && !names.isEmpty()) acName.showDropDown(); });
    }

    private void rememberUser(String e, String n) {
        if (e == null || e.isEmpty()) return;
        java.util.Map<String, String> users = savedUsers();
        String old = users.get(e);
        users.put(e, n != null && !n.trim().isEmpty() ? n.trim() : (old == null ? "" : old));
        java.util.Set<String> out = new java.util.HashSet<>();
        for (java.util.Map.Entry<String, String> en : users.entrySet()) out.add(en.getKey() + "\t" + en.getValue());
        getSharedPreferences(PREFS, MODE_PRIVATE).edit().putStringSet(KEY_USERS, out).apply();
    }

    private void toast(String m) {
        tvStatus.setText(m);
        tvStatus.setVisibility(View.VISIBLE);
        Anim.shake(card);
        Toast.makeText(this, m, Toast.LENGTH_LONG).show();
    }
}
