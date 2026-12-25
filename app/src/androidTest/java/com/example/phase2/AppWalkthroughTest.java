package com.example.phase2;

import static androidx.test.espresso.Espresso.onData;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.pressBack;
import static androidx.test.espresso.action.ViewActions.clearText;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.anything;
import static org.hamcrest.Matchers.containsString;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.phase2.menus.LoginActivity;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * End-to-end smoke test on a device: sign in with a seeded account, browse
 * items, search, and open an item. CI records the screen while it runs to
 * produce the demo video, so it pauses briefly between steps.
 */
@RunWith(AndroidJUnit4.class)
public class AppWalkthroughTest {

    @Rule
    public ActivityScenarioRule<LoginActivity> rule = new ActivityScenarioRule<>(LoginActivity.class);

    private static void pause(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @Test
    public void signInBrowseAndSearchItems() {
        pause(1500);
        onView(withId(R.id.editTextTextPersonName)).perform(typeText("Trader2"));
        onView(withId(R.id.editTextTextPassword)).perform(typeText("Password2"), closeSoftKeyboard());
        pause(600);
        onView(withId(R.id.login)).perform(click());
        pause(1500);

        onView(withText(R.string.trader_option1)).perform(click());
        pause(1500);
        // Trader2 wants Arjun's bike and Arjun wants Trader2's textbook, so it's listed first.
        onData(anything()).inAdapterView(withId(R.id.selectItem)).atPosition(0)
                .check(matches(withText(allOf(containsString("Mountain bike"),
                        containsString("Good swap"), containsString("Calculus textbook")))));

        onView(withId(R.id.searchItems)).perform(typeText("book"), closeSoftKeyboard());
        pause(1500);
        onView(withText(containsString("The Hobbit"))).check(matches(isDisplayed()));

        onView(withId(R.id.searchItems)).perform(clearText(), typeText("sports"), closeSoftKeyboard());
        pause(1500);
        onView(withText(containsString("Bike helmet"))).check(matches(isDisplayed()));

        onData(anything()).inAdapterView(withId(R.id.selectItem)).atPosition(0).perform(click());
        pause(2500);
        onView(withId(R.id.itemName)).check(matches(isDisplayed()));
        pressBack();
        pause(1000);
        pressBack();
        pause(800);

        onView(withText(R.string.trader_option2)).perform(click());
        pause(2000);
        pressBack();
        pause(1000);
    }
}
