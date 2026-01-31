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

@Suppress("SpellCheckingInspection")
class GameActivity : AppCompatActivity() {
    // all the variable
    private var score: Int = 0
    private var currentElement: Int = 0
    private var routineEnded: Boolean = false
    private var highScore: Int = 0
    private var startTime: Long = 0L
    private var elapsedTimeAtEnd: Long = 0L
    private var lastMinutes: Long = 0L
    private var lastSeconds: Long = 0L
    private var lastScore: Int = 0
    private var lastUsername: String = ""

    private lateinit var timerHandler: Handler
    private lateinit var timerRunnable: Runnable

    // start game UI, timer, scoring logic, and handle language switching. load almost everything we need inclube gif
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
        // gif
        val gifView = findViewById<GifImageView>(R.id.gifBackground)
        gifView.setImageResource(R.drawable.background)

        //  Default name based on locale default is user || nguoi dung
        val currentLocale = resources.configuration.locales[0]
        if (nameInput.text.isEmpty()) {
            nameInput.setText(getString(R.string.user_default))
        }

        //  Start timer immediately using string resource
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
        //  Only start timer if routine not ended
        if (!routineEnded) {
            timerHandler.post(timerRunnable)
        }

        // score rule 20 (3×1 + 4×2 + 3×3)
        performButton.setOnClickListener {
            if (routineEnded || currentElement >= 10) return@setOnClickListener // making sure clock end when max element is reach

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
            // get info when max element is reach
            if (currentElement == 10) {
                routineEnded = true
                timerHandler.removeCallbacks(timerRunnable)

                elapsedTimeAtEnd = System.currentTimeMillis() - startTime
                lastSeconds = (elapsedTimeAtEnd / 1000) % 60
                lastMinutes = (elapsedTimeAtEnd / 1000) / 60
                lastUsername = nameInput.text.toString()
                lastScore = score

                congratsText.text = buildMessage(lastUsername, lastMinutes, lastSeconds, lastScore)
                congratsText.visibility = View.VISIBLE
                // check highest score
                if (score > highScore) {
                    highScore = score
                }
                highScoreText.text = getString(R.string.high_score_default).replace("0", highScore.toString())
            }
        }
        // -2 score when press and end clock and routine
        deductionButton.setOnClickListener {
            if (currentElement == 0 || currentElement >= 10 || routineEnded) return@setOnClickListener

            score = (score - 2).coerceAtLeast(0)
            routineEnded = true
            timerHandler.removeCallbacks(timerRunnable) //  stop timer
            Log.d("GAME", "Deduction applied")

            elapsedTimeAtEnd = System.currentTimeMillis() - startTime
            lastSeconds = (elapsedTimeAtEnd / 1000) % 60
            lastMinutes = (elapsedTimeAtEnd / 1000) / 60
            lastUsername = nameInput.text.toString()
            lastScore = score

            congratsText.text = buildMessage(lastUsername, lastMinutes, lastSeconds, lastScore)
            congratsText.visibility = View.VISIBLE

            updateUI(scoreText, elementText)

            if (score > highScore) {
                highScore = score
            }
            highScoreText.text = getString(R.string.high_score_default).replace("0", highScore.toString())
        }
        // reset clock & score & element
        resetButton.setOnClickListener {
            score = 0
            currentElement = 0
            routineEnded = false
            congratsText.visibility = View.GONE
            Log.d("GAME", "Game reset")

            updateUI(scoreText, elementText)

            //  Reset timer only here
            startTime = System.currentTimeMillis()
            timerHandler.removeCallbacks(timerRunnable)
            timerHandler.post(timerRunnable)
        }

