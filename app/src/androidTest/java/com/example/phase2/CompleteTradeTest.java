package com.example.phase2;

import static androidx.test.espresso.Espresso.onData;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.pressBack;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.anything;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.phase2.menus.LoginActivity;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Two traders agree to a sample trade and confirm it, then it shows on the profile screen.
 * Needs a fresh install, so CI clears the app's data first.
 */
@RunWith(AndroidJUnit4.class)
public class CompleteTradeTest {

    @Rule
    public ActivityScenarioRule<LoginActivity> rule = new ActivityScenarioRule<>(LoginActivity.class);

    private static void signIn(String username, String password) {
        onView(withId(R.id.editTextTextPersonName)).perform(replaceText(username));
        onView(withId(R.id.editTextTextPassword)).perform(replaceText(password), closeSoftKeyboard());
        onView(withId(R.id.login)).perform(click());
    }

    private static void openFirstTrade() {
        onView(withText(R.string.trader_option2)).perform(click());
        onData(anything()).inAdapterView(withId(R.id.tradesList1)).atPosition(0).perform(click());
    }

    private static void signOut() {
        onView(withId(R.id.textView16)).perform(click());
    }

    @Test
    public void aCompletedTradeShowsOnTheProfile() {
        signIn("Trader2", "Password2");
        onView(withText(R.string.trader_option6)).perform(click());
        onView(withId(R.id.textView13)).check(matches(withText(R.string.noTradingPartners)));
        pressBack();
        openFirstTrade();
        onView(withId(R.id.button6)).perform(click()); // agree
        pressBack();
        pressBack();
        signOut();

        signIn("Arjun", "Password3");
        openFirstTrade();
        onView(withId(R.id.button6)).perform(click());
        onView(withId(R.id.confirmButton)).perform(click());
        pressBack();
        pressBack();
        signOut();

        signIn("Trader2", "Password2");
        openFirstTrade();
        onView(withId(R.id.confirmButton)).perform(click()); // completes it and goes back
        pressBack();
        onView(withText(R.string.trader_option6)).perform(click());
        onView(withId(R.id.textView13)).check(matches(withText("Arjun (1 trade)")));
        onData(anything()).inAdapterView(withId(R.id.recent_trades)).atPosition(0)
                .check(matches(withText("Bike")));
    }
}
