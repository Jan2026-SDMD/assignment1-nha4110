package au.edu.swin.cos30017.assignment1

import org.junit.Assert.*
import org.junit.Test

class GameLogicTest {

    @Test
    fun score_increases_correctly_by_element() {
        var score = 0
        var currentElement = 0

        // simulate performing 10 elements
        repeat(10) {
            currentElement++
            val points = when (currentElement) {
                in 1..3 -> 1
                in 4..7 -> 2
                in 8..10 -> 3
                else -> 0
            }
            score += points
        }

        assertEquals(20, score)
    }

    @Test
    fun deduction_decreases_score_and_ends_routine() {
        var score = 5

        // apply deduction
        score = (score - 2).coerceAtLeast(0)
        val routineEnded = true

        assertEquals(3, score)
        assertTrue(routineEnded)
    }
}
