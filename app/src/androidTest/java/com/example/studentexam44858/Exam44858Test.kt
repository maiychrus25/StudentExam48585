package com.example.studentexam44858

import android.app.Activity
import android.graphics.Rect
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import androidx.recyclerview.widget.RecyclerView
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.closeSoftKeyboard
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.action.ViewActions.scrollTo
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.hasErrorText
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry
import androidx.test.runner.lifecycle.Stage
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class Exam44858Test {

    @Before
    fun resetDatabase() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals(
            "Tests must run on isolated verification package",
            "com.example.studentexam44858.verification",
            context.packageName
        )
        finishRemainingDishListActivities()
        context.deleteDatabase(DishDatabase.DATABASE_NAME)
    }

    @After
    fun tearDown() {
        finishRemainingDishListActivities()
    }

    @Test
    fun blocksIncompleteOrNonNumericPriceFromNavigatingOrSaving() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            // 1. All blank
            onView(withId(R.id.btnSubmit)).perform(scrollTo(), click())
            onView(withId(R.id.edDishName)).check(matches(hasErrorText("Vui lòng nhập đầy đủ thông tin")))
            onView(withId(R.id.tvValidationError)).check(matches(withText("Vui lòng nhập đầy đủ thông tin món ăn")))

            // 2. Non-numeric price
            onView(withId(R.id.edDishName)).perform(scrollTo(), replaceText("Bánh Cupcake Dâu"))
            onView(withId(R.id.edDishDescription)).perform(scrollTo(), replaceText("Kem tươi vị dâu tây"))
            onView(withId(R.id.edDishPrice)).perform(scrollTo(), replaceText("100k"))
            closeSoftKeyboard()
            onView(withId(R.id.btnSubmit)).perform(scrollTo(), click())

            onView(withId(R.id.edDishPrice)).check(matches(hasErrorText("Giá món ăn phải là số")))
            onView(withId(R.id.tvValidationError)).check(matches(withText("Giá món ăn phải là số hợp lệ")))

            scenario.onActivity { activity ->
                assertEquals(0, readDishCount(activity))
                assertTrue(currentResumedActivity() is MainActivity)
            }
        }
    }

    @Test
    fun submitsValidDishPersistsInSqliteRendersListAndDoesNotDuplicateOnRecreation() {
        ActivityScenario.launch(MainActivity::class.java).use {
            onView(withId(R.id.edDishName)).perform(scrollTo(), replaceText("  Cupcake Kem Dâu  "))
            onView(withId(R.id.edDishDescription)).perform(scrollTo(), replaceText("  Mô tả ngắn về món ăn thơm ngon  "))
            onView(withId(R.id.edDishPrice)).perform(scrollTo(), replaceText("100000"))
            closeSoftKeyboard()
            onView(withId(R.id.btnSubmit)).perform(scrollTo(), click())

            val listActivity = waitForResumedDishListActivity()
            assertDishRow(listActivity, 0, "Cupcake Kem Dâu", "Mô tả ngắn về món ăn thơm ngon", "Giá: 100,000đ")
            assertEquals(1, readDishCount(listActivity))

            // Recreate Window 02 (rotation / config change) -> must NOT insert duplicate row!
            InstrumentationRegistry.getInstrumentation().runOnMainSync {
                listActivity.recreate()
            }
            val recreatedListActivity = waitForResumedDishListActivity()
            assertEquals(1, readDishCount(recreatedListActivity))
            assertDishRow(recreatedListActivity, 0, "Cupcake Kem Dâu", "Mô tả ngắn về món ăn thơm ngon", "Giá: 100,000đ")

            finishRemainingDishListActivities()
        }
    }

    @Test
    fun backButtonReturnsToWindowOneWithoutDestroyingWindowTwoAndAppendsSecondDish() {
        ActivityScenario.launch(MainActivity::class.java).use {
            onView(withId(R.id.edDishName)).perform(scrollTo(), replaceText("Món Số 1"))
            onView(withId(R.id.edDishDescription)).perform(scrollTo(), replaceText("Mô tả món số 1"))
            onView(withId(R.id.edDishPrice)).perform(scrollTo(), replaceText("55000"))
            closeSoftKeyboard()
            onView(withId(R.id.btnSubmit)).perform(scrollTo(), click())

            val firstWindowTwo = waitForResumedDishListActivity()
            assertDishRow(firstWindowTwo, 0, "Món Số 1", "Mô tả món số 1", "Giá: 55,000đ")

            // Câu 2b: Press Back -> returns to Window 01 WITHOUT destroying Window 02
            onView(withId(R.id.btnBack)).perform(click())
            InstrumentationRegistry.getInstrumentation().waitForIdleSync()

            onView(withId(R.id.edDishName)).check(matches(isDisplayed()))
            assertFalse("Window 02 must NOT be destroyed on Back", firstWindowTwo.isDestroyed)
            assertFalse("Window 02 must NOT be finishing on Back", firstWindowTwo.isFinishing)

            // Submit second dish -> delivered via onNewIntent to the SAME Window 02 instance!
            onView(withId(R.id.edDishName)).perform(scrollTo(), replaceText("Món Số 2"))
            onView(withId(R.id.edDishDescription)).perform(scrollTo(), replaceText("Mô tả món số 2"))
            onView(withId(R.id.edDishPrice)).perform(scrollTo(), replaceText("125000"))
            closeSoftKeyboard()
            onView(withId(R.id.btnSubmit)).perform(scrollTo(), click())

            val secondWindowTwo = waitForResumedDishListActivity()
            assertSame("Existing DishListActivity instance must be reused", firstWindowTwo, secondWindowTwo)
            assertEquals(2, readDishCount(secondWindowTwo))
            assertDishRow(secondWindowTwo, 0, "Món Số 1", "Mô tả món số 1", "Giá: 55,000đ")
            assertDishRow(secondWindowTwo, 1, "Món Số 2", "Mô tả món số 2", "Giá: 125,000đ")

            // Recreate after receiving 2nd dish via onNewIntent -> must NOT re-insert Dish 1!
            InstrumentationRegistry.getInstrumentation().runOnMainSync {
                secondWindowTwo.recreate()
            }
            val recreatedAfterSecond = waitForResumedDishListActivity()
            assertEquals(2, readDishCount(recreatedAfterSecond))
            assertDishRow(recreatedAfterSecond, 0, "Món Số 1", "Mô tả món số 1", "Giá: 55,000đ")
            assertDishRow(recreatedAfterSecond, 1, "Món Số 2", "Mô tả món số 2", "Giá: 125,000đ")

            finishRemainingDishListActivities()
        }
    }

    @Test
    fun contrastAndResponsiveGeometryPassWithoutOverflowOrOverlap() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { main ->
                val formCardBg = ContextCompat.getColor(main, R.color.form_card_bg)
                val submitBg = ContextCompat.getColor(main, R.color.submit_button_bg)
                val title = main.findViewById<TextView>(R.id.tvFormTitle)
                val submit = main.findViewById<Button>(R.id.btnSubmit)

                assertTrue(
                    "Form title contrast >= 4.5",
                    ColorUtils.calculateContrast(title.currentTextColor, formCardBg) >= 4.5
                )
                assertTrue(
                    "Submit button contrast >= 4.5",
                    ColorUtils.calculateContrast(submit.currentTextColor, submitBg) >= 4.5
                )
                val root = main.findViewById<View>(R.id.main)
                assertTrue("Main root must not overflow horizontally", root.width <= main.window.decorView.width)
            }

            onView(withId(R.id.edDishName)).perform(
                scrollTo(),
                replaceText("Bánh Ngọt Hoàng Gia Nhân Kem Tươi Nguyên Chất")
            )
            onView(withId(R.id.edDishDescription)).perform(
                scrollTo(),
                replaceText("Bơ lạt thượng hạng Pháp nướng giòn hai lớp kèm sốt dâu rừng tự nhiên")
            )
            onView(withId(R.id.edDishPrice)).perform(scrollTo(), replaceText("15000000000"))
            closeSoftKeyboard()
            onView(withId(R.id.btnSubmit)).perform(scrollTo(), click())

            val listActivity = waitForResumedDishListActivity()
            InstrumentationRegistry.getInstrumentation().runOnMainSync {
                val cardBg = ContextCompat.getColor(listActivity, R.color.dish_card_bg)
                val cartBg = ContextCompat.getColor(listActivity, R.color.cart_button_bg)
                val backBg = ContextCompat.getColor(listActivity, R.color.submit_button_bg)

                val holder = listActivity.findViewById<RecyclerView>(R.id.rvDishes)
                    .findViewHolderForAdapterPosition(0)
                assertNotNull(holder)
                val row = holder!!.itemView
                val tvName = row.findViewById<TextView>(R.id.tvDishName)
                val tvPrice = row.findViewById<TextView>(R.id.tvDishPrice)
                val btnCart = row.findViewById<Button>(R.id.btnAddToCart)
                val btnBack = listActivity.findViewById<Button>(R.id.btnBack)

                assertEquals("Giá: 15,000,000,000đ", tvPrice.text.toString())
                assertTrue(ColorUtils.calculateContrast(tvName.currentTextColor, cardBg) >= 4.5)
                assertTrue(ColorUtils.calculateContrast(tvPrice.currentTextColor, cardBg) >= 4.5)
                assertTrue(ColorUtils.calculateContrast(btnCart.currentTextColor, cartBg) >= 4.5)
                assertTrue(ColorUtils.calculateContrast(btnBack.currentTextColor, backBg) >= 4.5)

                val nameRect = Rect()
                val priceRect = Rect()
                val cartRect = Rect()
                val backRect = Rect()
                assertTrue(tvName.getGlobalVisibleRect(nameRect))
                assertTrue(tvPrice.getGlobalVisibleRect(priceRect))
                assertTrue(btnCart.getGlobalVisibleRect(cartRect))
                assertTrue(btnBack.getGlobalVisibleRect(backRect))
                assertEquals(btnCart.width, cartRect.width())
                assertEquals(btnBack.width, backRect.width())
                assertFalse("Title and Add-to-Cart button must not overlap", Rect.intersects(nameRect, cartRect))
                assertFalse("Price and Add-to-Cart button must not overlap", Rect.intersects(priceRect, cartRect))
            }

            finishRemainingDishListActivities()
        }
    }

    private fun readDishCount(activity: Activity): Int {
        val db = DishDatabase(activity)
        return try {
            db.getAllDishes().size
        } finally {
            db.close()
        }
    }

    private fun assertDishRow(
        activity: DishListActivity,
        position: Int,
        expectedName: String,
        expectedDescription: String,
        expectedPrice: String
    ) {
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            activity.findViewById<RecyclerView>(R.id.rvDishes).scrollToPosition(position)
        }
        InstrumentationRegistry.getInstrumentation().waitForIdleSync()
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            val holder = activity.findViewById<RecyclerView>(R.id.rvDishes)
                .findViewHolderForAdapterPosition(position)
            assertNotNull("Dish row $position must be bound", holder)
            val row = holder!!.itemView
            assertEquals(expectedName, row.findViewById<TextView>(R.id.tvDishName).text.toString())
            assertEquals(expectedDescription, row.findViewById<TextView>(R.id.tvDishDescription).text.toString())
            assertEquals(expectedPrice, row.findViewById<TextView>(R.id.tvDishPrice).text.toString())
            assertNotNull(row.findViewById<ImageView>(R.id.ivDishIcon).drawable)
            // Click Add to Cart to confirm smooth secondary interaction
            row.findViewById<Button>(R.id.btnAddToCart).performClick()
        }
    }

    private fun waitForResumedDishListActivity(): DishListActivity {
        val deadline = System.currentTimeMillis() + 5_000L
        while (System.currentTimeMillis() < deadline) {
            val current = currentResumedActivity()
            if (current is DishListActivity && current.hasWindowFocus()) {
                return current
            }
            Thread.sleep(50)
        }
        throw AssertionError("Timed out waiting for DishListActivity to resume with window focus")
    }

    private fun currentResumedActivity(): Activity? {
        var resumed: Activity? = null
        val query = Runnable {
            val activities = ActivityLifecycleMonitorRegistry.getInstance()
                .getActivitiesInStage(Stage.RESUMED)
            if (activities.isNotEmpty()) {
                resumed = activities.first()
            }
        }
        if (Looper.myLooper() == Looper.getMainLooper()) {
            query.run()
        } else {
            InstrumentationRegistry.getInstrumentation().runOnMainSync(query)
        }
        return resumed
    }

    private fun finishRemainingDishListActivities() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            val monitor = ActivityLifecycleMonitorRegistry.getInstance()
            for (stage in listOf(Stage.RESUMED, Stage.PAUSED, Stage.STOPPED, Stage.CREATED, Stage.STARTED)) {
                for (activity in monitor.getActivitiesInStage(stage)) {
                    if (activity is DishListActivity && !activity.isFinishing) {
                        activity.finish()
                    }
                }
            }
        }
        InstrumentationRegistry.getInstrumentation().waitForIdleSync()
    }
}