        //  Language switch button
        langButton.setOnClickListener {
            val currentLocaleNow = resources.configuration.locales[0]
            val newLocale = if (currentLocaleNow.language == "vi") Locale.ENGLISH else Locale.forLanguageTag("vi")

            val config = resources.configuration
            config.setLocale(newLocale)

            //  Create a new context with the updated locale
            val localizedContext = createConfigurationContext(config)
            resources.updateConfiguration(config, localizedContext.resources.displayMetrics) // work

            // Username logic: if default, change; if custom, keep
            val currentName = nameInput.text.toString()
            val englishDefault = resources.getString(R.string.user_default_en) // "User"
            val vietnameseDefault = resources.getString(R.string.user_default_vi) // "Người dùng"
            // getting info for the output message block
            when (currentLocaleNow.language) {
                "en" -> if (currentName == englishDefault) {
                    nameInput.setText(vietnameseDefault)
                    lastUsername = vietnameseDefault
                } else {
                    lastUsername = currentName
                }
                "vi" -> if (currentName == vietnameseDefault) {
                    nameInput.setText(englishDefault)
                    lastUsername = englishDefault
                } else {
                    lastUsername = currentName
                }
                else -> lastUsername = currentName
            }

            // Update language button text
            langButton.text = if (newLocale.language == "vi") "VN" else "EN"

            // Rebuild message if routine ended the user name will stay the same. if enlish & output message even change lan the username stay the same unles reset
            if (routineEnded) {
                congratsText.text = buildMessage(lastUsername, lastMinutes, lastSeconds, lastScore)
                congratsText.visibility = View.VISIBLE

                //  save the timer time
                timerText.text = String.format(
                    Locale.getDefault(),
                    getString(R.string.timer_default).replace("00:00", "%02d:%02d"),
                    lastMinutes, lastSeconds
                )
            }

            recreate()
        }


        //  just making sure
        langButton.text = if (currentLocale.language == "vi") "VN" else "EN"

        //   high score is always displayed after recreation
        highScoreText.text = getString(R.string.high_score_default).replace("0", highScore.toString())

        //  Ensure score/element are displayed correctly after recreation
        updateUI(scoreText, elementText)
        if (routineEnded) {
            congratsText.visibility = View.VISIBLE
        }
    }
    // color difficult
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

    //  build message using block of info above
    private fun buildMessage(username: String, minutes: Long, seconds: Long, score: Int): String {
        val part1 = getString(R.string.message_output1)
        val part2 = getString(R.string.message_output2)
        return "$username $part1 %02d:%02d $part2 $score".format(minutes, seconds)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("score", score)
        outState.putInt("element", currentElement)
        outState.putBoolean("ended", routineEnded)
        outState.putInt("highScore", highScore)
        outState.putLong("startTime", startTime)
        outState.putLong("elapsedTimeAtEnd", elapsedTimeAtEnd)
        outState.putString("lastUsername", lastUsername)
        outState.putLong("lastMinutes", lastMinutes)
        outState.putLong("lastSeconds", lastSeconds)
        outState.putInt("lastScore", lastScore)
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
        score = savedInstanceState.getInt("score")
        currentElement = savedInstanceState.getInt("element")
        routineEnded = savedInstanceState.getBoolean("ended")
        highScore = savedInstanceState.getInt("highScore")
        startTime = savedInstanceState.getLong("startTime")

        elapsedTimeAtEnd = savedInstanceState.getLong("elapsedTimeAtEnd")
        lastUsername = savedInstanceState.getString("lastUsername", "")
        lastMinutes = savedInstanceState.getLong("lastMinutes")
        lastSeconds = savedInstanceState.getLong("lastSeconds")
        lastScore = savedInstanceState.getInt("lastScore")

        val scoreText = findViewById<TextView>(R.id.scoreText)
        val elementText = findViewById<TextView>(R.id.elementText)
        val congratsText = findViewById<TextView>(R.id.congratsText)
        val highScoreText = findViewById<TextView>(R.id.highScoreText)
        val timerText = findViewById<TextView>(R.id.timerText)

        updateUI(scoreText, elementText)
        highScoreText.text = getString(R.string.high_score_default).replace("0", highScore.toString())

        if (routineEnded) {
            congratsText.text = buildMessage(lastUsername, lastMinutes, lastSeconds, lastScore)
            congratsText.visibility = View.VISIBLE

            //  Keep timer stopped and showing last saved time
            timerText.text = String.format(
                Locale.getDefault(),
                getString(R.string.timer_default).replace("00:00", "%02d:%02d"),
                lastMinutes, lastSeconds
            )
            timerHandler.removeCallbacks(timerRunnable)
        } else {
            timerHandler.removeCallbacks(timerRunnable)
            timerHandler.post(timerRunnable)
        }
    }
    fun getCurrentElement(): Int { return currentElement } // testing perpose
}