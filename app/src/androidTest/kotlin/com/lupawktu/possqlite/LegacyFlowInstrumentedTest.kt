package com.lupawktu.possqlite

import android.content.Context
import android.view.View
import android.widget.EditText
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.UiController
import androidx.test.espresso.ViewAction
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.typeText
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.BySelector
import androidx.test.uiautomator.UiDevice
import java.util.regex.Pattern
import kotlin.concurrent.thread
import org.hamcrest.Matcher
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * End-to-end legacy UI flow verification (phase-02 interview decision #3):
 * drives register → login → create store → main menu → product screen through
 * the real activities, to prove the Kotlin conversion of the data/logic
 * packages left the whole legacy flow working. FATALs are checked separately
 * via logcat (no screenshots, per the decision).
 *
 * The flow is made deterministic by:
 *  - clearing the "Sesi" prefs first, so LoginActivity does NOT auto-login
 *    (its onCreate auto-successLogins when a session persists), and
 *  - using a timestamp-unique username/email, so the new user always has 0
 *    stores → LoginActivity routes to CreateNewStore (not MainMenu), and the
 *    user table's PK / UNIQUE(email) never collide with earlier runs.
 *
 * ActivityScenario is launched manually inside the test (rather than via
 * ActivityScenarioRule) so the @Before state-clear is guaranteed to run
 * BEFORE LoginActivity's onCreate reads the prefs/DB.
 *
 * SYSTEM PROMPT HANDLING (Android 15 / API 35 test device): after a credential
 * form is submitted, Google's password manager may pop a "Save password?"
 * window (a separate system window, type 2038) that grabs focus and stalls
 * Espresso with RootViewWithoutFocusException — and it can appear SEVERAL
 * SECONDS after the submit, so polling only right after each submit is not
 * enough (proven on device: the prompt showed up during the login step).
 * A background watcher thread (started in @Before) therefore polls for the
 * prompt for the WHOLE test and taps its dismiss button via UiAutomator,
 * which runs at the accessibility level and sees ALL windows (Espresso
 * cannot). The device's autofill is left ENABLED; the older device-level
 * workaround (settings put secure autofill_service "") is no longer needed.
 * The importantForAutofill=NO in disableAutofill() stays as defense-in-depth
 * for devices where the framework honours it.
 */
@RunWith(AndroidJUnit4::class)
class LegacyFlowInstrumentedTest {

    private val context: Context
        get() = InstrumentationRegistry.getInstrumentation().targetContext

    private val uiDevice: UiDevice by lazy {
        UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
    }

    /**
     * Matches the save-password prompt's dismiss button across GMS /
     * password-manager wording variants. UiAutomator 2.3 has no
     * By.textMatches(String); By.text(Pattern) is the regex route. The .*
     * wrapper makes it robust whether the framework matches the pattern
     * fully or partially; CASE_INSENSITIVE covers capitalisation. Deliberately
     * excludes "Save" — we never want to save the password.
     */
    private val dismissSelector: BySelector = By.text(
        Pattern.compile(".*(Never|Not now|Don'?t save|No thanks).*", Pattern.CASE_INSENSITIVE)
    )

    @Volatile private var watchForPrompt = false
    private var promptWatcher: Thread? = null

    private val unique = "f${System.currentTimeMillis()}"
    private var scenario: ActivityScenario<LoginActivity>? = null

    @Before
    fun clearState() {
        context.getSharedPreferences("Sesi", Context.MODE_PRIVATE).edit().clear().commit()
        context.deleteDatabase("dbPos")

        // The save-password prompt can show up SEVERAL seconds after a
        // credential submit, so a background watcher dismisses it whenever it
        // appears instead of polling only right after each submit. It must
        // never fail the test: any UiAutomator hiccup is swallowed (a missed
        // prompt simply means Espresso's own focus wait will time out).
        watchForPrompt = true
        promptWatcher = thread(name = "save-password-watcher", isDaemon = true) {
            while (watchForPrompt) {
                try {
                    uiDevice.findObjects(dismissSelector).firstOrNull()?.click()
                } catch (_: Throwable) {
                    // Watcher must never fail the test.
                }
                Thread.sleep(PROMPT_POLL_MS)
            }
        }
    }

    @After
    fun tearDown() {
        watchForPrompt = false
        promptWatcher?.join(2_000)
        promptWatcher = null
        scenario?.close()
        scenario = null
    }

    /**
     * Excludes a field from the autofill / password-save framework BEFORE any
     * text is entered. Without this, Android 15's system password manager pops
     * a "Save password?" window (a separate system window, type 2038) right
     * after a credential form is submitted; that window steals focus, so the
     * next field's typeText lands nowhere and the flow stalls. Setting
     * IMPORTANT_FOR_AUTOFILL_NO on the password field keeps the system from
     * treating the form as a credential to save. Test-only — no app change.
     */
    private fun disableAutofill(): ViewAction = object : ViewAction {
        override fun getConstraints(): Matcher<View> = isDisplayed()
        override fun perform(uiController: UiController, view: View) {
            view.importantForAutofill = View.IMPORTANT_FOR_AUTOFILL_NO
        }

        override fun getDescription(): String = "disable autofill / password-save on field"
    }

    /**
     * Types [text] into field [viewId] and verifies it landed.
     *
     * Android's save-password prompt can grab focus mid-typeText: the watcher
     * thread dismisses the prompt, but the stolen keystrokes are gone (seen on
     * device: the login username field stayed empty after a "successful"
     * typeText). On a mismatch the value is set deterministically instead — a
     * ViewAction runs against the view itself and does not depend on window
     * focus — and the final check throws with a precise message if the field
     * still does not hold [text].
     */
    private fun typeTextAndVerify(viewId: Int, text: String) {
        try {
            onView(withId(viewId)).perform(typeText(text))
        } catch (_: Exception) {
            // Focus stolen for the full 10s — fall through to the set below.
        }
        if (textLanded(viewId, text)) return
        onView(withId(viewId)).perform(setText(text))
        onView(withId(viewId)).check(matches(withText(text)))
    }

    private fun textLanded(viewId: Int, text: String): Boolean =
        try {
            onView(withId(viewId)).check(matches(withText(text)))
            true
        } catch (_: AssertionError) {
            false
        }

    /** Sets the field's text directly (focus-independent); typing fallback. */
    private fun setText(text: String): ViewAction = object : ViewAction {
        override fun getConstraints(): Matcher<View> = isDisplayed()
        override fun perform(uiController: UiController, view: View) {
            (view as EditText).setText(text)
        }

        override fun getDescription(): String = "set text to \"$text\""
    }

    private companion object {
        /** How often the background watcher polls for the save-password prompt. */
        private const val PROMPT_POLL_MS = 150L
    }

    @Test
    fun register_login_createStore_reachesProductScreen() {
        scenario = ActivityScenario.launch(LoginActivity::class.java)

        // 1. Login screen → tap "register" → RegisterActivity.
        onView(withId(R.id.register)).perform(click())

        // 2. Fill the registration form and submit.
        onView(withId(R.id.username)).perform(typeText("${unique}u"))
        onView(withId(R.id.name)).perform(typeText("Flow User"))
        onView(withId(R.id.email)).perform(typeText("${unique}@e.com"))
        onView(withId(R.id.password)).perform(disableAutofill(), typeText("Password1"))
        onView(withId(R.id.register)).perform(click())

        // 3. "Registration Success." dialog appears → tap OK → back to Login.
        onView(withText("Registration Success.")).check(matches(isDisplayed()))
        onView(withText("OK")).perform(click())
        // RegisterActivity.finish() is asynchronous, and Register and Login
        // SHARE the same view IDs (username/password/register): typing before
        // the transition completes lands the text in the dying Register's
        // fields, where it vanishes with the window — that is what left the
        // login username empty on device. Block until LoginActivity is
        // RESUMED again, i.e. Register is fully gone, before typing.
        // (androidx.test:core 1.8.0-alpha04 renamed moveStateTo(ActivityScenario.State)
        //  to moveToState(androidx.lifecycle.Lifecycle.State).)
        checkNotNull(scenario).moveToState(Lifecycle.State.RESUMED)

        // 4. Log in with the credentials just registered. typeTextAndVerify
        //    proves each field's content so a keystroke stolen by the system
        //    save-password prompt fails HERE with a precise message instead of
        //    confusingly at CreateNewStore.
        typeTextAndVerify(R.id.username, "${unique}u")
        onView(withId(R.id.password)).perform(disableAutofill())
        typeTextAndVerify(R.id.password, "Password1")
        onView(withId(R.id.login)).perform(click())

        // 5. New user has 0 stores → CreateNewStore. Fill it and create. The
        //    login submit can also trigger a save-password prompt, so these
        //    fields get the same steal-proof typing as the login form.
        onView(withId(R.id.storename)).check(matches(isDisplayed()))
        typeTextAndVerify(R.id.storename, "Flow Store")
        typeTextAndVerify(R.id.description, "flow description")
        typeTextAndVerify(R.id.address, "flow address")
        onView(withId(R.id.create)).perform(click())

        // 6. → MainMenu → tap the Product tile.
        onView(withId(R.id.product)).check(matches(isDisplayed()))
        onView(withId(R.id.product)).perform(click())

        // 7. → ProductCategory: toolbar title + FAB prove it loaded.
        onView(withText("Product & Category")).check(matches(isDisplayed()))
        onView(withId(R.id.fab_add)).check(matches(isDisplayed()))
    }
}
