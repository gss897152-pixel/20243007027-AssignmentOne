package com.example.assignmentone;

import android.app.Activity;
import android.content.Context;
import android.content.pm.ActivityInfo;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.widget.GridLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.content.res.AppCompatResources;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.pressBack;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class CampusLifeTest {
    private static final int[] BUTTONS = {
            R.id.button_facilities, R.id.button_events, R.id.button_clubs, R.id.button_support
    };

    private final Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();

    private void prepareOrientation(ActivityScenario<? extends Activity> scenario) {
        String expected = InstrumentationRegistry.getArguments().getString("expectedOrientation",
                String.valueOf(context.getResources().getConfiguration().orientation));
        int requested = Integer.parseInt(expected) == Configuration.ORIENTATION_LANDSCAPE
                ? ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE : ActivityInfo.SCREEN_ORIENTATION_PORTRAIT;
        scenario.onActivity(activity -> activity.setRequestedOrientation(requested));
        scenario.recreate();
    }

    @Test
    public void homeGridAndButtonsFitTheCurrentOrientation() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            prepareOrientation(scenario);
            onView(withId(R.id.button_facilities)).check(matches(isDisplayed()));
            scenario.onActivity(activity -> {
                int orientation = activity.getResources().getConfiguration().orientation;
                String expectedOrientation = InstrumentationRegistry.getArguments()
                        .getString("expectedOrientation", String.valueOf(orientation));
                assertEquals(Integer.parseInt(expectedOrientation), orientation);
                int columns = activity.getResources().getConfiguration().orientation
                        == Configuration.ORIENTATION_LANDSCAPE ? 4 : 2;
                GridLayout grid = activity.findViewById(R.id.topic_grid);
                assertEquals(columns, grid.getColumnCount());
                assertEquals(4 / columns, grid.getRowCount());
                String[] topics = activity.getResources().getStringArray(R.array.string_array_topics);
                for (int index = 0; index < BUTTONS.length; index++) {
                    ImageButton button = activity.findViewById(BUTTONS[index]);
                    Rect bounds = new Rect();
                    assertTrue(button.getGlobalVisibleRect(bounds));
                    assertEquals(button.getWidth(), bounds.width());
                    assertEquals(button.getHeight(), bounds.height());
                    assertTrue(button.getWidth() > 0 && button.getHeight() > 0);
                    assertTrue(button.hasOnClickListeners());
                    assertEquals(topics[index], button.getContentDescription().toString());
                }
            });
        }
    }

    @Test
    public void allFourButtonsOpenTheMatchingDetailAndReturnHome() {
        String[] titles = context.getResources().getStringArray(R.array.string_array_titles);
        String[] contents = context.getResources().getStringArray(R.array.string_array_content);
        String[] topics = context.getResources().getStringArray(R.array.string_array_topics);
        String[] images = context.getResources().getStringArray(R.array.string_array_images);
        for (int index = 0; index < BUTTONS.length; index++) {
            try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
                prepareOrientation(scenario);
                onView(withId(BUTTONS[index])).perform(click());
                onView(withId(R.id.detail_title)).check(matches(withText(titles[index])));
                onView(withId(R.id.detail_content)).check(matches(withText(contents[index])));
                onView(withId(R.id.detail_topic)).check(matches(withText(topics[index])));
                int imageId = context.getResources().getIdentifier(
                        images[index].trim(), "drawable", context.getPackageName());
                onView(withId(R.id.detail_image)).check((view, missing) -> {
                    assertNull(missing);
                    Bitmap actual = ((BitmapDrawable) ((ImageView) view).getDrawable()).getBitmap();
                    Bitmap expected = ((BitmapDrawable) AppCompatResources.getDrawable(context, imageId))
                            .getBitmap();
                    assertTrue(actual.sameAs(expected));
                });
                pressBack();
                onView(withId(BUTTONS[index])).check(matches(isDisplayed()));
            }
        }
    }

    @Test
    public void eachDetailSurvivesRecreationAndItsContentScrollsToTheEnd() {
        String[] titles = context.getResources().getStringArray(R.array.string_array_titles);
        String[] contents = context.getResources().getStringArray(R.array.string_array_content);
        for (int index = 0; index < BUTTONS.length; index++) {
            Intent intent = new Intent(context, DetailActivity.class)
                    .putExtra(MainActivity.EXTRA_TOPIC_INDEX, index);
            try (ActivityScenario<DetailActivity> scenario = ActivityScenario.launch(intent)) {
                prepareOrientation(scenario);
                scenario.recreate();
                onView(withId(R.id.detail_title)).check(matches(withText(titles[index])));
                int topic = index;
                scenario.onActivity(activity -> {
                    TextView title = activity.findViewById(R.id.detail_title);
                    TextView content = activity.findViewById(R.id.detail_content);
                    assertEquals(titles[topic], title.getText().toString());
                    assertEquals(contents[topic], content.getText().toString());
                    ScrollView scroll = activity.findViewById(R.id.detail_scroll);
                    scroll.scrollTo(0, scroll.getChildAt(0).getHeight());
                    assertTrue(scroll.getScrollY() + scroll.getHeight()
                            >= scroll.getChildAt(0).getHeight());
                    assertFalse(scroll.canScrollVertically(1));
                    assertNotNull(activity.findViewById(R.id.detail_image));
                });
            }
        }
    }

    @Test
    public void absentAndOutOfRangeTopicIndicesStayWithinTheResourceArrays() {
        Intent[] intents = {
                new Intent(context, DetailActivity.class),
                new Intent(context, DetailActivity.class).putExtra(MainActivity.EXTRA_TOPIC_INDEX, -1),
                new Intent(context, DetailActivity.class).putExtra(MainActivity.EXTRA_TOPIC_INDEX, 99)
        };
        int[] expectedTopics = {0, 0, 3};
        String[] titles = context.getResources().getStringArray(R.array.string_array_titles);
        for (int index = 0; index < intents.length; index++) {
            try (ActivityScenario<DetailActivity> scenario = ActivityScenario.launch(intents[index])) {
                prepareOrientation(scenario);
                String expected = titles[expectedTopics[index]];
                scenario.onActivity(activity -> {
                    TextView title = activity.findViewById(R.id.detail_title);
                    assertEquals(expected, title.getText().toString());
                });
            }
        }
    }

    @Test
    public void allButtonsUseTheRequiredNormalAndPressedColours() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            prepareOrientation(scenario);
            scenario.onActivity(activity -> {
                for (int id : BUTTONS) {
                    ImageButton button = activity.findViewById(id);
                    button.setPressed(false);
                    assertEquals(0xFF1B5E20, ((ColorDrawable) button.getBackground().getCurrent()).getColor());
                    button.setPressed(true);
                    assertEquals(0xFF66BB6A, ((ColorDrawable) button.getBackground().getCurrent()).getColor());
                    button.setPressed(false);
                }
            });
        }
    }
}
