package au.edu.swin.cos30017.assignment1

import android.graphics.Color
import androidx.core.graphics.toColorInt
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import pl.droidsonroids.gif.GifImageView
import java.util.Locale

class GameActivity : AppCompatActivity() {

    private var score = 0
    private var currentElement = 0
    private var routineEnded = false
    private var highScore = 0

    private var startTime: Long = 0
    private lateinit var timerHandler: Handler
    private lateinit var timerRunnable: Runnable

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game)

        val scoreText = findViewById<TextView>(R.id.scoreText)
        val elementText = findViewById<TextView>(R.id.elementText)
        val congratsText = findViewById<TextView>(R.id.congratsText)
        val timerText = findViewById<TextView>(R.id.timerText)
        val highScoreText = findViewById<TextView>(R.id.highScoreText)
        val nameInput = findViewById<EditText>(R.id.nameInput)

        val performButton = findViewById<Button>(R.id.performButton)
        val deductionButton = findViewById<Button>(R.id.deductionButton)
        val resetButton = findViewById<Button>(R.id.resetButton)
        val langButton = findViewById<Button>(R.id.langButton)

        val gifView = findViewById<GifImageView>(R.id.gifBackground)
        gifView.setImageResource(R.drawable.background)

        // ✅ Default name based on locale
        val currentLocale = resources.configuration.locales[0]
        if (nameInput.text.isEmpty()) {
            nameInput.setText(getString(R.string.user_default))
        }

        // ✅ Start timer immediately using string resource
        startTime = System.currentTimeMillis()
        timerHandler = Handler(Looper.getMainLooper())
        timerRunnable = object : Runnable {
            override fun run() {
                val elapsed = System.currentTimeMillis() - startTime
                val seconds = (elapsed / 1000) % 60
                val minutes = (elapsed / 1000) / 60
                timerText.text = String.format(
                    Locale.getDefault(),
                    getString(R.string.timer_default).replace("00:00", "%02d:%02d"),
                    minutes, seconds
                )
                timerHandler.postDelayed(this, 1000)
            }
        }
        timerHandler.post(timerRunnable)

        performButton.setOnClickListener {
            if (routineEnded || currentElement >= 10) return@setOnClickListener

            currentElement++
            val points = when (currentElement) {
                in 1..3 -> 1
                in 4..7 -> 2
                in 8..10 -> 3
                else -> 0
            }

            score = (score + points).coerceIn(0, 20)
            Log.d("GAME", "Performed element $currentElement, +$points")

            updateUI(scoreText, elementText)

            if (currentElement == 10) {
                routineEnded = true
                val elapsed = System.currentTimeMillis() - startTime
                val seconds = (elapsed / 1000) % 60
                val minutes = (elapsed / 1000) / 60
                congratsText.text = String.format(
                    Locale.getDefault(),
                    getString(R.string.routine_complete) +
                            " Score: %d, Time: %02d:%02d", score, minutes, seconds
                )
                congratsText.visibility = View.VISIBLE

                if (score > highScore) {
                    highScore = score
                }
                highScoreText.text = getString(R.string.high_score_default).replace("0", highScore.toString())
            }
        }

        deductionButton.setOnClickListener {
            if (currentElement == 0 || currentElement >= 10 || routineEnded) return@setOnClickListener

            score = (score - 2).coerceAtLeast(0)
            routineEnded = true
            Log.d("GAME", "Deduction applied")

            congratsText.text = getString(R.string.deduction_taken)
            congratsText.visibility = View.VISIBLE
            updateUI(scoreText, elementText)

            if (score > highScore) {
                highScore = score
            }
            highScoreText.text = getString(R.string.high_score_default).replace("0", highScore.toString())
        }

        resetButton.setOnClickListener {
            score = 0
            currentElement = 0
            routineEnded = false
            congratsText.visibility = View.GONE
            Log.d("GAME", "Game reset")

            updateUI(scoreText, elementText)

            startTime = System.currentTimeMillis()
        }

        // ✅ Language switch button
        langButton.setOnClickListener {
            val currentLocaleNow = resources.configuration.locales[0]
            val newLocale = if (currentLocaleNow.language == "vi") Locale.ENGLISH else Locale("vi")

            val config = resources.configuration
            config.setLocale(newLocale)
            resources.updateConfiguration(config, resources.displayMetrics)

            recreate()
        }

        // ✅ Update language button text based on current locale
        langButton.text = if (currentLocale.language == "vi") "VN" else "EN"
    }

    private fun updateUI(scoreText: TextView, elementText: TextView) {
        scoreText.text = getString(R.string.score_format, score)
        elementText.text = getString(R.string.element_format, currentElement)

        scoreText.setTextColor(
            when (currentElement) {
                in 1..3 -> Color.BLUE
                in 4..7 -> Color.GREEN
                in 8..10 -> "#FFA500".toColorInt()
                else -> Color.BLACK
            }
        )
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("score", score)
        outState.putInt("element", currentElement)
        outState.putBoolean("ended", routineEnded)
        outState.putInt("highScore", highScore)
    }
}
