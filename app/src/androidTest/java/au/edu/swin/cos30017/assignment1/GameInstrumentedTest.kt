package au.edu.swin.cos30017.assignment1

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.rules.ActivityScenarioRule
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.Assert.*

@RunWith(AndroidJUnit4::class)
class GameInstrumentedTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(GameActivity::class.java)

    @Test
    fun appContext_isCorrect() {
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("au.edu.swin.cos30017.assignment1", appContext.packageName)
    }

    @Test
    fun performButton_increasesElement() {
        activityRule.scenario.onActivity { activity ->
            val initialElement = activity.getCurrentElement()

            activity.findViewById<android.widget.Button>(R.id.performButton).performClick()

            val newElement = activity.getCurrentElement()
            assertEquals(initialElement + 1, newElement)
        }
    }
}
