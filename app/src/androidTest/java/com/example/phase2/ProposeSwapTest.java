package com.example.phase2;

import static androidx.test.espresso.Espresso.onData;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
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
 * Proposes a permanent two-way trade through every screen and checks that it is still
 * permanent at the end. Needs a fresh install, so CI clears the app's data first.
 */
@RunWith(AndroidJUnit4.class)
public class ProposeSwapTest {

    @Rule
    public ActivityScenarioRule<LoginActivity> rule = new ActivityScenarioRule<>(LoginActivity.class);

    private static void choose(String option) {
        onView(withText(option)).inRoot(isDialog()).perform(click());
        onView(withText("DONE")).inRoot(isDialog()).perform(click());
    }

    @Test
    public void aPermanentSwapStaysPermanent() {
        onView(withId(R.id.editTextTextPersonName)).perform(typeText("Trader2"));
        onView(withId(R.id.editTextTextPassword)).perform(typeText("Password2"), closeSoftKeyboard());
        onView(withId(R.id.login)).perform(click());

        // Arjun's bike is first, because he wants Trader2's textbook.
        onView(withText(R.string.trader_option1)).perform(click());
        onData(anything()).inAdapterView(withId(R.id.selectItem)).atPosition(0).perform(click());
        onView(withId(R.id.ProposeTradeButton)).perform(click());
        choose("Two way");
        choose("Permanent");
        choose("In person");
        onView(withText(R.string.yes)).inRoot(isDialog()).perform(click()); // recommend my item

        onView(withId(R.id.editTextLocation)).perform(replaceText("Toronto"), closeSoftKeyboard());
        onView(withId(R.id.setLocationButton)).perform(click());
        onView(withId(R.id.editTextDate)).perform(replaceText("2030-01-15"), closeSoftKeyboard());
        onView(withId(R.id.setDateButton)).perform(click());
        onView(withId(R.id.continueButton)).perform(click());

        // Trader2 already has two sample trades, so the new one is third.
        onView(withText(R.string.trader_option2)).perform(click());
        onData(anything()).inAdapterView(withId(R.id.tradesList1)).atPosition(2)
                .check(matches(withText("Two-way trade with Arjun · permanent · 2 items")));
    }
}
