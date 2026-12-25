package com.example.phase2.highabstract;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import android.app.Activity;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.phase2.R;
import com.example.phase2.menus.LoginActivity;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * A screen can close without handing anything back: logging out and creating a trade both do.
 * Android tells the screen underneath, sometimes right away and sometimes never, so this
 * delivers that message directly instead of waiting for it to happen.
 */
@RunWith(AndroidJUnit4.class)
public class NoResultTest {

    @Rule
    public ActivityScenarioRule<LoginActivity> rule = new ActivityScenarioRule<>(LoginActivity.class);

    @Test
    public void aScreenThatHandsNothingBackIsHarmless() {
        rule.getScenario().onActivity(activity -> ((BundleActivity) activity)
                .onActivityResult(Activity.RESULT_FIRST_USER, Activity.RESULT_CANCELED, null));

        onView(withId(R.id.editTextTextPersonName)).perform(replaceText("Trader2"));
        onView(withId(R.id.editTextTextPassword)).perform(replaceText("Password2"), closeSoftKeyboard());
        onView(withId(R.id.login)).perform(click());
        onView(withId(R.id.textView15)).check(matches(withText("Trader2")));
    }
}
