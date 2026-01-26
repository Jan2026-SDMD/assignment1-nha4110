package au.edu.swin.cos30017.assignment1

import android.graphics.Color
import androidx.core.graphics.toColorInt
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class GameActivity : AppCompatActivity() {

    private var score = 0
    private var currentElement = 0
    private var routineEnded = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Android will auto-switch between res/layout and res/layout-land
        setContentView(R.layout.activity_game)

        val scoreText = findViewById<TextView>(R.id.scoreText)
        val elementText = findViewById<TextView>(R.id.elementText)
        val statusText = findViewById<TextView>(R.id.statusText)

        val performButton = findViewById<Button>(R.id.performButton)
        val deductionButton = findViewById<Button>(R.id.deductionButton)
        val resetButton = findViewById<Button>(R.id.resetButton)

        // Perform button logic
        performButton.setOnClickListener {
            if (routineEnded || currentElement >= 10) return@setOnClickListener

            currentElement++
            val points = when (currentElement) {
                in 1..3 -> 1
                in 4..7 -> 2
                else -> 3
            }

            score = (score + points).coerceIn(0, 20)
            Log.d("GAME", "Performed element $currentElement, +$points")

            updateUI(scoreText, elementText)

            if (currentElement == 10) {
                statusText.text = getString(R.string.routine_complete)
            }
        }

        // Deduction button logic
        deductionButton.setOnClickListener {
            if (currentElement == 0 || currentElement >= 10 || routineEnded) return@setOnClickListener

            score = (score - 2).coerceAtLeast(0)
            routineEnded = true
            Log.d("GAME", "Deduction applied")

            statusText.text = getString(R.string.deduction_taken)
            updateUI(scoreText, elementText)
        }

        // Reset button logic
        resetButton.setOnClickListener {
            score = 0
            currentElement = 0
            routineEnded = false
            Log.d("GAME", "Game reset")

            statusText.text = getString(R.string.status_ready)
            updateUI(scoreText, elementText)
        }
    }

    private fun updateUI(scoreText: TextView, elementText: TextView) {
        scoreText.text = getString(R.string.score_format, score)
        elementText.text = getString(R.string.element_format, currentElement)

        scoreText.setTextColor(
            when (currentElement) {
                in 1..3 -> Color.BLUE
                in 4..7 -> Color.GREEN
                else -> "#FFA500".toColorInt() // Orange for final elements
            }
        )
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("score", score)
        outState.putInt("element", currentElement)
        outState.putBoolean("ended", routineEnded)
    }
}
