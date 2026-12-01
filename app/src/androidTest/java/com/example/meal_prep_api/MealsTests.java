package com.example.meal_prep_api;

import android.os.SystemClock;
import android.widget.TextView;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.concurrent.atomic.AtomicReference;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.hasErrorText;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.containsString;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.fail;

@RunWith(AndroidJUnit4.class)
public class MealsTests {

    //localMealSearchUnitTests

    @Test
    public void emptyLocalSearchShowsError() {
        try (ActivityScenario<LocalMealSearch> screen =
                     ActivityScenario.launch(LocalMealSearch.class)) {

            searchLocal("");

            onView(withId(R.id.local_search_input))
                    .check(matches(hasErrorText("Enter a meal or ingredient")));
        }
    }

    @Test
    public void spacesOnlyLocalSearchShowsError() {
        try (ActivityScenario<LocalMealSearch> screen =
                     ActivityScenario.launch(LocalMealSearch.class)) {

            searchLocal("   ");

            onView(withId(R.id.local_search_input))
                    .check(matches(hasErrorText("Enter a meal or ingredient")));
        }
    }

    @Test
    public void unknownIngredientShowsNoMatches() {
        try (ActivityScenario<LocalMealSearch> screen =
                     ActivityScenario.launch(LocalMealSearch.class)) {

            searchLocal("zzzzzzzz");

            waitForText(screen, R.id.local_results_text,
                    "No matching meals found.");
        }
    }

    @Test
    public void partialMealNameWithSpacesFindsSavedMeal() {
        try (ActivityScenario<LocalMealSearch> screen =
                     ActivityScenario.launch(LocalMealSearch.class)) {

            searchLocal("  Mareng  ");

            waitForText(screen, R.id.local_results_text, "Chicken Marengo");
        }
    }

    @Test
    public void mixedCaseIngredientResultSurvivesRecreation() {
        try (ActivityScenario<LocalMealSearch> screen =
                     ActivityScenario.launch(LocalMealSearch.class)) {

            searchLocal("mUsHrOoM");
            waitForText(screen, R.id.local_results_text, "Chicken Marengo");

            screen.recreate();

            onView(withId(R.id.local_search_input))
                    .check(matches(withText("mUsHrOoM")));

            onView(withId(R.id.local_results_text))
                    .check(matches(withText(containsString("Chicken Marengo"))));
        }
    }

    //mealsSearchUnitTests

    @Test
    public void emptyMealNameShowsError() {
        try (ActivityScenario<MealsSearch> screen =
                     ActivityScenario.launch(MealsSearch.class)) {

            searchMeal("");

            onView(withId(R.id.meal_name_input))
                    .check(matches(hasErrorText("Enter a meal name")));
        }
    }

    @Test
    public void blankMealNameShowsError() {
        try (ActivityScenario<MealsSearch> screen =
                     ActivityScenario.launch(MealsSearch.class)) {

            searchMeal("   ");

            onView(withId(R.id.meal_name_input))
                    .check(matches(hasErrorText("Enter a meal name")));
        }
    }

    @Test
    public void unknownMealNameShowsSpellingMessage() {
        try (ActivityScenario<MealsSearch> screen =
                     ActivityScenario.launch(MealsSearch.class)) {

            searchMeal("zzzzzzzz");

            waitForText(screen, R.id.status_text,
                    "No meals found. Check the spelling and try again.");
        }
    }

    @Test
    public void partialMealNameShowsFullNameMessage() {
        try (ActivityScenario<MealsSearch> screen =
                     ActivityScenario.launch(MealsSearch.class)) {

            // The API can return Chicken Marengo, but "Mareng" is only part of its name.
            searchMeal("Mareng");

            waitForText(screen, R.id.status_text,
                    "No exact match found. Enter the full meal name.");
        }
    }

    @Test
    public void fullMealNameWithSpacesDisplaysMeal() {
        try (ActivityScenario<MealsSearch> screen =
                     ActivityScenario.launch(MealsSearch.class)) {

            searchMeal("  Chicken Marengo  ");

            waitForText(screen, R.id.meal_details_text, "Chicken Marengo");
        }
    }

    //mealTitleSearchUnitTests

    @Test
    public void emptyMealTitleShowsError() {
        try (ActivityScenario<MealTitleSearch> screen =
                     ActivityScenario.launch(MealTitleSearch.class)) {

            searchTitle("");

            onView(withId(R.id.meal_title_input))
                    .check(matches(hasErrorText("Enter part of a meal title")));
        }
    }

    @Test
    public void spacesOnlyMealTitleShowsError() {
        try (ActivityScenario<MealTitleSearch> screen =
                     ActivityScenario.launch(MealTitleSearch.class)) {

            searchTitle("   ");

            onView(withId(R.id.meal_title_input))
                    .check(matches(hasErrorText("Enter part of a meal title")));
        }
    }

    @Test
    public void unknownMealTitleShowsNoMatches() {
        try (ActivityScenario<MealTitleSearch> screen =
                     ActivityScenario.launch(MealTitleSearch.class)) {

            searchTitle("zzzzzzzz");

            waitForText(screen, R.id.status_text,
                    "No matching meals found. Try a different part of the meal title.");
        }
    }

    @Test
    public void submittingCorrectedMealTitleClearsError() {
        try (ActivityScenario<MealTitleSearch> screen =
                     ActivityScenario.launch(MealTitleSearch.class)) {

            searchTitle("   ");

            onView(withId(R.id.meal_title_input))
                    .check(matches(hasErrorText("Enter part of a meal title")));

            // Enter a valid title and press Search again.
            searchTitle("Chicken");

            screen.onActivity(activity -> {
                TextView input = activity.findViewById(R.id.meal_title_input);
                assertNull(input.getError());
            });
        }
    }

    @Test
    public void unsubmittedMealTitleSurvivesRecreation() {
        try (ActivityScenario<MealTitleSearch> screen =
                     ActivityScenario.launch(MealTitleSearch.class)) {

            onView(withId(R.id.meal_title_input))
                    .perform(replaceText("chick"), closeSoftKeyboard());

            screen.recreate();

            onView(withId(R.id.meal_title_input))
                    .check(matches(withText("chick")));
        }
    }

    //sharedTestHelpers

    private void searchLocal(String query) {
        submitSearch(R.id.local_search_input, R.id.local_search_button, query);
    }

    private void searchMeal(String query) {
        submitSearch(R.id.meal_name_input, R.id.search_button, query);
    }

    private void searchTitle(String query) {
        submitSearch(R.id.meal_title_input, R.id.search_meal_titles_button, query);
    }

    private void submitSearch(int inputId, int buttonId, String query) {
        onView(withId(inputId))
                .perform(replaceText(query), closeSoftKeyboard());

        onView(withId(buttonId)).perform(click());
    }

    // Room and Volley return results after the button click.
    // Stop waiting as soon as the expected text appears.
    private void waitForText(ActivityScenario<?> screen,
                             int textViewId,
                             String expected) {

        long deadline = SystemClock.elapsedRealtime() + 10000;
        AtomicReference<String> actual = new AtomicReference<>("");

        while (SystemClock.elapsedRealtime() < deadline) {
            screen.onActivity(activity -> {
                TextView result = activity.findViewById(textViewId);
                actual.set(result.getText().toString());
            });

            if (actual.get().contains(expected)) {
                return;
            }

            SystemClock.sleep(50);
        }

        fail("Expected to find: " + expected + "\nActual text: " + actual.get());
    }
}